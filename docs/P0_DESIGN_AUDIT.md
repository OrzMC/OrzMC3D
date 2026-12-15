# P0 Design Audit — Feasibility and Completeness

- Status: **Architecture conditionally feasible; not implementation-ready**
- Checked: 2026-12-15
- Target: Minecraft Java Edition 26.3 / Fabric client
- Scope: local region selection → ordinary baked-model capture → immutable Scene → textured GLB → independent validation
- This audit changes documentation only. It does not authorize production implementation.

## Executive verdict

The P0 direction is technically credible and appropriately constrained. The strongest decisions are the client-only Fabric integration, ordinary baked-model scope, Minecraft-independent immutable Scene, bounded capture, worker isolation, local-only export and GLB-first acceptance boundary.

However, the current package is **not yet complete enough to hand to an implementation agent**. The largest risk is not the overall architecture; it is the unproven 26.3 capture seam between block state, model selection, emitted quads, sprite pixels and thread ownership. The current documents also leave several observable product and file-format behaviors underspecified.

Recommendation: retain the P0 architecture, close the design gaps below, then run an explicitly authorized disposable 26.3 spike. Do not begin the production mod until that spike passes.

## 1. Feasibility by subsystem

| Subsystem | Assessment | Evidence still required |
|---|---|---|
| 26.3 Fabric client platform | Plausible | One exact stable Loader/API/Loom/Gradle matrix; clean build and clean client launch |
| Region selection | Straightforward in principle | UX interaction, coordinate inclusivity, dimension and chunk-boundary behavior |
| Ordinary baked-model geometry | Plausible but highest technical risk | Real 26.3 model/state/part/quad extraction, random seed semantics, culling and transforms |
| Texture and tint capture | Plausible but high risk | Sprite pixel extraction, atlas UV remap, color/tint context, alpha and reload behavior |
| Immutable Scene boundary | Strong architecture | Freeze schema and validate coordinate/transform/winding golden fixtures |
| Worker processing | Sound if ownership is enforced | Runtime assertions and dependency checks proving no live Minecraft references cross the boundary |
| GLB serialization | Mature, suitable format | Minimal valid writer, independent validator and second-viewer round trip |
| Performance and memory | Design is responsible but unmeasured | Benchmarks on agreed low-memory and desktop hardware |
| Asset provenance | Risk correctly identified | Explicit local-export warning and per-texture provenance; public redistribution remains out of P0 |

## 2. Critical design gaps to close before implementation

### G1 — Define the exact selection contract
Specify the selection interaction (e.g. two corner points), coordinate space, inclusive/exclusive maximum, dimension binding, maximum volume calculation, reset/cancel behavior and what happens if the player changes dimension or disconnects. The Scene proposal currently describes bounds but not the complete user interaction contract.

### G2 — Define model sampling semantics
The capture contract must state how the exact model is selected for a BlockState, how multipart/model parts are enumerated, which deterministic random seed is used, and how neighbor-dependent face culling is evaluated. It must distinguish model-emitted geometry from visible geometry. Without this, adjacent cubes may duplicate internal faces or multipart/stateful blocks may differ from the game.

### G3 — Define render/material fidelity limits
For each supported fixture, specify whether P0 preserves geometry, UV, tint, cutout/blend classification and static texture pixels. Define how tint obtains biome/position context, how cutout alpha maps to glTF MASK, how translucent content maps to BLEND, and what happens when a material cannot be represented faithfully. Animated textures and dynamic lighting remain explicitly unsupported.

### G4 — Define texture extraction and reload consistency
Specify how sprite bounds are mapped from the active atlas to standalone image pixels and normalized UVs; define image dimensions, pixel format, alpha preservation, color-space assumptions and texture deduplication. A capture must use one resource/model epoch; a reload must cancel or invalidate it rather than mix old geometry and new textures.

### G5 — Freeze the Scene v1 contract
Resolve owner decisions already listed in the proposal: axes/unit/origin, ID and hash policy, bounds semantics, diagnostic codes, provenance vocabulary and metadata defaults. Add a normative JSON/glTF mapping example with an asymmetric multi-block fixture. The existing isolated stone fixture is not enough to catch axis swaps, mirrored winding or transform-order errors.

### G6 — Specify the GLB acceptance contract
Define required GLB 2.0 structures and checks: header/version/declared length, JSON and BIN chunks/alignment, bufferViews/accessors, index bounds, finite vertex values, normals/winding, UV range, image MIME/embedded texture references, material alpha mode and scene bounds. Define overwrite behavior, temporary-file cleanup and whether finalization uses atomic rename. Validate with an independent validator and at least one second viewer.

### G7 — Make performance budgets measurable
The current 1–2 ms target / 3 ms ceiling and 64³ / 512 MiB limits are useful hypotheses, not acceptance criteria until test hardware and measurement methods are named. Define median/p95 tick cost, peak heap, allocation rate, cancellation latency and acceptable export duration. Clarify whether 512 MiB means additional retained working set or total process heap.

### G8 — Complete failure and diagnostics semantics
Define stable diagnostic codes and severity for unloaded chunks, unsupported block/model, missing sprite, tint failure, resource reload, budget exhaustion, corrupt output and permission/provenance unknown. Specify whether partial capture is allowed; default should be fail closed or visibly incomplete, never silently present partial output as complete.

## 3. P0 fixture matrix additions

Keep the existing A01–A16 matrix and add explicit expected-output fixtures for:
- Adjacent opaque cubes (shared/internal face handling).
- A selection crossing a chunk boundary, including an unloaded chunk.
- Asymmetric orientation/rotation fixture (axis, transform and winding validation).
- Multipart/stateful block with deterministic repeated capture.
- Cutout and translucent materials (separate expected GLB material behavior).
- Biome/position-tinted block with a documented expected tint context.
- Non-default resource pack and resource reload during capture.
- Missing/unsupported sprite or model.
- Export cancellation, destination already exists, and disk/write failure.
- Large geometry with high texture diversity to exercise both geometry and texture budgets.

Each fixture should record Minecraft build, Loader/API versions, resource-pack state, expected geometry/material/diagnostic result and evidence artifact.

## 4. Scope clarification

P0 is not a pixel-perfect world renderer or a guarantee that every block in a selected region is represented. It is a faithful export of the explicitly supported ordinary baked-model subset. Fluids, block entities, entities, animated content and custom renderers remain unsupported and must be counted/reported. The UI and GLB metadata must make omissions visible.

## 5. Corrected execution gates

1. **Design closure:** resolve G1–G8 and owner decisions; update P0 proposal, Scene contract and ADRs.
2. **Disposable compatibility spike:** after explicit authorization, resolve one stable 26.3 dependency matrix; clean build and launch.
3. **Capture spike:** prove model selection, culling, quads, UV/sprite pixels, tint, alpha/material classification, thread ownership and reload cancellation on named fixtures.
4. **Pure format spike:** synthetic Scene → GLB; golden coordinate tests, structural validation and independent viewer.
5. **P0 implementation authorization:** only after evidence and owner approval of scope, schema, budgets and asset policy.
6. **P0 acceptance:** execute all fixtures and publish evidence; compile success alone is not acceptance.

## 6. Current blockers and ownership

| Blocker | Current status | Required next evidence/decision |
|---|---|---|
| 26.3 toolchain | Candidate matrix only | Stable compatible versions + clean launch |
| Model/quad extraction | Design hypothesis | 26.3 disposable runtime spike |
| Sprite/tint/material fidelity | Partially specified | Texture/tint/alpha fixtures |
| Selection behavior | Incomplete contract | Selection UX and bounds specification |
| Scene schema | Proposed, not frozen | Owner decisions + golden fixtures |
| GLB contract | Format selected, details incomplete | Structural checks + second viewer |
| Threading/memory | Sound principles, unmeasured budgets | Assertions and benchmarks |
| Licensing/provenance | Policy proposed | Owner approval for local export defaults; legal review before public hosting |
| Product source license | Undecided | Owner decision before public source release |

## 7. Official technical context

Fabric's 26.3 release notes identify rendering as a major area of change and give release-time toolchain guidance. Current Fabric rendering documentation describes extraction and drawing phases and warns against assuming live world/render state is safe outside its owning phase. These sources reinforce the need for a real 26.3 spike; they do not prove OrzMC3D's exact capture API.

- Fabric 26.3 release notes: https://fabricmc.net/2026/09/15/263.html
- Fabric rendering concepts: https://docs.fabricmc.net/develop/rendering/basic-concepts
- Fabric rendering in the world: https://docs.fabricmc.net/develop/rendering/world
- glTF 2.0 specification: https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html

## Final recommendation

**Keep the chosen P0 architecture. Do not broaden scope. Close the eight design gaps and prove the 26.3 capture/export seam in a disposable spike before authorizing production implementation.**
