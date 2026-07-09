# CacheMesh

CacheMesh is a production-oriented learning project for building a distributed in-memory key-value cache inspired by Redis Cluster. The goal is not to produce a quick demo. The goal is to build the system incrementally while documenting engineering decisions, tradeoffs, failure modes, and test evidence.

## Current Milestone

`v0.1.0 - Project Setup`

Phase 1 establishes the repository structure, build configuration, documentation system, and architectural direction. No cache behavior has been implemented yet.

## Target Capabilities

- Single-node `PUT`, `GET`, `DELETE`, and `UPDATE`
- TTL expiration with lazy and active cleanup
- Custom LRU eviction built from a hash table and doubly linked list
- TCP server and client protocol
- Multiple cache nodes
- Consistent hashing with virtual nodes
- Replication
- Heartbeat-based failure detection
- Cluster membership and rebalancing
- Metrics and benchmark reporting
- Docker and Docker Compose deployment

## Architecture Direction

CacheMesh will start as a clean single-node storage engine and evolve into a distributed cache. The codebase is organized around bounded technical packages:

- `client`: client-side API and routing
- `common`: shared domain types
- `networking`: TCP server, connection handling, and IO boundaries
- `protocol`: command parsing and response encoding
- `storage`: core key-value storage
- `eviction`: eviction policies
- `ttl`: expiration policy and scheduling
- `cluster`: node orchestration abstractions
- `hashing`: consistent hashing and virtual nodes
- `replication`: primary-replica write propagation
- `membership`: heartbeats and membership state
- `metrics`: counters, timers, and gauges
- `util`: small cross-cutting helpers

## Build

The project is configured for Gradle and Java 25, the latest LTS target selected for this project. This workstation currently has Java 23 installed and no global Gradle binary, so Phase 1 includes a local source verification script until the Gradle wrapper can be generated with a Java 25 toolchain.

```bash
./scripts/verify-local.sh
```

When Gradle is available:

```bash
gradle clean test
```

## Documentation

- [Explanations](docs/explanations.md)
- [Architecture](docs/architecture.md)
- [API](docs/api.md)
- [Benchmarks](docs/benchmarks.md)
- [Engineering Decisions](docs/decisions.md)
- [Release Notes](docs/releases/v0.1.0.md)

## Phase Roadmap

1. Project initialization
2. Single-node cache
3. Custom LRU eviction
4. TTL expiration
5. Networking
6. Multiple cache nodes
7. Consistent hashing
8. Replication
9. Failure detection
10. Rebalancing
11. Metrics

## Lessons Learned

Phase 1 is intentionally conservative. A distributed cache becomes difficult to reason about quickly, so the project starts with explicit module boundaries, documentation habits, and verification scripts before adding behavior.
