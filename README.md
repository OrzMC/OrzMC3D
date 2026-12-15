# OrzMC3D

OrzMC3D is a Minecraft Java Edition project for capturing in-game builds as portable 3D scenes, previewing and exporting them, and eventually sharing or preparing them for 3D printing.

**Project phase: research and design.** No production implementation is authorized until the architecture, technical spikes, scope, and acceptance criteria have been reviewed.

## Product direction

1. Select a region in a Minecraft client.
2. Capture block models, block entities, textures, and relevant metadata.
3. Convert the result into a Minecraft-independent Scene document.
4. Preview and export the scene (GLB first; additional formats later).
5. Optionally publish and share scenes.
6. Validate and prepare printable geometry in a separate pipeline.

## Design principles

- Minecraft integration is an adapter; the Scene model is independent of Minecraft and Fabric.
- World access is isolated from background processing.
- Capture is incremental, cancellable, bounded by an explicit memory budget, and diagnosable.
- Exporters consume Scene data only; they never inspect a live world.
- Product features and reusable mod-project infrastructure have separate ownership boundaries.
- Template candidates must be proven reusable before extraction into a standalone template repository.
- Third-party code and Minecraft assets require separate provenance and license reviews.

## Documentation

- [Technical Design Document](docs/TECHNICAL_DESIGN.md)
- [Template Strategy](docs/TEMPLATE_STRATEGY.md)
- [Research Notes](docs/RESEARCH.md)
- [P0 Implementation Proposal](docs/P0_IMPLEMENTATION_PROPOSAL.md)
- [Architecture Decision Records](docs/adr/)
- [Roadmap and Decision Gates](docs/ROADMAP.md)
- [AI Agent Workflow](docs/AGENT_WORKFLOW.md)
- [Agent instructions](AGENTS.md)

## Current baseline

The product target is now Minecraft Java Edition 26.3 with a Fabric client mod. Java 25 remains the intended toolchain baseline. Exact Loader, Fabric API, Loom, mappings, and Gradle versions are candidate pins and must pass a clean 26.3 build/client-launch spike before implementation. See [26.3 toolchain reassessment](docs/research/06-minecraft-263-toolchain.md).

## Non-goals for the design phase

- No production source code or runtime dependencies.
- No direct fork or runtime dependency on Meshify.
- No cloud publishing backend before local capture and export are validated.
- No Paper plugin implementation before the Fabric client path proves the Scene protocol.
- No premature extraction of a generic mod template.

## P0 design review

- [P0 Design Specification](docs/P0_DESIGN_SPEC.md)
- [P0 Feasibility and Completeness Audit](docs/P0_DESIGN_AUDIT.md)
