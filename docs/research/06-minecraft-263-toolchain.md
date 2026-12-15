# Research 06 — Minecraft 26.3 toolchain reassessment

- Status: Gate 1 disposable compatibility spike running; first build attempt exposed a spike Gradle configuration issue, now corrected; client startup not yet verified.
- Checked: 2026-12-15
- Owner decision: use Minecraft Java Edition 26.3 as the OrzMC3D product target, superseding the original 26.2 proposal.
- Related: Issues #1, #2 and #6; ADR-0001; P0 Implementation Proposal.

## Executive conclusion

Minecraft 26.3 is the selected product target. The 26.2 toolchain report remains useful as historical context but must not be used as the active dependency matrix.

A 26.3 Fabric client is a reasonable target, but the exact build matrix and model-capture path remain unverified. Do not create production build files or begin implementation solely from this report.

## Official Fabric guidance

The Fabric 26.3 release article (2026-09-15) recommended at release time:
- Fabric Loom 1.17
- Gradle 9.6.0
- latest stable Fabric Loader 0.19.5

The current Fabric Develop page, checked 2026-12-15, displays a newer 26.3 candidate set:
- Minecraft 26.3
- Fabric Loader 0.20.1
- Fabric Loom 1.19-SNAPSHOT
- Fabric API 0.166.0+26.3

These are not one automatically proven compatible matrix. In particular, Loom 1.19-SNAPSHOT is a snapshot build, not a stable release. Prefer a reproducible stable combination for the first spike; evaluate newer components only when there is a concrete compatibility or bug-fix reason.

## Selected matrix for the disposable spike

| Component | Conservative starting point | Status |
|---|---|---|
| Minecraft | 26.3 | Owner-selected target |
| Java / Gradle JVM | 25 | Candidate; confirm exact launcher/runtime |
| Fabric Loader | 0.20.1 | Matches the official Fabric example-mod 26.3 branch; runtime load still pending |
| Fabric API | 0.169.0+26.3 | Matches the official Fabric example-mod 26.3 branch; runtime load still pending |
| Fabric Loom | 1.19-SNAPSHOT | Matches the official Fabric example-mod 26.3 branch; snapshot, runtime/build validation pending |
| Gradle | 9.8.2 | Matches the official Fabric example-mod 26.3 branch; wrapper startup verified in Actions |
| Loom plugin ID | net.fabricmc.fabric-loom | Non-obfuscated Minecraft 26.1+ |
| Mappings | Mojang unobfuscated names | Confirm exact resolved artifacts |

This is the exact matrix currently exercised by the disposable spike, based on the official FabricMC/fabric-example-mod `26.3` branch. It is not yet a proven compatible matrix: Actions run #2 reached `:processResources` but failed because the spike enabled Gradle configuration cache while its Groovy resource-processing closure referenced `project` at execution time. Configuration cache has been disabled in the spike only. Run #3 is now executing the clean build; client launch remains pending.

## 26.3 migration and capture implications

- Fabric's 26.3 porting guide explicitly covers migration from 26.2 to 26.3 and instructs developers to update Minecraft, Loader, Loom and Fabric API versions and then review source compatibility.
- Fabric's 26.3 release notes identify rendering as a major area of technical change. Therefore, 26.2 assumptions about model lookup, quad extraction, render-state ownership and thread safety must be rechecked against 26.3 sources and runtime.
- Keep the product strategy unchanged: client-only capture, ordinary baked models first, immutable Minecraft-independent Scene, worker-only processing and local GLB output.
- Do not assume 26.3 automatically makes fluids, block entities, animated content or custom renderers part of P0.
- Meshify's previously reviewed README declared 26.2 support. That is not evidence of 26.3 support and does not authorize code reuse.

## Required Gate 1 work

1. Validate the exact official-example 26.3 / Java 25 / Loader / API / Loom / Gradle combination in the disposable spike; if it fails for dependency compatibility, compare against the stable release-time matrix.
2. Create only a disposable compatibility spike after owner authorization; do not mix it into production architecture.
3. Build and launch a clean Minecraft 26.3 Fabric client.
4. Verify actual 26.3 model lookup and state/model-part selection.
5. Verify directional and unculled quads, vertex positions, UVs, sprite extraction, tint and render/material classification.
6. Establish which operations must run on the client/game or render-owned context; prove workers receive copied immutable data only.
7. Export a tiny fixture to GLB and validate it in an independent viewer.
8. Repeat tests with a resource pack and test resource reload during capture.
9. Record API changes, limitations, exact versions, logs and reproducible commands.

## Decision impact

- Product target changes from 26.2 to 26.3.
- Scene schema, coordinate convention, P0 scope and GLB-first strategy are not changed by this version decision.
- The capture API and exact version pins remain provisional until the 26.3 spike passes.
- Issues #1 and #2 remain open until their runtime evidence exists.
- Owner explicitly authorized a disposable Gate 1 spike and a narrowly scoped GitHub Actions workflow. No production implementation or changes to other OrzMC repositories are authorized.

## Sources

- Fabric for Minecraft 26.3 (release guidance): https://fabricmc.net/2026/09/15/263.html
- Fabric Develop (current component recommendations): https://fabricmc.net/develop/
- Fabric documentation — Porting to 26.3: https://docs.fabricmc.net/develop/porting/index
- Fabric Loom plugin IDs: https://docs.fabricmc.net/develop/loom/
- Fabric API 26.3 releases: https://modrinth.com/mod/fabric-api/versions?c=release&g=26.3
