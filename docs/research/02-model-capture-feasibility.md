# Research 02 — Fabric block-model and quad capture feasibility

- Status: Feasible for a constrained P0; runtime proof still required.
- Checked: 2026-12-15
- Target update: Minecraft 26.3; this report's earlier API observations are not 26.3 runtime proof.
- Related: https://github.com/OrzMC/OrzMC3D/issues/2

## Conclusion

A client-side capture path based on block states and active baked block models is credible for ordinary model-rendered blocks. It is not a complete capture of everything visible in the game.

Meshify's current README declares Minecraft 26.2 support and describes baked-model export for vanilla and modded blocks, with separate fluid and block-entity handling. This is an implementation precedent, not an API guarantee and not permission to copy its code.

P0 should support ordinary baked block models first. Fluids, block entities, entities and custom renderers must be explicitly deferred or diagnosed as unsupported.

## Proposed capture pipeline

1. Validate dimension, bounds and chunk availability.
2. On a game-owned execution context, snapshot block positions and states in bounded batches.
3. Resolve the model corresponding to each block state.
4. Obtain quads with correct directional and unculled semantics.
5. Resolve sprite/texture and UV mapping against the active resource/model state.
6. Resolve tint indices using the relevant color provider and world context.
7. Convert quad vertices to world coordinates, subtract the capture origin and triangulate deterministically.
8. Preserve render/material classification and source identifiers.
9. Transfer only immutable primitive data and copied texture bytes to worker processing.
10. Generate GLB and validate independently.

Exact 26.3 class/method names, model APIs, rendering changes and scheduling hooks must be confirmed against named game sources and resolved artifacts in a disposable spike. This report does not treat internal methods as stable API contracts.

## Coverage matrix

| Content | Method | P0 position | Caveat |
|---|---|---|---|
| Full cubes | Baked model quads | Include | Verify six faces and culling |
| Stairs, fences, doors, rails, plants | Baked model quads | Include | Multipart geometry and state variants |
| Weighted/random models | Game-consistent model selection | Include if correctly resolved | Must use matching state/seed semantics |
| Glass/leaves/cutout | Quads plus material classification | Limited include | Alpha mode and transparency sorting |
| Fluids | Dedicated fluid adapter | Defer | Not guaranteed to be ordinary block-model quads |
| Resource packs | Active sprites/atlas | Include tested cases | Reload epoch, animation and extra channels |
| Tintable blocks | Tint index plus color provider/context | Include tested cases | Biome and position can affect color |
| Block entities | Explicit per-type adapters | P1 | Text, inventory, patterns, animation and renderer output |
| Special renderers/entities | Dedicated adapter or diagnostic | Later | May require render context or extracted render state |
| Modded blocks | Standard baked-model path where applicable | Best effort | Custom rendering needs mod-specific adapters |

## Fidelity rules

- Preserve directional and unculled quad distinctions; avoid accidental duplication.
- Do not infer neighbor occlusion from geometry alone. Initial capture should preserve the game's emitted quads; optimization culling is a separate tested stage.
- Do not bake dynamic lighting into base color by default. Document whether colors represent texture albedo or captured lit appearance.
- Resolve atlas sprite rectangles before exporting texture UVs.
- Capture must use one coherent model/resource reload epoch. Reload during capture should invalidate or cancel the session.
- Preserve alpha semantics. Opaque, cutout and blend paths need different material treatment.
- Model-space geometry does not include all shader effects, animated textures, custom renderers or GPU-only effects.

## 26.3 rendering implications

Fabric's 26.3 release notes identify rendering as a major area of technical change. Do not assume 26.2 render/model APIs or thread ownership carry forward unchanged; confirm the exact 26.3 client behavior. Avoid raw OpenGL and framebuffer scraping. Fabric rendering documentation describes the modern extraction/render-state direction. OrzMC3D should avoid raw OpenGL, framebuffer scraping and assumptions that render-owned state is safe on workers. P0 should extract model/resource data, not render a frame and read pixels back.

## Disposable spike

1. Launch a clean 26.3 Fabric client with the selected candidate toolchain.
2. Capture stone, stairs, fence, door, glass, leaves, torch, slab, water, tintable foliage and one resource-pack block.
3. Record quad count, vertex positions, UVs, tint index, sprite identity and render classification.
4. Compare geometry and textures in-game and in an independent GLB viewer.
5. Repeat with a non-default resource pack and both graphics backends where supported.
6. Test resource-pack reload during capture.
7. Record explicit limitations for a chest/sign, a fluid and one custom-rendered modded block.
8. Repeat capture and compare canonicalized output for determinism.

## P0 acceptance

- All designated ordinary-model fixtures produce correct geometry.
- UV orientation and sprite crop are correct in a second GLB viewer.
- Tint works for tested fixtures and contextual limitations are documented.
- No raw OpenGL or framebuffer scraping.
- Workers never access live world/model/render objects.
- Unsupported content produces actionable diagnostics, not silent omission.

## Sources

- Fabric 26.3 porting note: https://fabricmc.net/2026/09/15/263.html
- Fabric 26.3 porting guide: https://docs.fabricmc.net/develop/porting/index
- Fabric rendering concepts: https://docs.fabricmc.net/develop/rendering/basic-concepts
- Meshify README (26.2 support noted at time of review; not evidence of 26.3 compatibility): https://github.com/BakerIsCoding/Meshify
- Fabric API releases: https://github.com/FabricMC/fabric-api/releases


## Source-level implementation cross-check (Meshify, reviewed 2026-12-13)

The current Meshify source provides useful implementation observations beyond its README:

- Its 26.1+ conditional path resolves models through the client model manager's BlockStateModelSet and collects BlockStateModelPart values using a seeded random source.
- Its 26.1+ quad compatibility helper reads sprite and tint from BakedQuad material information, positions from quad.position(corner), and packed UV values which it converts into sprite-relative UVs.
- The scanner reads ClientLevel block states incrementally and branches to dedicated exporters for fluids and selected block entities before falling back to ordinary model capture.
- It checks unloaded chunks before scanning, but its current warning says unloaded blocks export as air. OrzMC3D should improve this: missing chunks must be explicit gaps or a validation failure, never indistinguishable from air.
- The source uses compile-time version conditionals; these are implementation observations, not proof that every call is a stable public API or that the same exact call sequence is suitable for OrzMC3D.

Reviewed source files:
- https://github.com/BakerIsCoding/Meshify/blob/master/src/main/java/com/norwood/meshify/export/RegionExporter.java
- https://github.com/BakerIsCoding/Meshify/blob/master/src/main/java/com/norwood/meshify/export/BakedQuads.java
- https://github.com/BakerIsCoding/Meshify/blob/master/src/main/java/com/norwood/meshify/ExportJob.java

This cross-check strengthens the feasibility assessment, but does not remove the requirement for an independent 26.3 spike. No Meshify code was copied.
