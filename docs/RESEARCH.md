# Research Notes

- Status: initial research snapshot; revalidate before implementation.
- Last reviewed: 2026-12-13

## 1. Fabric official toolchain

Official sources:
- [Fabric Develop](https://fabricmc.net/develop/)
- [Fabric project creation](https://docs.fabricmc.net/develop/getting-started/creating-a-project)
- [Fabric Loom documentation](https://docs.fabricmc.net/develop/loom/)
- [Fabric example mod](https://github.com/FabricMC/fabric-example-mod)

Findings:
- Fabric provides a project generator and an official example repository. A new template must offer value beyond a minimal starter.
- Loom manages Minecraft development dependencies, mappings, development runs, remapping, and related build tasks.
- Current Fabric documentation describes separate client/common source sets to reduce accidental client-only references from server-loadable code.
- Current documentation uses Java 25 for modern Minecraft development.
- The Fabric Develop page currently advertises a newer game/toolchain line than the project's proposed 26.2 target. Do not silently change the product target; verify the exact 26.2-compatible Loader, API, Loom, mappings and Gradle versions before implementation.

## 2. PluginTemplate patterns worth adopting

Reviewed:
- `OrzMC/PluginTemplate/README.md`
- `docs/architecture.md`
- `template-manifest.json`
- `docs/initializer.md`
- `docs/template-upgrades.md`
- `docs/roadmap.md`

Reusable governance patterns:
- agent-friendly, evidence-based workflow
- independent core and platform adapter boundary
- lifecycle/resource ownership
- safe dry-run-first project initializer
- immutable generation provenance
- explicit managed/user/protected path ownership
- three-way merge and stop-on-conflict upgrade policy
- isolated runtime acceptance rather than relying only on compilation
- maintenance scope and explicit roadmap gates

Not directly reusable:
- Paper plugin lifecycle, Bukkit command model, plugin.yml, Folia scheduler adapters, MockBukkit tests, Hangar plugin configuration.
- Those are platform-specific and must not leak into a Fabric template.

## 3. Meshify technical reference

Reference repository: https://github.com/BakerIsCoding/Meshify

Previous source-level review indicates Meshify's project history references pos2obj and its repository uses an MIT license with attribution context that must be preserved if any code is reused. This is not a blanket permission to reuse all upstream or Minecraft-derived assets.

Potential ideas to independently validate:
- client-side region selection
- baked model / quad geometry extraction
- special block and entity adapters
- texture atlas handling
- OBJ/MTL and GLB output
- incremental task progress
- real client-side tests

Recommended treatment:
- use as a technical reference, not a runtime dependency or direct fork
- prefer clean-room implementation from documented behavior and public APIs
- if any code is considered for reuse, perform file-level provenance and license review, retain required notices, and document modifications
- separately audit Minecraft vanilla textures, resource packs, mod assets, and user-submitted content

## 4. Key risks and unknowns

| Risk | Why it matters | Required evidence |
|---|---|---|
| Rendering/model API changes | Capture may break between game releases | compile and runtime spike against exact target |
| Baked model fidelity | Tint, UV, transforms, culling and custom renderers can be lost | golden captures and independent GLB viewer |
| Modded blocks | Missing mod APIs/assets can make builds incomplete | explicit capability and fallback policy |
| Large selections | Geometry and texture buffers can exhaust heap | memory profiling and chunked snapshot spike |
| Thread misuse | World/render state is not safe on arbitrary workers | explicit thread assertions and tests |
| Asset redistribution | Game/resource-pack assets may be copyrighted | opt-in publishing and provenance/takedown policy |
| Template over-abstraction | Product-specific assumptions contaminate future projects | second-project validation before extraction |

## 5. Research exit criteria

The research phase is complete only when:
- exact target toolchain is pinned with official release evidence
- capture API feasibility is demonstrated in a disposable technical spike
- Scene coordinate/material/texture semantics are unambiguous
- thread ownership and memory strategy are backed by measurements
- license/provenance policy is approved
- P0 acceptance criteria and template extraction gates are agreed
