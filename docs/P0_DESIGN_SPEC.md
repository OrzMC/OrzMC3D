# P0 Design Specification — Selection, Capture, Scene and GLB

- Status: Proposed normative design for owner review; not implementation authorization.
- Target: Minecraft Java Edition 26.3, Fabric client-only.
- Scope: bounded local region → supported baked-model subset → immutable Scene → textured GLB → independent validation.
- Related: P0_IMPLEMENTATION_PROPOSAL.md, P0_DESIGN_AUDIT.md, Issues #1–#6.

## 1. Product contract

P0 exports the supported static model representation of a selected region. It does not promise pixel-perfect reproduction of the Minecraft frame or universal compatibility with every block, mod or renderer. The export must disclose omitted or degraded content through stable diagnostics and a visible summary.

Successful completion means: the user deliberately selected a bounded region, all requested positions were accounted for, supported geometry and texture data were captured under one resource epoch, a self-contained GLB was written locally, structural validation passed, and the artifact opened correctly in an independent viewer.

## 2. Selection interaction contract

### 2.1 Interaction
- Use two explicit corner points in the current client world (selection point A and point B).
- Show both points and the resulting axis-aligned box in-world; show integer dimensions and total block volume in the UI.
- Provide clear, reset, cancel and start-capture actions. Starting capture is disabled until both points exist and validation passes.
- Selection is bound to the current dimension and world session. Dimension change, disconnect or world replacement invalidates the selection and cancels an active job.
- Selection is not silently persisted between worlds or sessions in P0.

### 2.2 Bounds semantics
- Both selected block positions are inclusive.
- Normalize coordinates into minBlock and maxBlockInclusive on each axis.
- Integer dimensions are maxInclusive - min + 1; volume is the product of the three dimensions using overflow-safe arithmetic.
- Geometry origin is the minimum block corner (minX, minY, minZ). A full block at the minimum position begins at local (0,0,0).
- The proposed hard limit is 64 × 64 × 64 = 262,144 positions. Reject larger selections with an actionable diagnostic; no hidden truncation.
- Validate all intersecting chunks before capture. Unloaded chunks are an explicit validation failure by default, never interpreted as air.
- Report requested, loaded, visited, captured, skipped and unsupported position counts separately.

## 3. Capture semantics

### 3.1 Supported subset
- P0 guarantees only fixture-tested ordinary static baked block-state model geometry.
- Full cubes, slabs, stairs, fences, doors, rails, plants and torches are representative test categories, not blanket compatibility promises for all implementations or mods.
- Standard modded baked models are best-effort only when they use the supported model path.
- Fluids, block entities, entities, particles, animated textures/models, dynamic lighting, custom renderers and arbitrary GPU output are unsupported in P0.

### 3.2 Determinism and visibility
- Resolve model geometry from the actual block state and the target version's supported model pipeline.
- Define and record the random seed policy. Repeated captures of an unchanged fixture, world state and resource epoch must produce equivalent canonical Scene geometry/material data.
- Define face visibility/culling against neighboring block state using the target version's supported semantics. Do not assume that retaining all quads or dropping all directional quads is correct.
- Preserve directional and unculled geometry according to the model pipeline. Internal-face behavior must be tested with adjacent opaque blocks.
- Any context-sensitive model behavior not faithfully representable must be diagnosed and documented as unsupported or degraded.

### 3.3 Thread and epoch boundary
- All world/model/resource operations run only in the exact client or render-owned context proven by the 26.3 spike.
- Workers receive copied primitive geometry, stable identifiers, immutable texture bytes and plain diagnostic records only.
- No World, BlockState, BlockEntity, live model, renderer, atlas, GPU handle or other Minecraft runtime object crosses into worker/export packages.
- Capture is associated with one world/dimension identity and one resource/model reload epoch. A reload or world change cancels the job; output from mixed epochs is forbidden.

## 4. Texture and material contract

- Convert atlas-relative sprite coordinates into standalone embedded texture images and sprite-local UV coordinates. The exact extraction API and pixel-copy lifecycle must be proven on 26.3.
- Preserve source image width, height, channel data and alpha; document color-space assumptions. Do not silently flatten alpha.
- Deduplicate textures only when canonical pixel content and relevant encoding semantics match.
- Preserve UV orientation and sprite crop; validate with asymmetric checker/numbered test textures to expose flips, rotations and atlas bleed.
- P0 material mapping: opaque content → glTF OPAQUE; binary cutout content → MASK with explicit alpha cutoff; genuinely blended content → BLEND only when source semantics can be identified and the viewer result is acceptable.
- If alpha/render classification cannot be determined reliably, emit a diagnostic and use an explicitly documented fallback; never silently claim fidelity.
- Tint must be evaluated with the correct block position, state and required world context where supported. Record which tint contexts were tested. Untested biome/context-dependent tint is unsupported or degraded, not assumed correct.
- Animated texture frames, dynamic lighting, ambient occlusion reconstruction and shader effects are out of scope.

## 5. Scene v1 proposed contract

### 5.1 Coordinates and transforms
- Right-handed coordinates: +X east, +Y up, +Z south/forward.
- Internal unit is one Minecraft block; GLB maps one block to one meter.
- Local origin is the minimum corner of the selected integer region.
- Block bounds are inclusive integer coordinates; geometric bounds are continuous local-space min/max with exclusive maximum edges for unit block extents.
- Column vectors; 4×4 matrices serialized column-major; world = parent × local.
- Triangle winding is counter-clockwise when viewed from the visible/front side; normals are normalized and transformed consistently.

### 5.2 Identity and metadata
- Scene schema version is independent of Minecraft version.
- IDs are unique within a document. Document ID is a per-export UUID; mesh/material/texture content hashes may be used for canonical deduplication but are not cross-export identity guarantees.
- Required metadata: schema version, export name, creation time, source game version, dimension identifier, capture origin and capture summary.
- Do not include player UUID, account ID, server address, absolute world path or other personal identifiers by default.
- Optional author attribution is user-controlled.

### 5.3 Required document content
- SceneDocument contains metadata, coordinateSystem, sourceBounds, geometricBounds, nodes, meshes, materials, textures, diagnostics and captureSummary.
- Mesh primitives contain positions, normals, UV0, optional vertex colors, indices and one material reference; triangle topology is canonical.
- Textures carry MIME type, dimensions, content hash, source identifier, origin category and redistribution status.
- Diagnostics have stable code, severity, category, user-facing message and optional non-sensitive position/source reference.
- Capture summary includes requested, visited, captured, skipped and unsupported counts, missing chunks, adapter failures, texture fallbacks and peak memory estimate.

### 5.4 Owner decisions remain explicit
- This specification recommends the coordinate contract, document-scoped identity and optional canonical content hashes.
- These recommendations do not become frozen ADR decisions until owner approval.
- Unknown texture redistribution status remains unknown; local export is not permission to redistribute.

## 6. GLB 2.0 output contract

- GLB is the only required P0 artifact. The exporter consumes Scene data only and has no Minecraft/Fabric dependency.
- Embed supported texture images and reference them through valid glTF image/texture/material relationships.
- Use glTF-compatible accessors and bufferViews with required alignment; ensure indices remain within accessor bounds and all numeric vertex data is finite.
- Validate GLB magic, version, declared total length, JSON/BIN chunk types and lengths, chunk alignment, buffer/accessor ranges, index ranges, node/scene references, image MIME types, texture references and material alpha modes.
- Validate geometric bounds, normals, winding and UVs against known fixtures.
- Write to a temporary file in the destination filesystem, flush/close, validate, then atomically replace/move to the final destination where supported. Never leave a partial file presented as complete.
- If destination exists, ask for explicit overwrite confirmation in the UI; never silently overwrite.
- On cancellation/failure, delete temporary output and report the failure. A previously completed destination must remain intact.
- Produce an adjacent provenance report when relevant provenance cannot be represented safely in GLB metadata.
- Required acceptance: one independent structural validator and at least two independent viewers or viewer implementations across the full acceptance suite.

## 7. Diagnostics and failure policy

Diagnostics must use stable machine-readable codes and user-readable messages. Initial required categories:
- SELECTION_INVALID / SELECTION_TOO_LARGE
- WORLD_CHANGED / DIMENSION_CHANGED / RESOURCE_RELOAD
- CHUNK_UNLOADED
- BLOCK_MODEL_UNSUPPORTED / MODEL_ADAPTER_FAILURE
- TINT_UNSUPPORTED / TINT_CONTEXT_MISSING
- SPRITE_NOT_FOUND / TEXTURE_EXTRACTION_FAILED / TEXTURE_BUDGET_EXCEEDED
- GEOMETRY_BUDGET_EXCEEDED / WORKING_SET_BUDGET_EXCEEDED
- CAPTURE_CANCELLED / EXPORT_CANCELLED
- DESTINATION_EXISTS / OUTPUT_WRITE_FAILED / GLB_VALIDATION_FAILED
- ASSET_PROVENANCE_UNKNOWN

Default behavior is fail closed for missing chunks, mixed resource epochs, invalid output and exhausted hard budgets. Unsupported blocks may be skipped only if the resulting artifact is visibly marked incomplete and the summary enumerates omissions. P0 must not report an unqualified success for a partial export.

## 8. Performance and resource acceptance

Initial values are guardrails to test, not guarantees:
- Selected volume ceiling: 262,144 block positions.
- Capture target: 1–2 ms per client tick, with a 3 ms ceiling for a scheduled batch.
- Initial batch: 256–1,024 positions, dynamically reduced by elapsed time and allocation pressure.
- Raw Scene buffers: 256 MiB.
- Additional capture/export working set: 512 MiB (must be clarified as additional retained memory, not total process heap).
- Decoded texture budget: 128 MiB.

Measure on a named low-memory integrated-GPU laptop and a desktop. Record median/p95 batch time, worst tick impact, allocation rate, peak additional heap, peak texture memory, export duration, output size and cancellation latency. Test 16³, 32³, 48³ and 64³ selections with dense multipart geometry and high texture diversity. Any revised budget must cite measurements.

## 9. Required fixture matrix

| Fixture | Expected assertion |
|---|---|
| Isolated stone block | Bounds, six exposed faces, normals, UV and texture reference |
| Two adjacent opaque cubes | Shared/internal faces follow defined culling semantics |
| Asymmetric L-shaped multi-block build | Axis orientation, origin, transforms, winding and bounds |
| Chunk-boundary selection | Correct loaded-chunk validation; unloaded chunk never becomes air |
| Slab, stairs, fence, door, rail, plant and torch | Representative non-cube/multipart geometry |
| Repeated deterministic capture | Canonical geometry/material output is equivalent |
| Cutout and translucent fixtures | Correct OPAQUE/MASK/BLEND classification or explicit diagnostic |
| Biome/position-tinted block | Correct context-dependent tint or explicit unsupported diagnostic |
| Non-default resource pack | Sprite extraction, UV crop and provenance |
| Resource reload during capture | Safe cancellation; no mixed-epoch artifact |
| Missing sprite/model | Stable diagnostic and visible incomplete status |
| High texture diversity + dense geometry | Geometry and texture budgets enforced without OOM |
| Cancel during capture and export | Bounded cancellation, buffers/temp files released |
| Existing destination and disk failure | No silent overwrite; prior final artifact remains intact |
| GLB opened in independent viewers | Geometry/material/texture fidelity and valid references |

Each fixture records exact Minecraft build, Loader/API versions, resource-pack state, expected geometry/material/diagnostic outcome and evidence artifact.

## 10. Gate sequence

1. Design closure: owner reviews this specification and proposed ADR decisions.
2. Disposable 26.3 compatibility spike: exact stable toolchain, clean build and client launch.
3. Disposable capture spike: model selection, quads, culling, UV/sprite pixels, tint, alpha/material semantics, thread ownership and reload cancellation.
4. Pure format spike: synthetic Scene → GLB, golden coordinate fixtures, structural validator and independent viewers.
5. Explicit owner authorization for production P0 implementation.
6. Production P0 implementation and full fixture/performance acceptance.

Passing a compile or tiny demo is not equivalent to P0 acceptance. No production implementation is authorized by this specification.