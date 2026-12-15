# OrzMC3D P0 Implementation Proposal

- Status: **Ready for owner review; not authorized for implementation**
- Prepared: 2026-12-13
- Scope: local Fabric client capture → immutable Scene → textured GLB
- Target: Minecraft Java Edition 26.3

## 1. Executive decision

Proceed with a narrowly scoped, client-only Fabric vertical slice after owner acceptance of the proposed ADRs and resolution of §10. The project is technically plausible, but two runtime-critical facts remain unproven: clean 26.3 toolchain/client launch and faithful, correctly threaded extraction of ordinary baked-model quads and texture data.

No implementation is authorized by this proposal.

## 2. P0 user outcome

A player selects a bounded region in a local Minecraft 26.3 client, starts capture, sees progress and diagnostics, and explicitly exports a textured GLB to a local path. The GLB opens in an independent viewer and its geometry/texture fidelity is checked against known in-game fixtures.

## 3. P0 scope

### Included
- Fabric client mod for Minecraft 26.3 only.
- Region selection and bounds/volume validation.
- Loaded-chunk validation; no implicit unloaded-as-air behavior.
- Incremental capture of ordinary baked block models.
- Tested full cubes and representative multipart/stateful models: stairs, slabs, fences, doors, rails, plants and torches.
- Tested UV/sprite extraction, directional/unculled quads, model transforms and tint for designated fixtures.
- Resource-pack support limited to tested static sprite/texture data.
- Immutable Minecraft-independent Scene snapshot.
- Bounded/cancellable capture and export with progress, diagnostics and memory limits.
- GLB 2.0 local export and independent validation.

### Explicitly excluded
- Paper, Folia, NeoForge, multi-loader and server-side capture.
- Fluids and block entities (chests, signs, banners, skulls, etc.).
- Entities, particles, animated textures and animated models.
- Custom renderers and arbitrary mod-specific rendering paths.
- Pixel-perfect lighting, shader, post-processing or framebuffer capture.
- Cloud upload, accounts, sharing, marketplace or telemetry.
- OBJ/MTL, STL, 3MF, automatic mesh repair and 3D printing.
- Automatic template extraction or PluginTemplate integration.

A standard baked-model modded block may work best-effort; this does not imply custom-renderer support.

## 4. Proposed dependency and version pins

| Component | Proposed version | Status |
|---|---|---|
| Minecraft | 26.3 | Owner-selected target |
| Java / Gradle JVM | 25 | Candidate; clean launch required |
| Fabric Loader | 0.19.5 (conservative) / 0.20.1 (current page) | Candidate; resolve during spike |
| Fabric API | 0.166.0+26.3 | Candidate; verify against selected Loader/Loom |
| Fabric Loom | 1.17 (official 26.3 release guidance); 1.19-SNAPSHOT (current develop page) | Prefer stable candidate; compatibility spike required |
| Gradle Wrapper | 9.6.0 (official 26.3 release guidance) | Candidate; confirm Loom compatibility |
| Loom plugin | net.fabricmc.fabric-loom | Candidate |
| Mappings | Mojang unobfuscated names | Verify resolved 26.3 artifacts |

Do not create build files or lockfiles until the owner approves this matrix and the disposable toolchain spike passes. Avoid unnecessary runtime dependencies. Select any GLB library only after license, maintenance, API and memory review.

## 5. Architecture and dependency direction

Logical components, not necessarily separate Gradle projects:
1. scene-model: schema, immutable document, metadata, diagnostics; Java-only.
2. geometry: coordinate conversion, triangulation, bounds and validation; Java-only.
3. capture-api: request/session/capability contracts; Java-only.
4. capture-fabric: world/model/resource access and client UI; only Minecraft/Fabric-dependent area.
5. processing: deduplication and pure mesh processing; Java-only.
6. exporter-gltf: GLB serialization and validation; Java-only.
7. client-ui: selection, progress, cancellation and export controls.

Dependency direction:
- client-ui → capture-fabric → capture-api → scene-model
- processing → scene-model
- exporter-gltf → scene-model and pure geometry utilities

No Minecraft/Fabric types may leak into Scene, processing or exporter packages. No worker may access live world/model/renderer/GPU objects. P0 has no network/publishing component.

## 6. Capture-to-export lifecycle

IDLE → VALIDATING → CAPTURING → SNAPSHOTTED → PROCESSING → EXPORTING → OUTPUT_VALIDATION → COMPLETED.

FAILED and CANCELLED are terminal states.
- Validate bounds, dimension, loaded chunks and budgets before capture.
- Capture deterministic batches in the game-owned context required by actual 26.3 APIs.
- Cancel on world/dimension change or resource reload epoch change.
- Transfer copied primitive buffers and texture bytes exactly once.
- Process and serialize on workers.
- Write to a temporary output, validate, then atomically move to final path where supported.
- On failure/cancel, release buffers and remove incomplete output.

## 7. Initial safety budgets (to be measured)

| Guardrail | Initial proposal |
|---|---:|
| Maximum selected volume | 64³ = 262,144 blocks |
| Capture work per tick | 1–2 ms target; 3 ms ceiling |
| Batch size | 256–1,024 positions, time-adaptive |
| Raw Scene buffers | 256 MiB |
| Total working set | 512 MiB |
| Decoded texture budget | 128 MiB |

These are starting hypotheses. Benchmarks may revise them with evidence. Enforce memory budgets before allocation growth becomes unsafe.

## 8. Acceptance matrix

| ID | Area | Required evidence | Pass condition |
|---|---|---|---|
| A01 | Build | Clean build log | Candidate toolchain resolves and compiles |
| A02 | Runtime | Clean local 26.3 client launch | Mod loads without crash or critical warnings |
| A03 | Selection | Manual fixture and bounds report | Correct integer bounds, volume and origin |
| A04 | Chunk safety | Fixture crossing unloaded chunk | Explicit failure/gap; never silently air |
| A05 | Geometry | Stone, slab, stairs, fence, door, rail, plant, torch | Correct visible geometry and transforms |
| A06 | UV/material | Textured fixtures in independent GLB viewer | Correct sprite crop, UV orientation and alpha class |
| A07 | Tint | Grass/foliage fixtures | Correct tested tint; limitations documented |
| A08 | Determinism | Repeat identical capture | Canonical geometry/material data stable |
| A09 | Thread isolation | Dependency checks and runtime assertions | Worker has no live Minecraft object access |
| A10 | Responsiveness | Tick-time and allocation benchmark | Within approved budget on agreed hardware |
| A11 | Memory | 16³/32³/48³/64³ stress fixtures | Limits enforced; no OOM; clear diagnostics |
| A12 | Cancellation | Cancel during capture and export | Bounded latency; buffers/temp files released |
| A13 | Resource reload | Reload during capture | Safe cancellation/restart; no mixed-epoch output |
| A14 | GLB validity | Independent validator + second viewer | Valid artifact and complete referenced assets |
| A15 | Unsupported content | Fluid, chest/sign, custom renderer fixtures | Clear diagnostics; no silent false completeness |
| A16 | Privacy/provenance | Inspect output and runtime behavior | No auto-upload/telemetry; provenance recorded; no sensitive IDs by default |

Compile success alone does not pass runtime, fidelity, performance or export acceptance.

## 9. Recommended implementation sequence (only after approval)

### Gate 0 — Owner decision
Accept/revise ADRs and resolve §10. Do not start before this gate.

### Gate 1 — Disposable compatibility and capture spike
- Build/launch clean 26.3 Fabric client using the selected candidate versions.
- Prove actual model lookup, quad, UV, tint and sprite APIs.
- Prove execution context and safe copied-data handoff.
- Capture a tiny fixture and inspect generated GLB.
- Retain evidence in docs; do not expand the spike into product architecture.

### Gate 2 — Pure Scene and geometry foundation
- Implement schema/validation and coordinate golden tests.
- Implement deterministic quad-to-triangle conversion and geometry fixtures.
- Prove GLB writer independently with synthetic Scene fixtures.

### Gate 3 — Client selection and bounded capture
- Selection UX and loaded-chunk validation.
- Batch scheduler, cancellation, resource epoch handling and memory accounting.
- Ordinary baked-model capture for fixture set.

### Gate 4 — GLB end-to-end vertical slice
- Immutable snapshot handoff.
- Material/texture export, diagnostics and temporary-file lifecycle.
- Independent validator/viewer checks.

### Gate 5 — Performance and acceptance hardening
- Tick/heap/allocation benchmarks.
- Low-memory/integrated-GPU test.
- Determinism, cancellation, reload and unsupported-content tests.
- Owner review of evidence before P0 is called complete.

Do not parallelize agents on Scene schema or capture API. One integration owner controls shared contracts; pure geometry/export may parallelize only after contracts are accepted.

## 10. Owner decisions required

1. Platform: approve Minecraft 26.3 + Fabric client-only P0.
2. Scene coordinates: approve right-handed +X east, +Y up, +Z south; one block = one meter; origin = selection minimum corner.
3. Scene identity: approve document-scoped IDs with optional canonical content hashes (recommended).
4. Capture fidelity: accept ordinary baked models, not pixel-perfect rendering; fluids/block entities/custom renderers deferred.
5. Budgets: approve as initial spike guardrails, subject to benchmark revision.
6. Texture export: approve explicit local GLB export with provenance and rights warning; no upload.
7. Repository license: select separately; no LICENSE file is added by this proposal.
8. Template strategy: keep extraction out of P0; validate only after a second project needs the same baseline.

## 11. Risks and unresolved items

| Risk / unknown | Impact | Required resolution |
|---|---|---|
| Exact 26.3 API/runtime compatibility | Blocks implementation | Clean toolchain/client spike |
| Model lookup and quad thread ownership | Crash or invalid geometry | Source/artifact inspection plus runtime assertions |
| UV/sprite atlas extraction | Incorrect textures | Golden fixtures and independent viewer |
| Tint/context semantics | Wrong foliage colors | Fixture tests; document unsupported context |
| Transparent materials | Visual mismatch | Alpha mapping and viewer tests |
| Resource reload during capture | Mixed/stale assets | Epoch detection and cancellation |
| Large/multipart selections | Tick stalls/OOM | Measured budgets and hard limits |
| Minecraft/resource-pack/mod asset rights | Redistribution exposure | Local-only P0, provenance, legal review before hosting |
| Scene schema decisions | Cross-module rework | Owner approval before code |
| GLB dependency choice | License/maintenance/memory risk | Audit before adding runtime dependency |

## 12. Documents and ADRs
- [Technical Design](TECHNICAL_DESIGN.md)
- [Research summary](RESEARCH.md)
- [ADR-0001 Platform](adr/0001-platform-and-toolchain.md)
- [ADR-0002 Scene protocol](adr/0002-scene-protocol.md)
- [ADR-0003 Capture path](adr/0003-capture-path.md)
- [ADR-0004 Threading and memory](adr/0004-threading-and-memory.md)
- [ADR-0005 GLB export](adr/0005-glb-export.md)
- [ADR-0006 Code and asset policy](adr/0006-code-and-asset-policy.md)
- [Research reports 01–05](research/)

## 13. Explicit implementation boundary
This is a review proposal only. It does not authorize production source code, Gradle/build files, runtime dependencies, executable workflows, releases, uploads, cloud services or changes to other OrzMC repositories. Implementation begins only after explicit owner approval.

## 14. Normative P0 design specification

The detailed, testable behavior for selection, capture semantics, texture/material fidelity, Scene v1, GLB structure, diagnostics, performance measurement and fixture coverage is specified in [P0 Design Specification](P0_DESIGN_SPEC.md). This specification supplements §§2–11 and is the implementation-facing source for acceptance details after owner approval. Where it conflicts with an older summary in this proposal, the more explicit P0 Design Specification takes precedence, subject to owner approval.

The proposal remains unapproved and does not authorize production implementation.
