# Research 04 — Capture threading, batching and memory budget

- Status: Proposed design with conservative initial budgets; measurement required.
- Checked: 2026-12-13
- Related: https://github.com/OrzMC/OrzMC3D/issues/4

## 1. Ownership rule

The cross-thread boundary is an immutable, Minecraft-independent snapshot.

| Context | Allowed | Forbidden |
|---|---|---|
| Client/game thread | Read loaded chunks and block states; copy primitive values; perform only model/resource operations proven safe in this context | Long mesh processing, compression, file/network I/O |
| Render context | Operations explicitly proven to require renderer state | General world traversal, blocking work, arbitrary GPU readback |
| Worker pool | Triangulation, transforms, deduplication, mesh optimization, image encoding, GLB serialization and validation | World, Level, BlockState, BlockEntity, live renderer/model objects, GPU handles |
| I/O executor | File I/O, upload/download, bounded decompression | Live Minecraft state |
| UI/client presentation | Progress, cancellation and diagnostics | Blocking waits |

Do not assume every model lookup is safe on the client thread just because it is not a GPU call. The 26.3 spike must establish actual API ownership requirements. If an operation requires render preparation context, copy its result there and transfer plain values.

## 2. State machine

VALIDATING → CAPTURING → SNAPSHOTTED → PROCESSING → EXPORTING → VALIDATING_OUTPUT → COMPLETED.

FAILED and CANCELLED are terminal alternatives. Every terminal transition releases owned buffers and temporary files. Cancellation is cooperative and checked between bounded work units.

## 3. Bounded scheduling

Initial values to measure, not Fabric guarantees:
- Target 1–2 ms capture work per client tick; hard stop around 3 ms, then yield.
- Initial batch 256–1,024 block positions, dynamically reduced if over budget.
- Both block-count and elapsed-time caps.
- Never scan a whole selection in a command callback or key handler.
- Stable iteration order for deterministic output.
- Check cancellation between blocks and extraction units.
- Progress distinguishes missing/unloaded chunks from air.

## 4. Memory model

Track selection volume, visited positions, captured quads/triangles, unique vertices/indices, decoded and encoded texture bytes, temporary atlas buffers, peak heap, allocation rate, output size and compression time.

Approximate raw geometry memory, before Java object overhead:
- position: 3 × 4 B per vertex = 12 B
- normal: 3 × 4 B = 12 B
- UV: 2 × 4 B = 8 B
- optional color: 4 B per vertex
- index: 4 B per index
- one independent quad triangulated without vertex sharing: 4 × (12+12+8) + 6 × 4 = about 152 B

This is a raw-buffer estimate. Object-per-vertex representations can be substantially larger and should be avoided.

## 5. Proposed P0 safety limits

| Limit | Initial value | Behavior |
|---|---:|---|
| Selected volume | 262,144 blocks (64³) | Reject or require future explicit override |
| Raw Scene buffers | 256 MiB | Stop before exceeding budget |
| Total capture working set | 512 MiB | Cancel safely and report estimate |
| Texture decode budget | 128 MiB | Stop or use explicit fallback; never silently omit |
| Per-tick capture | 1–2 ms target / 3 ms ceiling | Yield and continue next tick |
| Batch size | 256–1,024 positions | Adapt to time and allocations |

These are guardrails, not performance promises. Volume alone is insufficient: multipart models and texture diversity can dominate. Geometry and texture budgets are authoritative.

## 6. Snapshot representation and ownership

Prefer packed primitive buffers:
- immutable arrays or read-only views for positions, normals, UVs, colors and indices
- primitive material/texture indices
- source IDs only where diagnostics need them
- snapshot-owned or explicitly transferred immutable texture blobs
- no Minecraft classes in the Scene model package

Ownership:
1. Capture owns mutable staging buffers.
2. Successful finish transfers ownership exactly once to SceneSnapshot.
3. Closed capture session cannot mutate transferred buffers.
4. Worker receives read-only views or exclusive ownership.
5. Cancellation/failure closes staging buffers and removes temporary artifacts.
6. Never concurrently share mutable NIO buffers without an explicit ownership protocol.

Use chunked immutable segments and spill-to-disk only after benchmarks demonstrate a need. Do not add a custom ZIP container or memory-mapped storage in P0 without evidence.

## 7. Sequence

Client UI starts session → capture reads one bounded batch in the game-owned context → returns copied primitive batch → progress is reported → user may cancel → capture transfers immutable snapshot → worker processes → exporter writes GLB → independent validation returns artifact/report.

## 8. Benchmark plan

Test low-memory integrated-GPU laptop and desktop. Fixtures: dense multipart build, mostly opaque cubes, high texture diversity, and missing/unloaded chunks. Run bounds at 16³, 32³, 48³ and 64³, stopping when safety limits trigger.

Record median/p95 batch time, tick impact, allocations, peak heap, output bytes, cancellation latency and determinism.

## 9. Failure and cancellation

- Missing chunk: fail validation or mark explicit missing area; never treat unloaded data as air.
- World/dimension change: cancel.
- Resource/model reload: invalidate capture epoch and cancel or restart.
- Memory budget exceeded: stop cleanly and report limit/estimate.
- Adapter exception: isolate and diagnose; fatal failures stop the session.
- User cancellation: stop at next safe boundary, release buffers and remove partial output.
- Export failure: preserve snapshot if safe; remove incomplete final artifact.

## Sources and evidence limits

- Fabric rendering concepts: https://docs.fabricmc.net/develop/rendering/basic-concepts
- Fabric 26.2 porting note: https://fabricmc.net/2026/06/15/262.html
- Numeric budgets and batch timings are engineering hypotheses to validate, not official Minecraft/Fabric guarantees.


## Reference implementation cross-check

Meshify's current ExportJob source scans from a client-tick callback and moves file generation to a background thread after scanning. Its current scan budget is 25 ms per tick and it checks the deadline every 256 blocks. Its RegionExporter also performs entity capture in one completion step and reports unloaded chunks as air.

These are observations of one working implementation, not recommended defaults for OrzMC3D:
- A 25 ms scan budget can consume a substantial part of a 50 ms tick and is too aggressive as OrzMC3D's initial responsiveness target.
- The entity completion step demonstrates why special capture must be independently budgeted; it must not become an unbounded tail operation.
- Passing a Minecraft client object into a background finishing stage is a warning sign. OrzMC3D should instead transfer copied texture bytes and pure data so workers do not need to query live client/resource state.
- Treating unloaded chunks as air is explicitly rejected by the OrzMC3D design.

Reviewed source:
- https://github.com/BakerIsCoding/Meshify/blob/master/src/main/java/com/norwood/meshify/ExportJob.java
- https://github.com/BakerIsCoding/Meshify/blob/master/src/main/java/com/norwood/meshify/export/RegionExporter.java
