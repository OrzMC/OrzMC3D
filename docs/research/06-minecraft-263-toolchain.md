# Research 06 — Minecraft 26.3 toolchain reassessment

- Status: Gate 1 toolchain/build/client-entrypoint validation passed on 2026-12-15; model/quad/texture runtime probe is now running in the disposable spike.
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

## Candidate matrix for the disposable spike

| Component | Conservative starting point | Status |
|---|---|---|
| Minecraft | 26.3 | Owner-selected target |
| Java / Gradle JVM | 25 | Candidate; confirm exact launcher/runtime |
| Fabric Loader | 0.19.5 | Official 26.3 release-time recommendation; compare with current 0.20.1 |
| Fabric API | 0.166.0+26.3 | Current Fabric Develop page candidate; verify artifact and Loader compatibility |
| Fabric Loom | 1.17 | Official 26.3 release-time recommendation; verify stable artifact |
| Gradle | 9.6.0 | Official 26.3 release-time recommendation; verify selected Loom compatibility |
| Loom plugin ID | net.fabricmc.fabric-loom | Non-obfuscated Minecraft 26.1+ |
| Mappings | Mojang unobfuscated names | Confirm exact resolved artifacts |

Do not treat this as a frozen dependency lock. Gate 1 must resolve the exact artifacts, run a clean build, launch a clean 26.3 client, and record sanitized logs.

## 26.3 migration and capture implications

- Fabric's 26.3 porting guide explicitly covers migration from 26.2 to 26.3 and instructs developers to update Minecraft, Loader, Loom and Fabric API versions and then review source compatibility.
- Fabric's 26.3 release notes identify rendering as a major area of technical change. Therefore, 26.2 assumptions about model lookup, quad extraction, render-state ownership and thread safety must be rechecked against 26.3 sources and runtime.
- Keep the product strategy unchanged: client-only capture, ordinary baked models first, immutable Minecraft-independent Scene, worker-only processing and local GLB output.
- Do not assume 26.3 automatically makes fluids, block entities, animated content or custom renderers part of P0.
- Meshify's previously reviewed README declared 26.2 support. That is not evidence of 26.3 support and does not authorize code reuse.

## Required Gate 1 work

1. Resolve a stable, mutually compatible 26.3 / Java 25 / Loader / API / Loom / Gradle combination.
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
- No production code, build files, runtime dependencies, CI workflows or changes to other OrzMC repositories are authorized by this target decision alone.

## Sources

- Fabric for Minecraft 26.3 (release guidance): https://fabricmc.net/2026/09/15/263.html
- Fabric Develop (current component recommendations): https://fabricmc.net/develop/
- Fabric documentation — Porting to 26.3: https://docs.fabricmc.net/develop/porting/index
- Fabric Loom plugin IDs: https://docs.fabricmc.net/develop/loom/
- Fabric API 26.3 releases: https://modrinth.com/mod/fabric-api/versions?c=release&g=26.3


## Gate 1 preparation update — 2026-12-15

The official [FabricMC/fabric-example-mod 26.3 branch](https://github.com/FabricMC/fabric-example-mod/tree/26.3) was inspected directly. Its current checked-in configuration uses:
- Minecraft 26.3
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.0+26.3
- Fabric Loom 1.19-SNAPSHOT
- Gradle wrapper 9.8.2

This is the strongest current starting point because the versions are used together by the official 26.3 example project. It replaces the earlier release-time candidate list as the prepared spike baseline, but still does not constitute independent validation for OrzMC3D. Loom is a snapshot and should remain explicitly identified as such.

An isolated project has been prepared on [`spike/mc-26.3-gate1`](https://github.com/OrzMC/OrzMC3D/tree/spike/mc-26.3-gate1). It contains only a client entrypoint and build metadata under `spikes/mc-26.3-gate1/`; no capture logic, production files, or CI workflows were added.

The available execution environment was checked on 2026-12-15:
- OpenJDK 21.0.12 is installed; Java 25 is required.
- Gradle is not installed (the spike includes its Gradle 9.8.2 wrapper).
- Outbound DNS/network is unavailable, so the wrapper cannot download Gradle or resolve Fabric/Minecraft artifacts.

Consequently, clean build and client launch remain **not run / blocked by execution environment**. This is not a compatibility failure and must not be reported as a pass. The next Gate 1 action is to run the wrapper from a network-enabled JDK 25 environment and attach sanitized logs. Issues #1 and #2 remain open.


## Gate 1 runtime evidence (2026-12-15)

Disposable spike branch: https://github.com/OrzMC/OrzMC3D/tree/spike/mc-26.3-gate1

Successful GitHub Actions run:
- Run: https://github.com/OrzMC/OrzMC3D/actions/runs/49576169763
- Commit: `8a39305693dedb2d1ac3155fef337b9694cf3727`
- JDK: Eclipse Temurin 25.0.5
- Gradle Wrapper: 9.8.2
- Fabric Loom resolved: 1.19.7
- Minecraft: 26.3
- Fabric Loader: 0.20.1
- Fabric API: 0.169.0+26.3
- `clean build`: `BUILD SUCCESSFUL`
- Client launch: Fabric Loader reported Minecraft 26.3; the Fabric API loaded; the test mod's client entrypoint marker was emitted on the Render thread.
- The client was stopped by the workflow's 180-second timeout after the marker was observed; this is expected for the headless smoke test, not a clean game shutdown.
- Sanitized build/client logs: https://github.com/OrzMC/OrzMC3D/actions/runs/49576169763/artifacts/16898027109 (retention expires 2026-12-29).

Conclusion: the selected dependency/toolchain combination is verified as a combined build-and-client-entrypoint matrix in GitHub Actions. This does not validate baked-model capture, texture extraction, tint, reload behavior, or thread safety.

The first attempt failed only because the spike enabled Gradle configuration cache while its Groovy `processResources` closure referenced `project` at task execution time. Configuration cache was disabled in the spike only; the follow-up run passed.
