# ADR-0005 — P0 export format

- Status: **Proposed — owner approval required**
- Date: 2026-12-13
- Related: Issue #6; TDD §6; [P0 Design Specification](../P0_DESIGN_SPEC.md)

## Context
The first milestone needs a portable artifact that carries mesh geometry, material definitions and textures and can be inspected independently of Minecraft.

## Decision proposal
- GLB (binary glTF 2.0) is the only required P0 export format.
- Exporter consumes an immutable SceneSnapshot and has no Minecraft dependency.
- Embed supported texture payloads in local GLB, with provenance metadata and an adjacent provenance report where the format cannot express policy details.
- Validate output with an independent structural validator and at least two independent viewer implementations across the acceptance suite.
- OBJ/MTL is deferred to P1; STL/3MF to the print pipeline.

## Alternatives
OBJ/MTL is less self-contained; STL discards texture/material semantics; a custom archive is not justified for P0.

## Consequences
GLB becomes the first artifact-level acceptance boundary. Unsupported material/alpha semantics must be diagnosed. Embedded textures do not confer redistribution permission.

## Validation required
Check geometry, normals, winding, UVs, alpha and texture embedding; verify an asymmetric fixture in a second viewer; test cancellation and incomplete-file cleanup.

## References
- https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html
- ../research/03-scene-schema-v1.md
- ../research/05-licensing-provenance-policy.md
