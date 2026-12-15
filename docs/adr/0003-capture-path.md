# ADR-0003 — P0 capture path

- Status: **Proposed — owner approval required**
- Date: 2026-12-13
- Related: Issue #2; TDD §4, §5; [P0 Design Specification](../P0_DESIGN_SPEC.md)

## Context
Minecraft visuals include baked models, fluids, block entities, entities and custom renderers. The first release needs a tractable subset without claiming full visual fidelity.

## Decision proposal
P0 captures ordinary block-state baked models from the active client model/resource state:
1. Validate selection, dimension and loaded-chunk coverage.
2. Read block states in bounded game-owned batches.
3. Resolve matching model/model parts and quads using game-consistent state/random semantics.
4. Preserve directional and unculled quads, model transforms, UVs, tint and render/material classification where supported.
5. Resolve sprites against one coherent resource reload epoch.
6. Convert geometry to the Scene coordinate contract.
7. Copy primitive data and texture bytes before worker processing.
8. Emit diagnostics for unsupported content and adapter failures.

P0 does not promise full reproduction of the rendered frame. Fluids, block entities, entities, animated texture state, dynamic lighting, shader effects and custom renderer output are deferred unless separately approved.

## Alternatives
Framebuffer/GPU readback is rejected because it loses semantic geometry/material data and is backend-sensitive. Copying Meshify is rejected; it is reference-only. Attempting all special content in P0 is rejected as too broad.

## Consequences
P0 GLB represents supported model geometry and source textures, not a pixel-perfect render. Standard baked-model modded blocks may work best-effort; custom renderers are unsupported. Missing chunks must fail validation or be explicitly represented, never silently become air.

## Validation required
Run the disposable 26.3 capture spike. Confirm actual API access, thread ownership, model selection, culling, tint, UV and sprite extraction. Compare fixtures in-game and in a second GLB viewer. No production implementation before owner approval.

## References
- https://docs.fabricmc.net/develop/rendering/basic-concepts
- https://fabricmc.net/2026/09/15/263.html
- https://github.com/BakerIsCoding/Meshify
- ../research/02-model-capture-feasibility.md
