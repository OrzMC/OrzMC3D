# Research 01 — Historical Minecraft 26.2 Fabric toolchain

- Status: Historical; superseded as the product target by the owner's 2026-12-15 decision to use Minecraft 26.3.
-  Research conclusion; owner approval required before pinning build files.
- Checked: 2026-12-13
- Related: https://github.com/OrzMC/OrzMC3D/issues/1
- Historical decision (superseded): retain Minecraft Java Edition 26.2. This report records the 26.2 candidate toolchain only; it is not the active product target.

## Compatibility matrix

| Component | Proposed baseline | Evidence |
|---|---|---|
| Minecraft | 26.2 | Confirmed target and dedicated Fabric porting note |
| Java / Gradle JVM | 25 | Strongly supported by Fabric's 26.1+ Java requirement; verify 26.2 launch |
| Fabric Loader | 0.19.3 | Officially recommended at 26.2 launch |
| Fabric API | 0.161.1+26.2 | Official Fabric API release exists |
| Fabric Loom | 1.17 line | Officially recommended for 26.2 |
| Gradle | 9.5.1 | Officially recommended for 26.2 |
| Mappings | Unobfuscated Mojang names | 26.1+ game versions are unobfuscated |
| Loom plugin ID | net.fabricmc.fabric-loom | Official ID for non-obfuscated 26.1+ versions |

## Candidate pin set for a disposable spike

- Minecraft 26.2
- Java toolchain and Gradle JVM 25
- Loader 0.19.3
- Fabric API 0.161.1+26.2
- Loom 1.17 (stable release tag)
- Gradle wrapper 9.5.1
- Plugin ID net.fabricmc.fabric-loom
- No legacy remapping plugin

This is a candidate matrix, not permission to add build files. The stable Loom 1.17 release tag is confirmed; clean-client launch remains a spike acceptance item.

## 26.2 implications

1. 26.2 introduces an optional experimental Vulkan backend alongside OpenGL. Raw OpenGL integrations are not a portable boundary; use supported Blaze3D abstractions.
2. Do not make capture depend on GPU readback. Prefer model/resource data extraction.
3. Avoid legacy intermediary/Yarn assumptions in the 26.2 unobfuscated toolchain.
4. Modern rendering separates extraction/preparation state from drawing. Do not inspect renderer-owned state from arbitrary workers.
5. Keep the first artifact client-only. A common source set is unnecessary until shared server/client code is justified.

## Official sources

- Fabric 26.2 porting note (2026-06-15): https://fabricmc.net/2026/06/15/262.html
- Fabric 26.1 Java 25 requirement: https://fabricmc.net/2026/03/14/261.html
- Loom documentation and plugin IDs: https://docs.fabricmc.net/develop/loom/
- Loader mapping guidance: https://docs.fabricmc.net/develop/loader/
- Fabric API releases, including 0.161.1+26.2: https://github.com/FabricMC/fabric-api/releases
- Current Fabric version selector: https://fabricmc.net/develop/

## Confidence and open items

- High: 26.2, Loader 0.19.3 at launch, Loom 1.17 line, Gradle 9.5.1, Fabric API 0.161.1+26.2, non-remapped Loom plugin ID.
- Medium-high: Java 25 for 26.2, inferred from the 26.1+ requirement and current 26.x practice; verify with the actual 26.2 wrapper and client launch.
- Open: clean 26.2 launch and exact minimum versions if newer compatible patches are selected.
- Superseded: owner selected Minecraft 26.3 on 2026-12-15. See [Research 06 — 26.3 toolchain reassessment](06-minecraft-263-toolchain.md).
