# Research Notes

- Status: research/design documents exist for Issues #1–#5; runtime proof and owner decisions remain outstanding.
- Last reviewed: 2026-12-15
- Product target decision: Minecraft Java Edition 26.3 supersedes the original 26.2 proposal. The 26.2 report remains historical; see [Research 06 — 26.3 toolchain reassessment](research/06-minecraft-263-toolchain.md).

## Research reports

1. [Historical Minecraft 26.2 Fabric toolchain](research/01-fabric-262-toolchain.md)
6. [Minecraft 26.3 Fabric toolchain reassessment](research/06-minecraft-263-toolchain.md)
2. [Block-model and quad capture feasibility](research/02-model-capture-feasibility.md)
3. [Scene schema v1 and coordinate conventions](research/03-scene-schema-v1.md)
4. [Capture threading and memory design](research/04-threading-memory-design.md)
5. [Code, dependency and asset provenance policy](research/05-licensing-provenance-policy.md)

## P0 design package

- [P0 implementation proposal](P0_IMPLEMENTATION_PROPOSAL.md)
- [P0 design specification](P0_DESIGN_SPEC.md)
- [P0 feasibility and completeness audit](P0_DESIGN_AUDIT.md)

The design specification turns the audit's eight gaps into explicit contracts and fixtures. It does not replace the required 26.3 runtime spikes or owner approval.

## Consolidated findings

### Issue #1 — Toolchain

- The original 26.2 matrix is historical and is superseded by the owner's 26.3 target decision.
- Use the dedicated 26.3 reassessment for current candidates and migration risks.
- A clean 26.3 client launch and exact component compatibility remain unverified.
- Do not create production Gradle files during research.

### Issue #2 — Capture feasibility

- Ordinary baked block models are a credible P0 path.
- Meshify independently declares 26.2 support and baked-model export; treat it as implementation precedent only.
- P0 does not promise complete visual reproduction. Fluids, block entities, special renderers, animation, lighting and custom mod renderers need explicit adapters or diagnostics.
- Avoid raw OpenGL and framebuffer scraping. Use model/resource extraction and verify thread ownership on the exact target.
- A disposable real-client spike remains required.

### Issue #3 — Scene contract

- Proposed basis: right-handed, +X east, +Y up, +Z south/forward.
- One Minecraft block maps to one meter in GLB; origin is the capture region's minimum corner.
- Matrices use column vectors and column-major serialization; triangle winding and normals are defined.
- Scene schema v1 includes metadata, bounds, nodes, meshes, materials, textures and diagnostics.
- Texture provenance is per asset; embedding does not imply redistribution permission.
- This remains proposed until owner review; do not treat it as frozen.

### Issue #4 — Threading and memory

- Capture reads live Minecraft state only in the proven game/render-owned context.
- Workers consume immutable Minecraft-independent buffers only.
- Initial experiment targets 1–2 ms per tick (3 ms ceiling), 256–1,024 positions per batch, 64³ volume ceiling, 256 MiB raw Scene buffers and 512 MiB total working set.
- These are provisional guardrails, not performance guarantees. Benchmark and revise before P0.
- Missing chunks and resource reloads must never silently become air or stale data.

### Issue #5 — Licensing and provenance

- Fabric API and Loader repositories declare Apache-2.0; Loom declares MIT.
- Meshify is MIT but documents pos2obj ancestry and attribution; no code copying without file-level provenance review.
- Minecraft, resource-pack and mod assets are separate from code licenses.
- Local export, private upload and public redistribution are distinct workflows; private-by-default is not a rights grant.
- Unknown asset redistribution status must fail closed for public upload.
- Product source license and future template license remain owner decisions; no LICENSE file was changed.

## Existing PluginTemplate research

Reviewed:
- OrzMC/PluginTemplate README
- docs/architecture.md
- template-manifest.json
- docs/initializer.md
- docs/template-upgrades.md
- docs/roadmap.md

Reusable governance patterns:
- agent-friendly evidence-based workflow
- independent core/platform boundary
- lifecycle/resource ownership
- dry-run-first initializer
- immutable generation provenance
- managed/user/protected path ownership
- three-way merge and stop-on-conflict upgrades
- isolated runtime acceptance
- maintenance scope and explicit roadmap gates

Not directly reusable:
- Paper plugin lifecycle, Bukkit command model, plugin.yml, Folia scheduler adapters, MockBukkit tests and Hangar-specific configuration.

## Meshify review

Reference: https://github.com/BakerIsCoding/Meshify

The current README describes a client-side Fabric mod that exports vanilla/modded baked models and has separate handling for fluids and block entities. It declares support for Minecraft 26.2. The repository LICENSE is MIT and attributes the original Pos2Obj Region Exporter author; the README says Meshify is based on pos2obj.

Treatment:
- use as a technical reference, not a runtime dependency or direct fork
- prefer clean-room implementation
- if reuse is proposed, inspect file-level history and upstream provenance and retain required notices
- separately audit all Minecraft, resource-pack and mod assets

## Issue #6 consolidation

- [P0 implementation proposal](P0_IMPLEMENTATION_PROPOSAL.md) prepared for owner review.
- Six proposed ADRs are in [adr/](adr/).
- The proposal and design specification reconcile the research into one P0 scope, detailed behavior contracts, candidate dependency matrix, architecture, fixture matrix, acceptance criteria, implementation sequence and owner decision list.
- This is a design deliverable, not runtime proof or implementation authorization.

## Research exit criteria

Research documents for Issues #1–#5 are now present. Research completion does not mean implementation readiness. Before P0:
- resolve the 26.3 stable toolchain combination and launch a clean 26.3 client
- complete the model/quad capture spike and GLB viewer comparison
- obtain owner approval for Scene schema and coordinate convention
- measure tick impact, heap use and cancellation behavior
- obtain owner approval for licensing and asset policy
- consolidate findings into Issue #6 and obtain explicit implementation authorization
