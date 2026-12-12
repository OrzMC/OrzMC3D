# Research Notes

- Status: research reports completed for Issues #1–#5; owner review and runtime spikes remain.
- Last reviewed: 2026-12-13

## Research reports

1. [Minecraft 26.2 Fabric toolchain](research/01-fabric-262-toolchain.md)
2. [Block-model and quad capture feasibility](research/02-model-capture-feasibility.md)
3. [Scene schema v1 and coordinate conventions](research/03-scene-schema-v1.md)
4. [Capture threading and memory design](research/04-threading-memory-design.md)
5. [Code, dependency and asset provenance policy](research/05-licensing-provenance-policy.md)

## Consolidated findings

### Issue #1 — Toolchain

- Keep Minecraft 26.2 as the proposed target.
- Candidate baseline: Java 25, Loader 0.19.3, Fabric API 0.161.1+26.2, Loom 1.17 stable release, Gradle 9.5.1, unobfuscated names and net.fabricmc.fabric-loom.
- Stable Loom 1.17 is confirmed; a clean 26.2 client launch still requires a disposable spike.
- Do not create Gradle files or change the target version during research.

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
- The proposal reconciles the five research reports into one P0 scope, candidate dependency matrix, architecture, acceptance matrix, implementation sequence and owner decision list.
- This is a design deliverable, not runtime proof or implementation authorization.

## Research exit criteria

Research documents for Issues #1–#5 are now present. Research completion does not mean implementation readiness. Before P0:
- verify the selected stable Loom 1.17 artifact and launch a clean 26.2 client
- complete the model/quad capture spike and GLB viewer comparison
- obtain owner approval for Scene schema and coordinate convention
- measure tick impact, heap use and cancellation behavior
- obtain owner approval for licensing and asset policy
- consolidate findings into Issue #6 and obtain explicit implementation authorization
