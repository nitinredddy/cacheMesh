# CacheMesh Engineering Decisions

This document records architectural decisions that should remain visible during future reviews.

## ADR-0001 - Use Gradle for the Java build

## Status

Accepted

## Context

CacheMesh needs dependency management, test execution, future benchmark integration, and support for modern Java toolchains.

## Decision

Use Gradle with Kotlin DSL.

## Why this

Gradle is flexible for future source sets such as integration tests and benchmarks. Kotlin DSL gives typed build configuration and readable refactoring support.

## Why not alternatives

Maven is stable and widely understood, but it is more rigid for custom benchmark and integration-test workflows. A raw `javac` project would avoid build-tool setup but would not scale to JUnit, benchmarks, packaging, and CI.

## Complexity

Low for a single-module project. Revisit if the build file becomes a dumping ground.

## Performance

Gradle adds startup overhead but supports incremental builds and build caching.

## Scalability

A single Gradle module is sufficient now. Multi-module Gradle can be introduced when module boundaries become deployment or dependency boundaries.

## Concurrency

No runtime concurrency impact.

## Failure behavior

Builds can fail if Gradle or the Java toolchain is unavailable. The repository includes a temporary local verification script until the wrapper is generated.

## Production examples

Many Java backend teams use Gradle for service builds, dependency management, and CI integration.

## Tradeoffs

Gradle is powerful, but that power can lead to complicated build logic. The build should remain boring unless a real need appears.

## ADR-0002 - Target Java 25 LTS

## Status

Accepted

## Context

The project asks for the latest LTS Java. As of July 9, 2026, Java 25 is the latest LTS release, while Java 26 is a current non-LTS release.

## Decision

Configure Gradle to use Java 25.

## Why this

LTS releases fit production systems because they have a longer support horizon and are common in enterprise environments.

## Why not alternatives

Java 21 is still a strong LTS choice, but it is not the latest LTS. Java 26 is newer, but it is not an LTS release.

## Complexity

Low. The main cost is requiring developers to install a Java 25 toolchain.

## Performance

Modern JDKs bring JVM improvements over older releases. Specific performance claims should be benchmarked in this codebase rather than assumed.

## Scalability

Java 25 keeps the project aligned with modern JVM support while avoiding short-lived non-LTS releases.

## Concurrency

Future concurrency decisions should use stable JDK APIs first. Preview features are avoided unless explicitly justified.

## Failure behavior

Developers with older JDKs cannot run the full Gradle build until Java 25 is installed or Gradle toolchain provisioning is configured.

## Production examples

Backend services commonly standardize on LTS JDKs for operational support and predictable upgrade windows.

## Tradeoffs

Using the newest LTS is forward-looking, but local environments may lag behind. This repo documents that gap instead of silently lowering the target.

## ADR-0003 - Start with one Gradle module and package-level boundaries

## Status

Accepted

## Context

The final system spans storage, TTL, eviction, networking, hashing, replication, membership, and metrics.

## Decision

Use one Gradle module with clear Java packages.

## Why this

Package boundaries give structure without adding build complexity before there is enough code to justify it.

## Why not alternatives

A multi-module build can enforce dependencies more strongly, but it would be premature in Phase 1. A single package would be easy at first but would hide responsibility boundaries.

## Complexity

Low.

## Performance

No runtime performance impact.

## Scalability

The layout can grow through packages first and modules later if needed.

## Concurrency

No direct concurrency impact. Future concurrency-sensitive code has dedicated package homes.

## Failure behavior

The main failure mode is package sprawl. Future reviews should move classes when responsibilities become unclear.

## Production examples

Many services start as a single deployable module with internal package boundaries before splitting into modules or services.

## Tradeoffs

This favors simplicity today over strict compile-time module isolation.

## ADR-0004 - Defer frameworks

## Status

Accepted

## Context

CacheMesh is meant to expose distributed systems mechanics directly.

## Decision

Do not introduce Spring Boot, Netty, gRPC, Micrometer, or other large frameworks in Phase 1.

## Why this

Early phases should teach data structures, concurrency, protocol design, and networking without hiding core behavior behind framework abstractions.

## Why not alternatives

Spring Boot would accelerate service setup, Netty would provide a production-grade networking model, and Micrometer would standardize metrics. Those may become useful later, but introducing them before the underlying requirements are concrete would reduce learning value.

## Complexity

Low now. Complexity may increase later when manual networking and metrics need production hardening.

## Performance

Framework-free code can be lean, but production-grade libraries are often more optimized than custom code. Future benchmarks should decide where custom code remains justified.

## Scalability

Avoiding frameworks keeps the first architecture portable. Later phases can adopt libraries where they solve a real scaling or operational problem.

## Concurrency

Manual concurrency code must be reviewed carefully. Frameworks do not remove concurrency risk, but they can encapsulate some of it.

## Failure behavior

The failure risk is building weak custom infrastructure. Each manually built subsystem must have tests and design review.

## Production examples

Redis and Memcached are framework-light systems where core mechanics are explicit and performance-sensitive.

## Tradeoffs

Educational clarity is prioritized now. Production leverage from mature libraries remains an option later.
