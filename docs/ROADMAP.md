# OrzMC3D Roadmap

Current phase: **Research and design**. No implementation work is authorized by this roadmap alone.

## Phase 0 — Project foundation
- [x] Create OrzMC3D repository.
- [x] Establish product charter and agent rules.
- [x] Record initial TDD and template strategy.
- [ ] Review product scope and non-goals.
- [ ] Approve Scene schema and coordinate conventions.
- [ ] Approve platform/toolchain baseline.
- [ ] Approve licensing and asset-provenance policy.

## Phase 1 — Technical research and spikes (after design review)
- [ ] Minecraft 26.2 + Fabric Loom compatibility matrix.
- [ ] Baked model / quad extraction feasibility.
- [ ] Resource pack, tint, UV and texture fidelity.
- [ ] Block entity and special renderer adapter feasibility.
- [ ] Thread-boundary prototype and client-thread batching.
- [ ] SceneSnapshot memory benchmark and chunked storage decision.
- [ ] GLB export/viewer validation.
- [ ] Independent review of Meshify/pos2obj provenance and licensing.

## Phase 2 — P0 implementation authorization gate
Only begin after the owner approves:
- frozen P0 scope
- accepted TDD and ADRs
- exact dependency versions
- capture API and Scene schema
- memory and threading strategy
- test matrix and acceptance evidence
- license and asset policy

P0 target: a selected vanilla build becomes a textured GLB with diagnostics and independent-viewer validation.

## Phase 3 — Fidelity and product workflow
- special blocks and block entities
- resource-pack fidelity
- in-game preview and saved projects
- OBJ/MTL
- modded-content capability reporting

## Phase 4 — Publishing and community
- private-by-default upload
- ownership, visibility, sharing, deletion and abuse controls
- browser preview

## Phase 5 — 3D printing
- print validation and repair workflow
- scale and unit handling
- STL then 3MF after requirements validation

## Parallel governance track — Future mod template
- [ ] Track reusable candidates without extracting them.
- [ ] Validate the candidate baseline in a second independent mod.
- [ ] Extract a separate template repository only after evidence supports it.
- [ ] Add initializer, provenance, ownership manifest, and safe upgrade design.

## Explicit non-goals until separately approved
- Paper plugin adapter
- NeoForge or multi-loader support
- automatic cloud publishing
- public model marketplace
- automatic mesh repair
- automatic template upgrades
