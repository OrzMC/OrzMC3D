# ADR-0002 — Scene protocol and coordinate conventions

- Status: **Proposed — owner approval required**
- Date: 2026-12-13
- Related: Issue #3; TDD §3; [P0 Design Specification](../P0_DESIGN_SPEC.md)

## Context
Capture, processing, exporters, preview and future sharing need a Minecraft-independent interchange contract.

## Decision proposal
Define a versioned immutable SceneDocument independent of Minecraft/Fabric/Paper, containing schemaVersion, metadata, coordinateSystem, bounds, nodes, meshes, materials, textures and diagnostics.
- Document-scoped IDs; optional canonical content hashes for deduplication.
- Triangle primitives grouped by material.
- Per-texture provenance and redistribution status.
- No player UUID, account ID, server address or absolute world path by default.

Coordinate contract:
- Right-handed; +X east, +Y up, +Z south/forward.
- One internal unit equals one Minecraft block; GLB export maps one block to one meter.
- Origin is the minimum corner of the selected integer block region.
- Column vectors; 4×4 matrices serialized column-major.
- Deterministic transforms, triangle winding and normalized normals.
- Bounds distinguish integer block bounds from continuous geometric bounds.

## Alternatives
Minecraft-native types in Scene and exporter-specific coordinate conventions are rejected because they couple downstream components and make conversion ambiguous.

## Consequences
Scene becomes a cross-module compatibility boundary. Breaking changes require a major schema version. Texture embedding does not grant redistribution permission.

## Validation required
Approve axes, origin and units; validate an isolated block and asymmetric multi-block fixture in an independent GLB viewer; test transforms, winding, normals, UVs, bounds and schema evolution.

## Owner decisions
1. Approve axis/origin/unit contract.
2. Approve document-scoped IDs with optional canonical hashes (recommended).
3. Approve attribution metadata as opt-in.
4. Approve the proposed identity policy: document UUID per export; resource IDs document-scoped; canonical hashes optional for deduplication only.

## References
- https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html
- ../research/03-scene-schema-v1.md
