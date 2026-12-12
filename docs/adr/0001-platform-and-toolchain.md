# ADR-0001 — Platform and toolchain

- Status: **Proposed — owner approval required**
- Date: 2026-12-13
- Related: Issue #1; TDD §1, §2

## Context
The first milestone must read the local client world and its active block-model/resource state. A server plugin does not provide the same client-side context. Keep the initial platform narrow.

## Decision proposal
- Target Minecraft Java Edition 26.2.
- First integration: Fabric client mod.
- Candidate baseline: Java 25, Fabric Loader 0.19.3, Fabric API 0.161.1+26.2, Fabric Loom 1.17 stable, Gradle 9.5.1.
- Use plugin ID net.fabricmc.fabric-loom and the 26.1+ unobfuscated game naming model.
- Keep the first artifact client-only.
- Avoid raw OpenGL and GPU readback; use supported game model/resource abstractions.

## Alternatives
- Paper-first: rejected for P0 because it lacks the required local client resource/model context.
- Multi-loader from day one: rejected because it multiplies compatibility work before capture is proven.
- Minecraft 26.3: not selected; no evidence justifies changing the 26.2 target.

## Consequences
P0 is tied to one game version and client platform. Version-sensitive APIs must remain isolated in capture-fabric. The candidate matrix is not a validated build until a clean client launch succeeds.

## Validation required
Resolve exact artifacts, build a disposable Fabric client, launch Minecraft 26.2, record versions and sanitized logs, and verify Loader/API/Loom compatibility.

## References
- https://fabricmc.net/2026/06/15/262.html
- https://fabricmc.net/2026/03/14/261.html
- https://docs.fabricmc.net/develop/loom/
- https://github.com/FabricMC/fabric-api/releases
