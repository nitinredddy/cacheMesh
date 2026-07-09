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
