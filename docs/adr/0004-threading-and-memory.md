# ADR-0004 — Threading, batching and memory

- Status: **Proposed — owner approval required**
- Date: 2026-12-13
- Related: Issue #4; TDD §5; [P0 Design Specification](../P0_DESIGN_SPEC.md)

## Context
World traversal and model/resource access have game-owned lifecycle and thread constraints. Geometry processing and file generation should not stall client ticks.

## Decision proposal
- Live World, block state, block entity, model and renderer access stays in the exact game/render-owned context required by 26.3 APIs.
- Transfer only copied primitive buffers, identifiers and immutable texture bytes to pure processing.
- Worker and I/O executors must not reference Minecraft runtime objects or GPU resources.
- Capture is incremental, deterministic, cancellable and bounded by elapsed time and block count.
- Missing/unloaded chunks, world/dimension changes and resource reloads cause explicit diagnostics or cancellation.
- Mutable staging-buffer ownership transfers exactly once into an immutable SceneSnapshot.

Initial profiling knobs, not guarantees:
- 1–2 ms capture target per tick; 3 ms ceiling.
- 256–1,024 positions per batch, adapted by elapsed time.
- 64³ selected-volume ceiling.
- 256 MiB raw Scene buffer budget.
- 512 MiB additional capture/export working-set budget (definition and measurement method must be confirmed; not the total process heap).
- 128 MiB texture decode budget.

## Alternatives
Whole-region synchronous scans and passing live Minecraft objects to workers are rejected. Memory-mapped/custom container design is deferred until benchmarks justify it.

## Consequences
Capture spans multiple ticks and needs progress/cancellation. Memory limits may reject large or texture-heavy regions. Budgets must be benchmarked on low-memory/integrated-GPU and desktop systems.

## Validation required
Measure median/p95 batch time, tick impact, allocations, peak heap, output size, cancellation latency and determinism across fixtures. Verify worker packages do not import Minecraft/Fabric renderer types.

## References
- https://docs.fabricmc.net/develop/rendering/basic-concepts
- https://fabricmc.net/2026/09/15/263.html
- ../research/04-threading-memory-design.md
