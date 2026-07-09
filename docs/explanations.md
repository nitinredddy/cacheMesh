# CacheMesh Explanations

This document is append-only. Each completed feature or phase gets a full engineering explanation so the project reads like a real design history rather than a pile of code.

# Phase 1 - Project Initialization

## Problem Statement

CacheMesh needs a professional repository foundation before implementing cache behavior. Distributed systems fail when complexity is introduced into an unclear structure. The first problem is therefore not `PUT` or `GET`; it is creating a codebase where future storage, networking, concurrency, replication, and membership logic can evolve without turning into a single tightly coupled module.

## Motivation

The project is meant to demonstrate backend engineering depth. A clean initial structure makes later phases easier to review, test, benchmark, and explain. It also mirrors how production systems are started: define build tooling, package boundaries, documentation rules, and verification before adding user-visible behavior.

## Requirements

- Initialize a Java project.
- Prefer Gradle as the build tool.
- Establish production-friendly package boundaries.
- Create required documentation files.
- Document architecture direction and early decisions.
- Add a verification path for the current machine.
- Initialize Git history with a meaningful Phase 1 commit and milestone tag.

## Alternative approaches

1. Use Maven instead of Gradle.
2. Use a flat Java source tree with all classes in one package.
3. Start directly with cache operations and add structure later.
4. Use Spring Boot or another application framework from the beginning.
5. Use a multi-module Gradle build immediately.

## Advantages

Gradle gives strong dependency management, test integration, toolchain configuration, and future support for benchmarks or integration tests. A package-first structure gives each future subsystem a clear home. Starting with documentation creates a habit of explaining tradeoffs while they are still fresh.

## Disadvantages

This phase does not deliver cache functionality. Some users may perceive that as slow progress. Also, declaring package boundaries early can create minor churn if future design discoveries require movement.

## Chosen approach

Use a single Gradle Java project with explicit packages under `com.cachemesh`. Keep the build simple and avoid frameworks. Add documentation up front. Configure Java 25 as the intended LTS target, while including a local verification script because this workstation currently has Java 23 and no global Gradle binary.

## Reasoning

The system will contain storage, eviction, TTL, networking, hashing, replication, membership, and metrics. These areas have different responsibilities and failure modes. A single Gradle module is enough for now because there is not yet enough code to justify module boundaries at the build level. Package boundaries provide structure without premature build complexity.

Spring Boot is intentionally avoided in Phase 1. CacheMesh should teach networking, protocol design, concurrency, and distributed systems mechanics directly. A framework may become useful later for metrics or deployment ergonomics, but introducing it now would hide important mechanics.

## Time Complexity

No runtime data path exists in Phase 1. Build configuration and documentation have no application time complexity.

## Space Complexity

No runtime storage is allocated by the application. Repository size is limited to source skeletons and documentation.

## Concurrency implications

No concurrent behavior exists yet. The package structure reserves dedicated areas for concurrency-sensitive components such as storage, TTL scheduling, replication, membership, and metrics. Future phases will document lock strategy and memory visibility decisions where relevant.

## Scalability implications

The initial architecture separates concerns that scale differently. Storage will scale by key count and memory footprint. Networking will scale by connections and requests per second. Hashing and cluster membership will scale by node count. Keeping these concerns separate prevents one subsystem from owning unrelated scaling decisions.

## Failure scenarios

Phase 1 has build and tooling failure scenarios rather than runtime failures:

- A developer may not have Java 25 installed.
- Gradle may not be installed globally.
- Dependencies may not resolve without network access.
- Documentation may drift if future phases skip updates.

The mitigation is to document the intended toolchain, provide a local source verification script, and keep docs required for every phase.

## How Redis approaches this

Redis is a C codebase with a compact internal architecture and strong ownership of networking, protocol parsing, event loops, storage, expiration, and replication. CacheMesh will not copy Redis internals directly, but it will mirror the discipline of keeping the command path, storage model, and cluster behavior explicit.

## How Memcached approaches this

Memcached is intentionally smaller in scope than Redis Cluster. It focuses on an efficient in-memory key-value service, simple protocol support, and predictable performance. CacheMesh will borrow the idea of starting with a small reliable core before adding distributed behavior.

## How Cassandra or DynamoDB would approach similar problems

Cassandra and DynamoDB treat distribution, replication, partitioning, and failure as first-class architecture concerns. They use consistent hashing or partitioning strategies, membership concepts, replication factors, and failure-aware request paths. CacheMesh will approach those ideas incrementally after the single-node core is correct.

## Possible future improvements

- Generate and commit the Gradle wrapper after a Gradle installation is available.
- Add CI for `gradle clean test`.
- Add Checkstyle, SpotBugs, or Error Prone once the codebase has enough behavior to justify static analysis policy.
- Split into Gradle subprojects if package boundaries become build or deployment boundaries.

## Interview questions this feature prepares me for

- How do you structure a backend system before implementation?
- When would you avoid a framework?
- How do you decide between Maven and Gradle?
- Why should distributed systems be built incrementally?
- How do you prevent documentation from drifting away from implementation?
- What package boundaries would you expect in a distributed cache?

## Design Review

### What was built

Phase 1 created the repository skeleton, Gradle build files, package layout, documentation set, README, Git workflow expectations, and a local verification script.

### Why this implementation is correct

The implementation is intentionally minimal. It creates structure without pretending that behavior exists. The chosen package boundaries map directly to the requested roadmap and keep future features discoverable.

### Known limitations

- No cache operations exist yet.
- The Gradle wrapper has not been generated because Gradle is not installed in the current environment.
- Full Gradle verification requires Java 25 and Gradle dependency resolution.

### Scalability concerns

No runtime scalability concerns exist yet. The main risk is architectural over-fragmentation if package boundaries become too rigid before implementation teaches us more.

### Production alternatives

A production team might start with an internal service template, CI/CD pipeline, dependency scanning, static analysis, and container images from day one. CacheMesh starts lighter to keep the learning surface focused.

### Future improvements

- Add wrapper files with a pinned Gradle version.
- Add CI.
- Add automated formatting and static analysis.
- Add architectural decision records for each major change.

### Technical debt introduced

The only intentional debt is the temporary local verification script used until Gradle wrapper generation is possible.

### Refactoring opportunities

No code refactoring is needed yet. The package list should be revisited after Phase 5, when storage, protocol, and networking responsibilities become clearer.

# Phase 2 - Single-Node Cache

## Problem Statement

CacheMesh needs a correct single-node storage engine before distributed behavior is introduced. A distributed cache is only as reliable as the local cache implementation running on each node. The immediate problem is to support basic key-value operations safely under concurrent access.

## Motivation

`PUT`, `GET`, and `DELETE` are the minimum useful cache operations. Building them first lets us establish the storage contract, test strategy, data representation, and concurrency baseline. Later features such as TTL, LRU, replication, and rebalancing will all compose around this local storage boundary.

## Requirements

- Store values by key.
- Retrieve values by key.
- Delete values by key.
- Use `ConcurrentHashMap`.
- Represent stored data with `CacheEntry`.
- Validate invalid input.
- Support concurrent reads and writes.
- Add unit tests, edge-case tests, and concurrency tests.
- Add basic benchmark coverage.
- Update documentation and release notes.

## Alternative approaches

1. Use a plain `HashMap` guarded by `synchronized`.
2. Use a `HashMap` guarded by `ReadWriteLock`.
3. Use `ConcurrentHashMap`.
4. Use a third-party cache library such as Caffeine.
5. Store `String` values instead of `byte[]` values.

## Advantages

`ConcurrentHashMap` provides mature, high-quality concurrent access without forcing all operations through one global lock. A narrow `CacheStore` interface keeps storage decoupled from future protocol and networking layers. Immutable `CacheEntry` instances make each stored value snapshot easier to reason about.

Using `byte[]` values keeps the storage layer binary-safe. This is closer to real cache systems, where payloads may be JSON, encoded objects, compressed bytes, images, protocol buffers, or arbitrary binary data.

## Disadvantages

Defensive copying adds CPU and memory overhead on reads and writes. `ConcurrentHashMap` also does not solve every concurrency problem; compound multi-key operations would still need higher-level coordination. The current implementation has no memory limit, no TTL expiration, no eviction, and no persistence.

## Chosen approach

Use `InMemoryCacheStore`, backed by `ConcurrentHashMap<String, CacheEntry>`. Expose behavior through a small `CacheStore` interface. Store immutable `CacheEntry` objects containing key, value, creation timestamp, and update timestamp. Copy byte arrays on write and read.

## Reasoning

The cache needs high read/write concurrency, and Phase 2 does not require transactional multi-key operations. `ConcurrentHashMap` is therefore a better default than a manually locked `HashMap`. It lets independent keys proceed concurrently and gives us atomic per-key updates through `compute`.

The implementation uses `compute` during `put` so replacing an existing entry can preserve `createdAt` while updating `updatedAt`. That detail is small now, but it matters later when TTL, metrics, and debugging need accurate metadata.

The storage layer returns `Optional<byte[]>` for `get` because a missing key is an expected cache outcome, not an exceptional condition.

## Time Complexity

- `put`: expected O(1)
- `get`: expected O(1)
- `delete`: expected O(1)
- `containsKey`: expected O(1)
- `size`: effectively O(1), with concurrent-map semantics

Hash collisions can degrade map behavior, but Java's hash map implementations include collision handling improvements that reduce worst-case risk compared with older hash tables.

## Space Complexity

Space is O(n + total value bytes), where n is the number of keys. Each entry stores:

- key reference
- copied value byte array
- creation timestamp
- update timestamp
- map overhead

There is currently no upper bound on memory use. That is intentional for Phase 2 and will be addressed by LRU and metrics in later phases.

## Concurrency implications

`ConcurrentHashMap` provides thread-safe map operations. `put` uses atomic per-key remapping through `compute`. `get` retrieves the current entry reference and returns a defensive copy of the value. `delete` removes a key atomically.

The immutable `CacheEntry` design prevents readers from observing partially mutated entry state. Defensive copies prevent callers from mutating the stored byte array after `put` or after `get`.

## Scalability implications

This implementation scales vertically within one JVM by allowing concurrent access across keys. It does not scale beyond one process yet. Horizontal scalability requires consistent hashing, node membership, replication, and rebalancing in later phases.

The current memory model is unbounded. Under high write volume, a node can exhaust heap memory. LRU and TTL will reduce that risk, but production systems also need memory accounting, backpressure, and operational alerts.

## Failure scenarios

- A null key throws `NullPointerException`.
- A blank key throws `IllegalArgumentException`.
- A null value throws `NullPointerException`.
- A missing key returns `Optional.empty()`.
- Deleting a missing key returns `false`.
- Concurrent writes to the same key are last-writer-wins.
- Heap exhaustion is possible because no memory limit exists yet.

## How Redis approaches this

Redis stores keys and values in highly optimized in-memory data structures. It is mostly single-threaded for command execution in the classic model, which avoids many locking problems while still supporting high throughput through efficient event-loop design. Redis also supports binary-safe strings, expiration metadata, eviction policies, and replication.

## How Memcached approaches this

Memcached stores opaque byte values by key and treats cache misses as normal. It uses slab allocation and LRU behavior to control memory. CacheMesh borrows the idea that values should be treated as opaque payloads, but Phase 2 does not yet implement memory classes or eviction.

## How Cassandra or DynamoDB would approach similar problems

Cassandra and DynamoDB are not in-memory caches, but they also separate local storage mechanics from distributed routing and replication. They treat writes, reads, partitioning, and replication as explicit parts of the architecture. CacheMesh starts with local storage first, then will add partitioning and replication once the local contract is stable.

## Possible future improvements

- Add `UPDATE` semantics that fail when a key does not exist.
- Add typed result objects if callers need more detail than boolean or optional.
- Add memory accounting.
- Add value size limits.
- Add TTL metadata to `CacheEntry`.
- Add LRU access tracking without corrupting storage encapsulation.
- Add JMH benchmarks.

## Interview questions this feature prepares me for

- Why choose `ConcurrentHashMap` over `HashMap` plus a lock?
- What does `ConcurrentHashMap` guarantee, and what does it not guarantee?
- Why return `Optional` for cache misses?
- Why are defensive copies necessary for `byte[]` values?
- What are the tradeoffs between binary-safe values and string values?
- How would you prevent unbounded memory growth?
- What happens during concurrent writes to the same key?
- How would this local cache become part of a distributed cache?

## Design Review

### What was built

Phase 2 implemented a single-node storage engine with `put`, `get`, `delete`, `containsKey`, `size`, and `clear`. It added immutable `CacheEntry` values, JUnit tests, local dependency-free tests, a concurrency test, and a basic benchmark harness.

### Why this implementation is correct

Each public operation validates inputs before touching the map. `put` uses `ConcurrentHashMap.compute` to atomically insert or replace the entry for a key. `CacheEntry` is immutable, and values are copied at the storage boundary, so caller-side mutation cannot corrupt cache state.

### Known limitations

- No TTL expiration.
- No LRU eviction.
- No memory limit.
- No network protocol.
- No replication.
- No persistence.
- No p50, p95, or p99 benchmark reporting yet.

### Scalability concerns

The implementation scales within a single JVM but not across nodes. It can also run out of memory because it accepts unlimited keys and values.

### Production alternatives

A production team might use Caffeine for local caching, Netty for networking, JMH for benchmarking, and Micrometer for metrics. CacheMesh deliberately implements the storage path manually first to make the underlying tradeoffs visible.

### Future improvements

Add TTL, LRU, memory accounting, value size limits, and benchmark histograms. Introduce higher-level command results when networking needs precise protocol responses.

### Technical debt introduced

The dependency-free local test harness duplicates some JUnit test intent. This is acceptable temporary debt caused by the current workstation lacking Gradle and Java 25. Once the Gradle wrapper is available, JUnit should become the primary verification path.

### Refactoring opportunities

Input validation may move into a shared key validator if protocol parsing and client APIs need the same rules. Result types may also become useful once network responses need richer status information.
