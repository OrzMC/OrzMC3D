# AI Agent Workflow

## Purpose

Make OrzMC3D operable by independent AI coding agents without requiring the owner to repeatedly reconstruct architecture, decisions, or acceptance criteria.

## During research/design

Agents may:
- inspect official documentation and upstream repositories
- write research notes with source links and dates
- propose ADRs and alternatives
- define schemas, interfaces, test matrices and threat models
- decompose approved work into small GitHub issues

Agents must not:
- implement runtime code before an explicit implementation gate
- create broad speculative backlogs
- mark assumptions as facts
- use unverified API details as implementation instructions

## Issue format

Every task issue should contain:

### Goal
One measurable outcome.

### Context
Relevant TDD sections, ADRs, upstream references and prior decisions.

### Scope
Files/modules or research areas included.

### Out of scope
Adjacent work that must not be pulled in.

### Deliverables
Expected document, code, test, benchmark, or evidence artifacts.

### Acceptance criteria
Observable conditions, not subjective completion statements.

### Risks and open questions
Known uncertainties and what to do if evidence contradicts the design.

### Handoff
Commands run, test results, links to artifacts, unresolved items, and recommended next issue.

## Implementation task rules (once authorized)

- One issue should represent one bounded vertical slice.
- Avoid parallel tasks that edit the same files or define competing contracts.
- Contract/schema changes must be reviewed before dependent implementation.
- Require tests for failure, cancellation, memory limits and unsupported content.
- Separate compile, automated test, client launch, and real-game acceptance evidence.
- No production server testing; use disposable local environments.
- Never include secrets in issue comments or logs.

## Recommended agent roles

- Research agent: official docs, upstream behavior, version compatibility, license/provenance.
- Architecture agent: ADRs, Scene schema, module boundaries, thread contract.
- Capture agent: only after authorization; client world/model capture.
- Geometry/export agent: pure Scene processing and format correctness.
- QA agent: independent validation, runtime matrix, regression and performance evidence.
- Release/security agent: artifact provenance, dependency and publishing safety.

One agent should own integration and maintain the single source of truth. Agents should not independently redefine shared contracts.
