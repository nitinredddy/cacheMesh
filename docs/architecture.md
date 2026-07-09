# CacheMesh Architecture

This document evolves with the implementation. Diagrams are updated when a feature changes component boundaries, request flow, or deployment topology.

## Current Architecture

Phase 2 implements the local storage engine. Networking, protocol parsing, eviction, TTL, cluster behavior, replication, and metrics remain planned components.

```mermaid
flowchart LR
    Client["Client API"] --> Protocol["Protocol"]
    Protocol --> Networking["TCP Networking"]
    Networking --> Storage["Storage Engine"]
    Storage --> TTL["TTL Manager"]
    Storage --> Eviction["Eviction Policy"]
    Storage --> Metrics["Metrics"]
    Cluster["Cluster Coordinator"] --> Hashing["Consistent Hashing"]
    Cluster --> Membership["Membership"]
    Cluster --> Replication["Replication"]
    Networking --> Cluster
```

## Component Responsibilities

| Component | Responsibility | Status |
| --- | --- | --- |
| `client` | Client API and future routing decisions | Planned for Phase 6 |
| `common` | Shared domain types and errors | Reserved |
| `networking` | TCP server, connection lifecycle, IO | Planned for Phase 5 |
| `protocol` | Command parsing, validation, response encoding | Planned for Phase 5 |
| `storage` | Single-node key-value operations | Implemented in Phase 2 |
| `eviction` | Custom LRU and later eviction policies | Planned for Phase 3 |
| `ttl` | Lazy and active expiration | Planned for Phase 4 |
| `cluster` | Node abstractions and topology coordination | Planned for Phase 6 |
| `hashing` | Consistent hashing and virtual nodes | Planned for Phase 7 |
| `replication` | Primary-replica write propagation | Planned for Phase 8 |
| `membership` | Heartbeats and failure detection | Planned for Phase 9 |
| `metrics` | Counters, timers, gauges | Planned for Phase 11 |
| `util` | Small helpers with strict review before inclusion | Reserved |

## Single-Node Storage Request Lifecycle

```mermaid
sequenceDiagram
    participant Caller
    participant CacheStore
    participant InMemoryCacheStore
    participant ConcurrentHashMap
    participant CacheEntry

    Caller->>CacheStore: put(key, value)
    CacheStore->>InMemoryCacheStore: validate key and value
    InMemoryCacheStore->>ConcurrentHashMap: compute(key, remappingFunction)
    ConcurrentHashMap->>CacheEntry: create or replace immutable entry
    InMemoryCacheStore-->>Caller: return

    Caller->>CacheStore: get(key)
    CacheStore->>InMemoryCacheStore: validate key
    InMemoryCacheStore->>ConcurrentHashMap: get(key)
    ConcurrentHashMap-->>InMemoryCacheStore: CacheEntry
    InMemoryCacheStore-->>Caller: Optional defensive copy of value
```

## Planned Cluster Topology

```mermaid
flowchart TB
    Client["CacheMesh Client"] --> Ring["Consistent Hash Ring"]
    Ring --> NodeA["Node A - Primary"]
    Ring --> NodeB["Node B - Primary"]
    Ring --> NodeC["Node C - Primary"]
    NodeA --> ReplicaB["Replica on Node B"]
    NodeB --> ReplicaC["Replica on Node C"]
    NodeC --> ReplicaA["Replica on Node A"]
    NodeA <--> Membership["Membership and Heartbeats"]
    NodeB <--> Membership
    NodeC <--> Membership
```

## Class Diagram

```mermaid
classDiagram
    class CacheStore {
        <<interface>>
        +put(String key, byte[] value) void
        +get(String key) Optional~byte[]~
        +delete(String key) boolean
        +containsKey(String key) boolean
        +size() int
        +clear() void
    }

    class InMemoryCacheStore {
        -ConcurrentMap~String, CacheEntry~ entries
        -Clock clock
        +put(String key, byte[] value) void
        +get(String key) Optional~byte[]~
        +delete(String key) boolean
        +containsKey(String key) boolean
        +size() int
        +clear() void
    }

    class CacheEntry {
        -String key
        -byte[] value
        -Instant createdAt
        -Instant updatedAt
        +create(String key, byte[] value, Instant now) CacheEntry
        +replaceValue(byte[] newValue, Instant now) CacheEntry
        +value() byte[]
        +valueSizeBytes() int
    }

    CacheStore <|.. InMemoryCacheStore
    InMemoryCacheStore --> CacheEntry
```

## Data Flow

Current local data flow:

1. Caller invokes `CacheStore`.
2. `InMemoryCacheStore` validates the key and value.
3. `ConcurrentHashMap` performs the atomic map operation.
4. `CacheEntry` stores an immutable snapshot of the value and timestamps.
5. `get` returns a defensive copy so callers cannot mutate stored state.

## Request Lifecycle

The current request lifecycle is in-process only. Phase 5 will wrap this storage lifecycle with a TCP protocol and server.

## Cluster Topology

No cluster topology exists yet. The first cluster abstraction is scheduled for Phase 6, after the local storage and networking path are stable.
