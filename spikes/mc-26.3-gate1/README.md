# Minecraft 26.3 Gate 1 disposable spike

This directory is an isolated, throwaway Fabric client project. It is not the OrzMC3D production mod and must not be moved into production as-is.

## Purpose

Prove the combined 26.3 toolchain with the smallest possible client-only mod:
- Gradle resolves the declared plugin and game artifacts.
- A clean build completes.
- A clean Minecraft 26.3 client launches with the spike mod loaded.
- The client entrypoint emits a recognizable startup marker.

No capture code, production architecture, publishing, or third-party runtime dependency is included in this first checkpoint. A narrowly scoped GitHub Actions workflow builds and launches this disposable spike only.

## Candidate versions

Copied from the official FabricMC/fabric-example-mod `26.3` branch as checked on 2026-12-15:
- Minecraft 26.3
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.0+26.3
- Fabric Loom 1.19-SNAPSHOT
- Gradle wrapper distribution 9.8.2

This is a current official example configuration, not yet a locally verified compatibility result. Loom is a snapshot and must be recorded as such.

## Run

Requires JDK 25 and network access to the official Maven/Gradle artifact repositories.

The Gradle wrapper scripts, JAR, and properties are included in this spike:
```sh
./gradlew --version
./gradlew clean build
./gradlew runClient
```

Expected runtime marker:
```
[OrzMC3D-Gate1] Fabric 26.3 client entrypoint loaded
```

## Current execution status

Local execution in the ChatGPT execution container is unsuitable for running this spike:
- Installed JVM: OpenJDK 21.0.12; required target: Java 25.
- Gradle executable: not installed.
- Outbound DNS/network: unavailable (Fabric Maven/Gradle distribution hosts cannot be resolved).

Therefore no local build or client launch is claimed. The isolated GitHub Actions workflow is the intended JDK 25 + network-enabled execution environment. This local environment limitation is not evidence of a Fabric incompatibility.

## Gate 1 exit criteria

- [ ] JDK 25 confirmed.
- [ ] Gradle wrapper resolves and reports exact version.
- [ ] `clean build` succeeds from an empty Gradle cache.
- [ ] `runClient` launches a clean 26.3 client.
- [ ] Mod metadata and client entrypoint load without errors.
- [ ] Sanitized build and launch logs are attached to Issue #1.

Workflow: [Minecraft 26.3 Gate 1](../../.github/workflows/mc-26.3-gate1.yml). It is registered on the default branch but only runs for changes to this spike branch/path (or manual dispatch).

## Boundary

Do not add model capture, mixins, production modules, or change any files outside this directory as part of this checkpoint. Continue with capture-specific experiments only after the clean compatibility checkpoint succeeds.
