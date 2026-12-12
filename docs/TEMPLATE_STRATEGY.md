# Future Fabric Mod Template Strategy

- Status: **Proposed**
- Related project: [OrzMC/PluginTemplate](https://github.com/OrzMC/PluginTemplate)
- Principle: validate inside OrzMC3D first; extract only after a second project proves reuse.

## 1. Separate product from template

### OrzMC3D-owned product capabilities
- Minecraft region selection and capture
- Block/model/render adapters
- Scene schema and geometry pipeline
- GLB/OBJ/STL/3MF exporters
- Preview, publishing, and print workflows
- Product-specific UI, commands, configuration, and assets

### Candidate reusable mod infrastructure
- Gradle Wrapper and version catalog / centralized version properties
- Fabric Loom configuration and reproducible build conventions
- common/client source-set separation
- mod metadata placeholder transformation
- Java toolchain and compiler conventions
- unit-test and client-runtime test harnesses
- CI build, test, artifact inspection, dependency update and security workflows
- changelog, versioning, release automation and marketplace publishing
- repository hygiene: editor config, attributes, ignore rules, license headers
- AGENTS.md, issue templates, handoff and acceptance evidence conventions
- safe project initializer and template provenance
- ownership manifest and conservative upgrade planner

A candidate is not automatically reusable merely because it appears in the OrzMC3D repository. Record the rationale, dependencies, and evidence of reuse.

## 2. Learn from PluginTemplate without copying its platform model

PluginTemplate provides useful governance patterns:
- independent core/platform adapter boundaries
- explicit lifecycle and resource ownership
- dry-run-first initializer
- generated-project provenance
- managed/user/protected path ownership
- three-way merge and stop-on-conflict upgrade policy
- CI and isolated runtime acceptance
- detailed handoff evidence

Fabric equivalents must be designed around Fabric Loader, Loom, client/common source sets, client launch runs, Mixin, data generation and mod metadata. Do not port Bukkit/Paper/Folia abstractions into Fabric.

## 3. Recommended evolution stages

### Stage A — OrzMC3D baseline
Build no template tooling yet. Document and validate the Fabric build, test, CI and release practices required by this product.

### Stage B — Candidate tagging
Mark each infrastructure file or capability as:
- product-specific
- shared candidate
- generated project identity
- protected / secret-bearing
- third-party

Maintain a candidate inventory and record evidence from real use.

### Stage C — Second-project validation
Use the baseline in a second independent OrzMC mod project. Record what copied cleanly, what needed customization, and what caused coupling. This is the minimum evidence for extraction.

### Stage D — Extract a separate template repository
Create a standalone repository only after the second-project validation. The template should include:
- safe initializer with dry-run default
- stable template ID and semantic version
- source repository and exact source commit provenance
- explicit managed/user/protected paths
- isolated build and client smoke checks
- generated-project acceptance tests
- documentation and agent handoff contract

### Stage E — Controlled upgrades
Do not overwrite downstream projects. Require a three-way merge against the exact historical template baseline. Stop on conflicts. Initially provide read-only drift reports and manual PR-based upgrades; automate only after repeated successful real-project upgrades.

## 4. Repository topology decision

Do not create a template submodule or runtime dependency now.

When extraction is justified, choose between:
1. GitHub template repository + initializer (simplest distribution).
2. Template repository + generated-project provenance and read-only drift tooling.
3. Shared Gradle convention plugin/build logic (only if multiple projects demonstrably need versioned shared build logic).

Avoid a shared build plugin too early: it creates an external versioned dependency and can make new projects harder to bootstrap.

## 5. Template acceptance criteria

A future template release must be validated by generating a fresh project and proving:
- identity replacement is complete and does not rewrite arbitrary user text
- clean build and tests pass
- client run configuration launches
- produced JAR metadata and artifact identity are correct
- CI works in a newly generated repository
- secrets are absent and publishing fails closed when credentials are missing
- provenance records exact template version and source commit
- protected paths are never overwritten
- a simulated user modification survives template upgrade
- merge conflicts stop the upgrade without partial writes
- documentation is sufficient for an independent AI agent to build, test, and hand off the project

## 6. License and provenance

The future template's license must be selected independently from OrzMC3D's product license. Generated projects must receive an explicit license choice; do not silently impose a license on downstream product code.

Keep separate records for:
- original template code
- OrzMC3D product code
- third-party libraries and build plugins
- Minecraft/Fabric API dependencies
- Minecraft vanilla textures and resource-pack/mod assets

Template reuse does not grant redistribution rights to game assets or third-party content.
