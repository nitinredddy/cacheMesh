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

## ADR-0005 - Use ConcurrentHashMap for Phase 2 storage

## Status

Accepted

## Context

The first storage engine needs safe concurrent access for `PUT`, `GET`, and `DELETE` without introducing eviction, TTL, or distributed coordination yet.

## Decision

Use `ConcurrentHashMap<String, CacheEntry>` as the backing data structure for `InMemoryCacheStore`.

## Why this

`ConcurrentHashMap` is part of the JDK, well understood, and optimized for concurrent access. It lets independent keys be accessed concurrently and gives us atomic per-key updates through APIs such as `compute`.

## Why not alternatives

A plain `HashMap` is unsafe under concurrent mutation. `HashMap` plus `synchronized` is simple but serializes all operations through one monitor. `HashMap` plus `ReadWriteLock` can work, but it adds manual lock management before we need it. Caffeine is excellent for production local caching, but it would hide the mechanics this project is meant to teach.

## Complexity

Low. The main discipline is remembering that `ConcurrentHashMap` solves map-level concurrency, not every higher-level race.

## Performance

Expected O(1) operations with strong concurrent throughput for independent keys. Actual throughput depends on key distribution, value size, allocation rate, and CPU.

## Scalability

Good vertical scalability inside one JVM. Horizontal scalability is not addressed by this decision.

## Concurrency

Map operations are thread-safe. `put` uses `compute` so replacing an entry is atomic for that key.

## Failure behavior

The map does not prevent unbounded memory growth. If writes exceed available heap and no eviction exists, the JVM can throw `OutOfMemoryError`.

## Production examples

JDK concurrent maps are commonly used for in-process registries, caches, indexes, and coordination maps when the data model is simple enough.

## Tradeoffs

This choice favors a reliable JDK primitive over a more feature-rich caching library. We gain educational clarity and lose built-in eviction, expiration, and advanced statistics.

## ADR-0006 - Store binary-safe byte array values

## Status

Accepted

## Context

Cache values may eventually come from a TCP protocol. They should not be limited to Java strings.

## Decision

Represent values as `byte[]` in the storage API.

## Why this

Byte arrays allow CacheMesh to store opaque binary payloads. This matches how real cache systems often behave: they do not need to understand the value format to store and return it.

## Why not alternatives

`String` values are easier to demo, but they force text encoding concerns into the storage layer. Generic Java objects would make serialization ambiguous and couple the cache to JVM-only callers. `ByteBuffer` can be useful but introduces position and mutability details that are easy to misuse.

## Complexity

Moderate. Arrays are mutable, so the cache must defensively copy values on write and read.

## Performance

Defensive copies cost O(value size) time and memory per operation. The tradeoff is correctness at the API boundary.

## Scalability

Binary-safe values keep the storage engine compatible with future protocols and non-Java clients. Memory pressure depends on value sizes and copy frequency.

## Concurrency

Defensive copies prevent callers from mutating stored state across threads after a `put` or `get`.

## Failure behavior

Large values can increase allocation pressure and heap usage. Future phases should add value size limits and memory accounting.

## Production examples

Redis strings and Memcached values are effectively binary-safe payloads from the storage layer's perspective.

## Tradeoffs

The storage contract becomes safer and more general, but benchmarks include copy overhead that a string-only demo might avoid.

## ADR-0007 - Use immutable CacheEntry snapshots

## Status

Accepted

## Context

Each key needs value data and metadata such as creation and update timestamps. Later phases will add TTL and eviction metadata.

## Decision

Make `CacheEntry` immutable. Replacing a value creates a new entry that preserves `createdAt` and updates `updatedAt`.

## Why this

Immutable entries are easier to reason about under concurrent reads. A reader either sees the old entry or the new entry, never a partially mutated entry.

## Why not alternatives

A mutable entry object would reduce allocation during replacement, but it would require careful synchronization or volatile fields as metadata grows.

## Complexity

Low now. It may require revisiting when LRU needs access-order updates, because access metadata changes often.

## Performance

Replacements allocate a new `CacheEntry`. This is acceptable in Phase 2 and should be measured under write-heavy workloads later.

## Scalability

Immutable snapshots help preserve correctness as the system grows. High write rates may increase allocation pressure.

## Concurrency

Readers see stable entry state. Writers atomically publish replacement entries through `ConcurrentHashMap`.

## Failure behavior

Allocation pressure can become a problem under heavy writes or large metadata. Future optimization should be benchmark-driven.

## Production examples

Immutable value objects are common in concurrent Java systems because they reduce lock requirements and memory visibility surprises.

## Tradeoffs

This favors correctness and readability over minimizing allocations.
