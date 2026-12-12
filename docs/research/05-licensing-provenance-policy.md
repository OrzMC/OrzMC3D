# Research 05 — Code, dependency and Minecraft asset licensing

- Status: Risk policy proposed; legal review required before public asset hosting.
- Checked: 2026-12-13
- Related: https://github.com/OrzMC/OrzMC3D/issues/5

## 1. Core distinction

Keep three rights questions separate:
1. OrzMC3D original source code and its owner-selected license.
2. Third-party code/build dependencies and their individual licenses/notices.
3. Captured game content: Minecraft textures/models, resource packs, mod assets and user-created arrangements.

An MIT or Apache-2.0 license on a tool/library does not grant rights to Minecraft or third-party assets.

This is a product-risk policy, not legal advice or a determination that a specific export is authorized.

## 2. Provenance matrix

| Source | Evidence | Treatment |
|---|---|---|
| OrzMC3D source | Repository license not selected/confirmed in this research | Do not add/change LICENSE without owner approval |
| Fabric API | Apache-2.0 in official repository | Retain license and required notices if redistributed; audit transitives |
| Fabric Loader | Apache-2.0 in official repository | Retain license/notices if redistributed |
| Fabric Loom | MIT in official repository | Build-time tool; retain notice if copying/distributing its code |
| Meshify | MIT LICENSE; README says based on pos2obj by usagi_san and links credits | Reference only; no code copy without file-level provenance review and notices |
| pos2obj | Upstream history identified by Meshify; exact chain not independently audited here | No code reuse based only on Meshify's current LICENSE |
| Minecraft vanilla assets | Mojang/Microsoft content under EULA and Usage Guidelines | Do not bundle in source/release or public hosted artifacts by default |
| Resource packs | Per-pack author/license terms | Track per-asset source/license; unknown means no public redistribution |
| Mod assets | Per-mod/per-asset terms; code license may not cover assets | Track mod ID, version, asset path, author and license |
| User builds | User may own original arrangement but it can incorporate game/mod assets | Preserve user attribution; do not claim user owns embedded textures |
| Generated mesh/atlas | Rights depend on source content included | Texture-bearing public sharing is rights-sensitive |

## 3. Minecraft policy implications

The official EULA says tools, plug-ins and services may be developed if they do not appear official/approved, and restricts distribution or commercial use of Mojang/Microsoft content without permission. Usage Guidelines distinguish mods from redistribution of game content and warn against implying official association.

Practical implications:
- Clearly label OrzMC3D as an independent, unofficial community tool.
- Do not use Minecraft logos or official-looking branding.
- Distribute only the original mod/tool, never a bundled Minecraft client/server or modified game distribution.
- Do not ship vanilla textures, models, sounds, fonts or other game assets in source or release artifacts.
- A local GLB containing extracted game textures is not automatically cleared for public redistribution.
- Treat user-created geometry and Mojang-owned texture content as separate provenance components.
- Commercial use and public hosting require additional review.

## 4. Workflow policy

### Local export (P0)
- Export only on explicit user action to a local path.
- Include provenance metadata in artifact or adjacent manifest.
- Distinguish vanilla, resource-pack, mod and user-provided assets.
- Do not upload or transmit captured content.
- Explain that local export does not grant redistribution rights.

### Private cloud upload (future P2)
- Private-by-default is a privacy control, not copyright permission.
- Require explicit upload action and a user rights attestation.
- Record provenance; provide deletion, reporting and takedown.
- Consider no-texture/user-supplied-texture mode where rights are absent.
- Do not promise private links make redistribution legally safe.

### Public sharing (future P2)
- Reject or strip assets with unknown/prohibited redistribution status by default.
- Require users to confirm rights to upload included assets.
- Provide report/takedown channel and documented response.
- Retain uploader, provenance, visibility and deletion records.
- Add file validation, rate limits and abuse controls.
- Obtain legal review before public hosting of texture-bearing exports.

### 3D printing (future P3)
Geometry-only output avoids distributing texture files but does not automatically settle rights in copied game designs or distinctive content. Commercial sale is a separate review gate.

## 5. Meshify clean-room policy

Meshify's repository MIT license names usagi_san as original author of the Pos2Obj Region Exporter mod. Its README says Meshify is based on pos2obj and links to credits.

Therefore:
- Do not copy Meshify code merely because its current repository says MIT.
- If reuse is proposed, inspect exact files, history, upstream source and notices; document chain and preserve required attribution.
- Prefer clean-room implementation from public documentation and observed behavior.
- Record source URLs and commit hashes for copied snippets, algorithms or assets.
- Automated dependency scanners do not replace asset provenance review.

## 6. Product and future template licenses

Keep decisions separate:
- OrzMC3D product source license: owner decision, not decided here.
- Future generic Fabric template license: separate owner decision.
- Third-party dependency notices: maintained independently.
- Minecraft-derived output assets: not covered by either repository source license.

Do not add/change any LICENSE file as part of this research.

## 7. Required texture metadata

Each captured texture should carry:
- origin category: vanilla / resource-pack / mod / user-provided / generated
- source identifier (namespace:path or equivalent)
- source pack/mod ID and version where available
- author and license URL where available
- redistribution status: permitted / prohibited / unknown / user-attested
- content hash

Unknown is not permitted. Public upload should fail closed for unknown assets unless the owner approves a different policy after legal review.

## 8. Owner decisions and legal review

Owner approval required for source license, texture-bearing local export defaults, user-facing rights attestation, cloud upload, public hosting/monetization, retention and takedown. Legal review is recommended before public hosting or monetization, especially for GLB files embedding game textures.

## Sources

- Minecraft EULA: https://www.minecraft.net/en-us/eula
- Minecraft Usage Guidelines: https://www.minecraft.net/en-us/usage-guidelines
- Fabric API LICENSE: https://github.com/FabricMC/fabric-api/blob/26.2/LICENSE
- Fabric Loader LICENSE: https://github.com/FabricMC/fabric-loader/blob/0.19.3/LICENSE
- Fabric Loom LICENSE: https://github.com/FabricMC/fabric-loom/blob/dev/LICENSE
- Meshify LICENSE: https://github.com/BakerIsCoding/Meshify/blob/main/LICENSE
- Meshify README and credits: https://github.com/BakerIsCoding/Meshify#credits
