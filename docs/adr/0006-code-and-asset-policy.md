# ADR-0006 — Code and captured-asset provenance

- Status: **Proposed — owner approval required**
- Date: 2026-12-13
- Related: Issue #5; TDD §7

## Context
The repository source license, dependency licenses, Minecraft content and third-party resource-pack/mod assets are distinct rights domains.

## Decision proposal
- Do not select or add an OrzMC3D LICENSE file without owner decision.
- Maintain third-party dependency notices and audit transitive licenses before release.
- Treat Meshify as technical reference only; no source copying without file-level history/provenance review and required notices.
- Keep original mod source separate from captured textures/models.
- Record each texture's origin, source identifier, pack/mod ID and version, author/license URL when available, content hash and redistribution status.
- P0 performs explicit local export only; no automatic upload, telemetry or transmission of captured content.
- Unknown/prohibited assets are ineligible for future public upload by default.
- Private upload and public hosting require separate product, security and legal review.

## Alternatives
Assuming captured assets follow the mod source license or treating private upload as rights clearance are rejected.

## Consequences
Local GLB may contain assets whose public redistribution is not authorized; provenance and user-facing warning are required. P0 excludes cloud publishing.

## Validation required
Review Minecraft EULA and Usage Guidelines before hosted distribution; audit dependencies and release artifacts; ensure future public-upload eligibility fails closed for unknown provenance. Owner selects product and future template licenses separately.

## References
- https://www.minecraft.net/en-us/eula
- https://www.minecraft.net/en-us/usage-guidelines
- https://github.com/BakerIsCoding/Meshify
- ../research/05-licensing-provenance-policy.md
