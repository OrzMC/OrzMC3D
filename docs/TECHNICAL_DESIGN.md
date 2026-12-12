# OrzMC3D Technical Design Document

- Status: **Proposed — owner review required**
- Version: 0.1
- Product target: Minecraft Java Edition 26.2
- Initial integration: Fabric client mod
- Java baseline: 25 (revalidate against the chosen Minecraft/Fabric toolchain)
- Scope: architecture and contracts; not an implementation specification for every game-version API detail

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
  diagnostics
```

### 3.2 Metadata

`SceneMetadata`:
- sceneId
- name
- author / attribution (optional and user-controlled)
- sourceType (minecraft-world, imported-scene, other)
- minecraftVersion
- modLoader and relevant mod identifiers (optional)
- dimension identifier
- capture timestamp
- user-defined attributes

Do not store player UUIDs, account identifiers, or world paths by default. Any potentially identifying metadata must be opt-in.

### 3.3 Coordinate system

The protocol must explicitly define:
- handedness
- up axis
- forward axis
- linear unit (Minecraft block units internally)
- origin convention
- transform composition order
- winding order and normal convention

The first implementation should preserve a lossless Minecraft-space representation and define deterministic conversion to glTF coordinates at export time. Do not let exporter-specific axis conventions leak into capture code.

### 3.4 Nodes and meshes

`SceneNode`:
- stable node identifier
- optional parent identifier
- name
- local transform
- optional mesh reference
- optional material/semantic attributes

`MeshData`:
- positions
- normals (optional when derivable)
- UV coordinates
- vertex colors (optional)
- indices
- primitive groups / material assignments

Triangles are the canonical interchange primitive for the first version. Preserve enough source metadata to diagnose or reprocess geometry without requiring a live world.

### 3.5 Materials and textures

`MaterialData` should represent the subset needed by the first exporter:
- base color factor and optional texture reference
- alpha mode and cutoff
- double-sided flag
- metallic/roughness values where meaningful
- emissive data where supported

`TextureData`:
- stable identifier
- MIME type
- dimensions
- encoded bytes or package-relative blob reference
- provenance and license/redistribution status

A texture's presence in a Scene does not grant permission to publish or redistribute it.

### 3.6 Diagnostics

Capture diagnostics should include:
- selected bounds and requested volume
- loaded/missing chunk counts
- visited block count
- captured/skipped/unsupported block counts
- adapter failures
- texture/material fallback counts
- elapsed time and peak memory estimates
- warnings with stable codes and actionable messages

### 3.7 Serialization and package format

Use a versioned logical schema. Do not prematurely commit to a custom ZIP container until a concrete need is demonstrated.

For the first vertical slice:
- GLB is the primary interchange/export artifact.
- A small JSON schema or equivalent test fixture defines Scene semantics.
- If editable project persistence is later required, evaluate a ZIP package containing a manifest, scene document, binary geometry, and textures.
- Define migration rules before shipping a persistent project format.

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

Initial adapters:
- BlockModelCapture: baked block model quads and model transforms.
- BlockEntityCaptureAdapter: opt-in special handling for supported block entities.
- EntityCapture: deferred until the block-build path is stable.
- SpecialRendererCapture: separate capability, enabled only after API and thread requirements are proven.

## 5. Thread and resource boundaries

| Execution context | Allowed responsibilities | Forbidden |
|---|---|---|
| Client/game thread | Read world, block states, chunk availability, block entities; schedule bounded capture batches | Long mesh optimization, compression, export, network upload |
| Render thread / render context | Only operations proven by the target rendering API to require it | General world traversal or arbitrary worker tasks |
| Worker pool | Pure geometry processing, deduplication, texture packing, serialization, export, validation | Live World, BlockEntity, renderer, GPU object access |
| Network executor | Authentication, upload/download, response parsing | Live world access and rendering |
| UI thread | User interaction, progress display, result presentation | Blocking capture/export/network operations |

A `SceneSnapshot` is the boundary between Minecraft-owned state and pure processing. It must be deeply immutable or transfer ownership of buffers explicitly. No mutable arrays or buffers may be concurrently shared without a documented ownership model.

Capture tasks must support:
- cancellation and cleanup
- bounded batch size and time budget
- explicit maximum volume / memory budget
- chunk availability checks
- progress and diagnostics
- deterministic failure reporting
- resource release on success, failure, and cancellation

Proposed lifecycle:
`CREATED → VALIDATING → CAPTURING → SNAPSHOTTED → PROCESSING → EXPORTING → VALIDATING_OUTPUT → COMPLETED`
with terminal `FAILED` and `CANCELLED` states.

## 6. Export contract

`ModelExporter` consumes a Scene snapshot and export options; it must not access Minecraft APIs.

GLB is first because it can package geometry, materials, and textures in one artifact and supports browser preview. OBJ/MTL is a secondary interoperability option. STL is geometry-only and belongs to the print pipeline. 3MF is deferred until the print workflow and material semantics are defined.

Every exporter must provide:
- format capability declaration
- deterministic error reporting
- cancellation where practical
- output validation
- texture/material fallback reporting
- bounded memory behavior

## 7. Preview and publishing

Preview should consume the same Scene/export representation used by external viewers; avoid a separate geometry implementation that can drift from exported output.

Cloud publishing is out of P0. When designed:
- use private-by-default uploads
- validate file type, size, schema version, and resource limits server-side
- separate authentication, ownership, visibility, and share links
- provide user deletion and abuse/takedown procedures
- do not publish textures or assets unless the user has the necessary rights
- do not trust client-supplied metadata or claims

## 8. Print pipeline

Printing is not simply another GLB export. It requires:
- watertightness and manifold checks
- degenerate triangle detection
- self-intersection and thin-wall diagnostics
- scale and unit conversion
- disconnected component analysis
- repair preview and explicit user confirmation

STL can be the first print output. 3MF requires a separate decision on materials, units, and printer/slicer interoperability.

## 9. Quality strategy

- Scene schema unit tests and compatibility fixtures.
- Geometry property tests for transforms, winding, normals, bounds, and degenerate inputs.
- Capture tests in a real Minecraft client for ordinary blocks, non-cube blocks, transparent blocks, resource packs, block entities, fluids, and unsupported content.
- Thread-boundary tests proving worker code cannot depend on Minecraft runtime classes.
- GLB validation with an independent validator and a second viewer.
- Golden fixtures for deterministic output.
- Large-region performance and memory benchmarks.
- Cancellation and failure-path tests.

Compilation or mock tests alone do not constitute game-runtime acceptance.

## 10. Open technical spikes

1. Inspect the exact Minecraft 26.2 client rendering/model APIs and supported Fabric hooks.
2. Prove a correct BakedModel/Quad capture path, including model transforms, tint, UVs, face culling, and resource packs.
3. Determine which block entities require special renderer adapters and whether any capture operation requires render context.
4. Measure memory for dense selections and choose a chunked SceneSnapshot representation if needed.
5. Validate coordinate conversion and texture/material fidelity through GLB in independent viewers.
6. Define support boundaries for modded blocks and missing mod dependencies.
7. Decide how to represent and disclose asset provenance and redistribution restrictions.

## 11. Acceptance gate before implementation

Implementation may begin only after:
- Scene schema and coordinate convention are accepted.
- Fabric API spike confirms a viable capture path.
- Thread ownership and snapshot contract are testable.
- P0 scope and non-goals are frozen.
- License and asset-provenance policy is approved.
- Module boundaries and template-candidate boundaries are reviewed.
