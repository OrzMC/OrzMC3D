# Research 03 — Scene schema v1 and coordinate conventions

- Status: Proposed contract for owner review; not frozen.
- Checked: 2026-12-13
- Related: https://github.com/OrzMC/OrzMC3D/issues/3

## 1. Contract principles

- Scene is independent of Minecraft, Fabric, Paper, renderers and exporters.
- Scene is an immutable snapshot, not a live world view.
- Captured and omitted content must be explicit; never silently claim completeness.
- Coordinates are deterministic and game-neutral.
- Schema version and Minecraft version are independent.

## 2. Proposed coordinate contract

Use a right-handed, Y-up coordinate system:

| Axis | Meaning | Positive direction |
|---|---|---|
| +X | East | Minecraft east |
| +Y | Up | Minecraft up |
| +Z | South / forward | Minecraft south |

- Handedness: right-handed.
- Internal unit: one Minecraft block.
- GLB unit: one meter; one block maps to one meter.
- Origin: minimum corner of the captured integer block region.
- A block at (x,y,z) occupies [x,x+1] × [y,y+1] × [z,z+1].
- Subtract the capture origin from all positions.
- +Z is canonical forward, matching glTF +Z forward.
- Normals use the same basis and are normalized.
- Triangle front face is counter-clockwise when viewed from the visible side.
- Any future handedness-changing conversion must reverse winding and transform normals consistently.

This basis matches glTF's right-handed, +Y-up, +Z-forward convention, avoiding an axis flip at export.

## 3. Transform convention

- Vectors are column vectors.
- Matrices are 4×4 affine transforms, serialized as 16 numbers in column-major order.
- Composition: worldMatrix = parentWorldMatrix × localMatrix.
- A local point is transformed as worldMatrix × point.
- A node uses TRS or matrix, never both.
- Prefer TRS for ordinary nodes.
- P0 may use one identity root node with meshes already in scene coordinates.

## 4. Proposed logical schema

SceneDocument:
- schemaVersion: "1.0"
- metadata
- coordinateSystem
- bounds
- nodes[]
- meshes[]
- materials[]
- textures[]
- diagnostics[]

Metadata required:
- sceneId (UUID per document)
- name
- createdAt (RFC 3339 UTC)
- sourceType (minecraft-world for P0)
- sourceVersion
- dimensionId
- captureOrigin (integer world block coordinate)

Optional, user-controlled: author/display attribution, loader/mod identifiers, notes and tags.

Never include player UUID, account identifier, absolute world path, server address or personal metadata by default.

CoordinateSystem required:
- handedness: right
- upAxis: +Y
- forwardAxis: +Z
- internalUnit: minecraft-block
- exportUnit: meter
- metersPerUnit: 1.0
- origin: capture-min-corner
- matrixLayout: column-major
- vectorConvention: column-vector

Bounds:
- local-space min/max and dimensions
- source bounds as inclusive integer block coordinates
- geometric bounds as continuous coordinates with exclusive maximum edges

Nodes:
- id unique within document
- name
- optional parentId and meshId
- translation/rotation/scale OR matrix
- optional extras

Meshes:
- id and name
- one or more primitives
- positions, optional normals, UV0, optional vertex colors, indices and materialId
- triangles are canonical interchange topology
- split primitives by material; do not use implicit per-vertex material changes

Materials:
- base color factor and optional texture ID
- alpha mode OPAQUE / MASK / BLEND
- alpha cutoff for MASK
- double-sided
- emissive factor where supported
- neutral PBR defaults; do not invent metallic/roughness values from Minecraft lighting

Textures:
- document-local ID, MIME type, dimensions
- encoded bytes or package-relative blob reference
- source identifier and optional content hash
- provenance classification and redistribution status

Diagnostics:
- stable code
- severity INFO / WARNING / ERROR
- category and user-readable message
- optional block position/source object ID
- bounded non-sensitive details

Summary counts: requested, visited, captured, skipped, unsupported blocks; missing chunks; adapter failures; texture fallbacks; peak memory estimate.

## 5. IDs and deduplication

- IDs unique within a document; not necessarily stable between separate captures.
- UUIDs for document and externally referenced node identity.
- Mesh/material/texture IDs may use deterministic content hashes over canonical data and schema version.
- Deduplicate only after canonicalization and include all semantically relevant attributes in the hash.
- Never use array index as persistent identity.
- Geometry sharing is valid only if material assignment and vertex attributes remain equivalent.

## 6. Texture policy

- Local Scene may embed texture bytes, subject to local-use product policy.
- Embedded bytes do not imply public redistribution permission.
- Track provenance and permission per texture.
- Public upload must reject or strip unknown/prohibited assets pending user action.

## 7. Versioning

- schemaVersion uses major.minor.
- Major changes are incompatible and require migration or rejection.
- Minor changes are additive optional fields with safe defaults.
- Preserve unknown optional fields where feasible; reject unknown required semantics.
- Minecraft and Scene schema versions are separate.
- Do not define a ZIP project container in v1. GLB is the first interchange artifact.

## 8. Representative fixture

One isolated stone block at world coordinate (10,64,20):
- capture origin (10,64,20)
- local bounds min (0,0,0), max (1,1,1)
- eight corner positions
- six exposed quads, triangulated into twelve triangles
- one material referencing the stone texture
- one texture record marked vanilla asset / redistribution unknown
- one node referencing one mesh
- no player identity or absolute world path

Actual emitted faces depend on neighbors and capture policy; this fixture describes an isolated exposed block.

## 9. Owner decisions

- Approve +X east / +Y up / +Z south.
- Approve one block = one meter in GLB.
- Choose UUIDs versus content hashes for resource IDs.
- Approve texture redistribution status vocabulary.
- Approve author attribution as opt-in (recommended).

## Sources

- Khronos glTF 2.0 specification, coordinate system and units: https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html
- Fabric rendering concepts: https://docs.fabricmc.net/develop/rendering/basic-concepts
