# OrzMC3D Roadmap

Current phase: **Research and design — P0 proposal ready for owner review**. No implementation work is authorized by this roadmap alone.

## Phase 0 — Project foundation
- [x] Create OrzMC3D repository.
- [x] Establish product charter and agent rules.
- [x] Record initial TDD and template strategy.
- [x] Consolidate P0 scope and non-goals into an owner-review proposal.
- [ ] Approve Scene schema and coordinate conventions.
- [ ] Approve platform/toolchain baseline.
- [ ] Approve licensing and asset-provenance policy.

## Phase 1 — Research reports (Issues #1–#5)
- [x] Historical Minecraft 26.2 + Fabric toolchain research report.
- [ ] Minecraft 26.3 toolchain reassessment and clean-client spike.
- [x] Baked-model / quad capture feasibility report and disposable spike plan.
- [x] Scene schema v1 and coordinate convention proposal.
- [x] Threading, batching and memory design proposal.
- [x] Code, dependency and Minecraft asset provenance policy.
- [ ] Reassess 26.3 toolchain candidates and launch a clean 26.3 client.
- [ ] Run 26.3 real-client model/quad and GLB fidelity spike.
- [ ] Benchmark tick impact, memory and cancellation behavior.
- [ ] Obtain owner approval for Scene, platform and licensing decisions.

See [Research Notes](RESEARCH.md) and the five reports in research/.

## Phase 2 — P0 design review and authorization gate

- [x] Consolidate Issues #1–#5 findings into the P0 proposal.
- [x] Create six proposed ADRs covering platform, Scene, capture, threading, GLB and asset policy.
- [x] Define P0 acceptance matrix, risks, dependency candidates and implementation sequence.
- [ ] Owner reviews and accepts/revises the ADRs and P0 proposal.


Implementation may begin only after the owner explicitly approves:
- frozen P0 scope
- accepted TDD and ADRs
- exact dependency versions
- capture API and Scene schema
- memory and threading strategy
- test matrix and acceptance evidence
- license and asset policy

P0 target: a selected 26.3 vanilla build becomes a textured GLB with diagnostics and independent-viewer validation.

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
- [ ] Add initializer, provenance, ownership manifest and safe upgrade design.

## Explicit non-goals until separately approved
- Paper plugin adapter
- NeoForge or multi-loader support
- automatic cloud publishing
- public model marketplace
- automatic mesh repair
- automatic template upgrades


Owner review package: [P0 Implementation Proposal](P0_IMPLEMENTATION_PROPOSAL.md) · [P0 Design Specification](P0_DESIGN_SPEC.md) · [P0 Design Audit](P0_DESIGN_AUDIT.md) · [ADR directory](adr/).
