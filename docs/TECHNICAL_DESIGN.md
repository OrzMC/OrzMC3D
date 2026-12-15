# OrzMC3D Technical Design Document

- Status: **Proposed — owner review required**
- Version: 0.2 research addendum
- Product target: Minecraft Java Edition 26.3
- Initial integration: Fabric client mod
- Java baseline: 25 (candidate; verify in exact 26.3 spike)
- Scope: architecture and contracts; not an implementation specification for every game-version API detail
- P0 gate: [Implementation Proposal](P0_IMPLEMENTATION_PROPOSAL.md) · [P0 Design Specification](P0_DESIGN_SPEC.md) · [P0 Design Audit](P0_DESIGN_AUDIT.md)
- ADR index: [Platform](adr/0001-platform-and-toolchain.md) · [Scene](adr/0002-scene-protocol.md) · [Capture](adr/0003-capture-path.md) · [Threading](adr/0004-threading-and-memory.md) · [GLB](adr/0005-glb-export.md) · [Asset policy](adr/0006-code-and-asset-policy.md)

## Research addendum (2026-12-13)

Detailed reports:
- [Historical 26.2 Fabric toolchain](research/01-fabric-262-toolchain.md)
- [26.3 Fabric toolchain reassessment](research/06-minecraft-263-toolchain.md)
- [Model capture feasibility](research/02-model-capture-feasibility.md)
- [Scene schema v1 proposal](research/03-scene-schema-v1.md)
- [Threading and memory design](research/04-threading-memory-design.md)
- [Licensing and asset provenance](research/05-licensing-provenance-policy.md)

### Candidate toolchain

Target Minecraft 26.3; Java 25; conservative official-at-release candidate: Fabric Loader 0.19.5, Fabric Loom 1.17, Gradle 9.6.0; current Fabric Develop page also lists newer candidate components (Loader 0.20.1, Loom 1.19-SNAPSHOT, Fabric API 0.166.0+26.3). Use net.fabricmc.fabric-loom and unobfuscated names. Exact API/Loom/Gradle compatibility must be resolved and clean-launched in the disposable 26.3 spike; see research/06. This is not authorization to create a production build.

### Capture boundary

P0 is limited to ordinary baked block models and resource data that can be copied safely from the target client. Fluids, block entities, entities and special renderers require dedicated adapters or explicit unsupported diagnostics. No raw OpenGL or framebuffer scraping. Exact 26.3 method names, model lookup, rendering changes and thread requirements must be proven in a disposable client spike.

### Proposed Scene coordinate contract

- Right-handed; +X east, +Y up, +Z south/forward.
- Internal unit is one Minecraft block; GLB export maps one block to one meter.
- Origin is the minimum corner of the captured region.
- Vectors are column vectors; serialized 4×4 matrices are column-major.
- Triangle winding is counter-clockwise from the visible side; normals use the same basis.
- Schema v1 logical entities: metadata, coordinateSystem, bounds, nodes, meshes, materials, textures and diagnostics.
- Scene IDs are document-scoped; resource deduplication may use canonical content hashes.
- Texture provenance and redistribution status are recorded per texture.
- This contract is proposed and requires owner approval before it is frozen.

### Threading and memory proposal

Live Minecraft state remains on the game/render-owned context proven by the target API. Workers receive immutable Minecraft-independent buffers only. Initial profiling knobs: 1–2 ms capture target per tick, 3 ms ceiling, 256–1,024 positions per batch, 64³ selected-volume ceiling, 256 MiB raw Scene buffers and 512 MiB total working set. These are hypotheses to measure, not fixed guarantees.

### Asset policy proposal

Original source code, third-party dependencies and captured game assets are separate rights domains. Meshify is a reference only; no code reuse without file-level provenance review. Public upload must fail closed for unknown/prohibited asset redistribution status. Product and future template licenses remain owner decisions.

---

## P0 normative design reference

The P0 user interaction, selection bounds, capture semantics, texture/material behavior, Scene contract, GLB validation, diagnostics, resource budgets and fixture matrix are specified in [P0_DESIGN_SPEC.md](P0_DESIGN_SPEC.md). This TDD remains the architecture overview; the P0 specification is the detailed acceptance reference, subject to owner approval.

## 1. Product scope and sequence

### P0 — Local capture-to-model vertical slice
- Client-side region selection and bounds display.
- Validate that required chunks are available and readable.
- Incrementally capture vanilla block model geometry and textures.
- Produce an immutable Scene snapshot.
- Export a textured GLB.
- Validate the GLB in an independent viewer.
- Report unsupported content, missing chunks, skipped data, memory use, and capture progress.

### P1 — Fidelity and usability
- Block entities and special renderers through explicit adapters.
- Better material/texture fidelity and resource-pack handling.
- Preview, capture presets, OBJ export, and project save/load.
- Performance and large-scene improvements.

### P2 — Sharing
- Scene metadata, private/public visibility, upload/download, ownership and deletion.
- Server-side file validation and abuse controls.
- Browser preview.

### P3 — 3D printing
- Geometry diagnostics, scaling, repair hints, STL export.
- 3MF only after material and print-workflow requirements are established.

### Later / optional
- Paper integration, remote capture orchestration, marketplace/community features.
- These are not prerequisites for the local Fabric client workflow.

## 2. Proposed module boundaries

The final Gradle topology is intentionally not frozen. The logical boundaries are:

| Area | Responsibility | May depend on |
|---|---|---|
| scene-model | Scene schema, nodes, meshes, materials, textures, metadata, diagnostics | Java standard library |
| geometry | Coordinate transforms, mesh operations, bounds, validation primitives | scene-model |
| capture-api | Capture request/session/provider contracts and capability model | scene-model |
| capture-fabric | World/block/model capture adapters and Fabric integration | Fabric/Minecraft APIs, capture-api |
| processing | Mesh optimization, deduplication, atlas construction, transformations | scene-model, geometry |
| exporter-api | Export contract and export options | scene-model |
| exporter-gltf | GLB serialization and validation integration | exporter-api, scene-model |
| exporter-obj | OBJ/MTL serialization | exporter-api, scene-model |
| exporter-print | STL/3MF and print-specific validation | exporter-api, scene-model, geometry |
| preview | In-game preview and interaction | Fabric client/rendering APIs, scene-model |
| publishing-client | Authentication and upload/download protocol | scene-model or serialized package |
| paper-adapter (optional) | Future Paper-side integration | shared contracts only |

Dependency rules:
- scene-model must remain Minecraft/Fabric/Paper/rendering-library independent.
- Exporters must not read a live Minecraft world.
- Publishing must not read a live Minecraft world.
- Fabric integration must not leak Minecraft runtime objects into scene-model.
- Paper integration, if ever justified, must not depend on Fabric classes.
- Avoid splitting every package into a Gradle subproject prematurely; preserve logical boundaries first and create physical modules when independent testing or dependency isolation justifies them.

## 3. Scene document protocol

The Scene document is the central product contract and must be versioned independently of Minecraft versions.

### 3.1 Top-level structure

Proposed logical schema:

```text
SceneDocument
  schemaVersion
  metadata
  coordinateSystem
  bounds
  nodes[]
  meshes[]
  materials[]
  textures[]
  diagnostics[]
```

### 3.2 Metadata

Required:
- sceneId
- name
- createdAt
- sourceType
- sourceVersion
- dimensionId
- captureOrigin

Do not store player UUIDs, account identifiers, or world paths by default. Any potentially identifying metadata must be opt-in.

### 3.3 Coordinate system

Proposed v1:
- right-handed
- +X east, +Y up, +Z south/forward
- internal unit: Minecraft block; GLB unit: meter; 1 block = 1 meter
- origin: minimum corner of captured block region
- vectors: column vectors
- matrix serialization: column-major
- triangle front face: counter-clockwise when viewed from visible side
- exporter conversion must be deterministic; the selected basis aligns with glTF and requires no axis reflection

### 3.4 Nodes and meshes

SceneNode:
- stable document-local identifier
- optional parent identifier
- name
- local transform
- optional mesh reference

MeshData:
- positions
- optional normals
- UV coordinates
- optional vertex colors
- indices
- primitive groups/material assignments

Triangles are canonical interchange primitives. Split primitives by material. Do not use array position as persistent identity.

### 3.5 Materials and textures

MaterialData minimum:
- base color factor and optional texture reference
- alpha mode and cutoff
- double-sided flag
- emissive data where supported

TextureData:
- stable identifier
- MIME type and dimensions
- encoded bytes or package-relative blob reference
- source identifier and content hash where available
- provenance and redistribution status

A texture's presence in a Scene does not grant permission to publish or redistribute it.

### 3.6 Diagnostics

Capture diagnostics include:
- selected bounds and requested volume
- loaded/missing chunk counts
- visited/captured/skipped/unsupported block counts
- adapter failures
- texture/material fallback counts
- elapsed time and peak memory estimates
- warnings with stable codes and actionable messages

### 3.7 Serialization and package format

Do not prematurely commit to a custom ZIP container. GLB is the primary P0 artifact. Persistent project packaging is deferred until a concrete need is demonstrated.

## 4. Capture API

Proposed contracts (names illustrative):

```java
interface CaptureProvider {
    CaptureCapabilities capabilities();
    CaptureSession openSession(CaptureRequest request);
}

interface CaptureSession extends AutoCloseable {
    CaptureProgress progress();
    boolean isComplete();
    CaptureBatch captureNextBatch();
    SceneSnapshot finish();
    void cancel();
    @Override void close();
}
```

Requirements:
- Capture requests specify bounds, filters, fidelity options, limits, and cancellation policy.
- Sessions process bounded batches rather than scanning a large region in one uninterruptible operation.
- Providers declare supported content and limitations.
- Adapters are registered by content category and priority; failures are isolated and surfaced as diagnostics.
- Capture output contains plain immutable data only.
- The contract must clarify whether each batch is synchronous on the client thread or scheduled through a client-thread executor; never hide thread switching inside an adapter.

## 5. Thread and resource boundaries

| Execution context | Allowed responsibilities | Forbidden |
|---|---|---|
| Client/game thread | Read world, block states, chunk availability, block entities; copy primitive values | Long mesh optimization, compression, export, network upload |
| Render thread / render context | Only operations proven by target rendering API to require it | General world traversal or arbitrary worker tasks |
| Worker pool | Pure geometry processing, deduplication, texture packing, serialization, export, validation | Live World, BlockEntity, renderer, GPU object access |
| Network executor | Authentication, upload/download, response parsing | Live world access and rendering |
| UI thread | User interaction, progress display, result presentation | Blocking capture/export/network operations |

A SceneSnapshot is the boundary between Minecraft-owned state and pure processing. It must be deeply immutable or transfer ownership of buffers explicitly. No mutable arrays or buffers may be concurrently shared without a documented ownership model.

Capture tasks must support cancellation, bounded batches/time, explicit volume and memory budgets, chunk availability checks, progress/diagnostics, deterministic failure reporting and resource release on all terminal paths.

## 6. Export contract

ModelExporter consumes a Scene snapshot and export options; it must not access Minecraft APIs.

GLB is first because it can package geometry, materials and textures in one artifact and supports browser preview. OBJ/MTL is secondary. STL is geometry-only and belongs to the print pipeline. 3MF is deferred.

Every exporter must provide capability declaration, deterministic errors, cancellation where practical, output validation, fallback reporting and bounded memory behavior.

## 7. Preview and publishing

Preview should consume the same Scene/export representation used by external viewers. Cloud publishing is out of P0. When designed, use private-by-default uploads, server-side validation, separate ownership/visibility/share links, deletion and takedown procedures, and asset-rights checks.

## 8. Print pipeline

Printing requires watertightness/manifold checks, degenerate triangle detection, self-intersection/thin-wall diagnostics, scale/unit conversion, disconnected component analysis, and repair preview with user confirmation.

## 9. Quality strategy

- Scene schema unit tests and compatibility fixtures.
- Geometry property tests for transforms, winding, normals, bounds and degenerate inputs.
- Real-client capture tests for ordinary blocks, non-cube blocks, transparent blocks, resource packs, block entities, fluids and unsupported content.
- Thread-boundary tests proving worker code cannot depend on Minecraft runtime classes.
- GLB validation with independent validator and second viewer.
- Golden fixtures, large-region benchmarks, cancellation and failure-path tests.

## 10. Open technical spikes

1. Exact 26.3 client toolchain and clean launch.
2. Correct baked-model/quad capture, including transforms, tint, UVs, culling and resource packs.
3. Block entities/special renderers and render-context requirements.
4. Memory profiling and chunked snapshot decision.
5. Coordinate conversion and GLB fidelity in independent viewers.
6. Modded-block capability and fallback policy.
7. Asset provenance and redistribution policy.

## 11. Acceptance gate before implementation

Implementation may begin only after Scene schema and coordinates are accepted; Fabric capture spike passes; thread/snapshot contract is testable; P0 scope is frozen; asset policy is approved; and owner explicitly authorizes implementation.


## P0 implementation proposal

The consolidated owner-review package is [P0_IMPLEMENTATION_PROPOSAL.md](P0_IMPLEMENTATION_PROPOSAL.md). It defines the first user outcome, scope/non-goals, candidate version pins, logical module boundaries, capture lifecycle, initial resource budgets, acceptance matrix, implementation sequence, risks and explicit owner decisions. It remains a proposal; it does not authorize implementation. The six ADRs linked above record the proposed decisions and their validation requirements.
