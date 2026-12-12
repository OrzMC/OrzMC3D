# OrzMC3D Agent Instructions

## Project status

This repository is in the **research and design phase**. The owner has explicitly requested that the solution be made technically sound before implementation begins.

Until a task explicitly authorizes implementation:
- Do not add production source code, build scripts, runtime dependencies, generated assets, or executable workflows.
- Documentation, research notes, architecture diagrams, ADRs, threat models, and issue/task decomposition are allowed.
- Do not create or modify other OrzMC repositories as a side effect.
- Do not change the target Minecraft version, Java baseline, license, or platform strategy without recording the rationale and asking for owner review.

## Working rules

1. Read this file and the relevant documents under `docs/` before starting.
2. Work only on the issue's stated scope. Do not expand into adjacent features.
3. Prefer small, reviewable documentation changes with explicit sources and decision status.
4. Separate verified facts, assumptions, proposals, and unresolved questions.
5. Cite official documentation and upstream repositories for version-sensitive claims.
6. Do not treat a design proposal as an approved decision unless marked **Accepted**.
7. Never copy Meshify code or assets. Treat it as a technical reference unless a file-level provenance and license review explicitly approves reuse.
8. Never assume Minecraft vanilla textures, resource-pack assets, mod assets, or user builds are redistributable.
9. Keep secrets, credentials, private server addresses, and user data out of commits, logs, screenshots, and test fixtures.
10. Do not claim runtime acceptance based on compilation, mocks, or source inspection alone.

## Architecture constraints

- Core Scene types must not import Minecraft, Fabric, rendering, or Paper classes.
- Live world access belongs to the client integration boundary.
- Worker threads must never access live Minecraft world objects, block entities, renderers, or GPU resources.
- Exporters consume immutable Scene snapshots only.
- Network/upload code must not access the live world.
- Any cross-thread data contract must be explicit, immutable, and testable.
- Template candidates must be separated from OrzMC3D product features.

## Agent handoff requirements

Every implementation task, when implementation is authorized, must state:
- Goal and non-goals
- Relevant design/ADR references
- Files or modules in scope
- Preconditions and assumptions
- Required tests and acceptance evidence
- Risks and rollback approach
- Exact commands run and their results

Agents must not mark work complete without evidence. If an external runtime test cannot be performed, report it as **not run**, not passed.
