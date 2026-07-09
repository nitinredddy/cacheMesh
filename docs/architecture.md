# CacheMesh Architecture

This document evolves with the implementation. Diagrams are updated when a feature changes component boundaries, request flow, or deployment topology.

## Phase 1 Architecture

Phase 1 defines the intended architecture but does not yet implement cache behavior.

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

| Component | Responsibility | Phase |
| --- | --- | --- |
| `client` | Client API and future routing decisions | 6 |
| `common` | Shared value objects and errors | 2 |
| `networking` | TCP server, connection lifecycle, IO | 5 |
| `protocol` | Command parsing, validation, response encoding | 5 |
| `storage` | Single-node key-value operations | 2 |
| `eviction` | Custom LRU and later eviction policies | 3 |
| `ttl` | Lazy and active expiration | 4 |
| `cluster` | Node abstractions and topology coordination | 6 |
| `hashing` | Consistent hashing and virtual nodes | 7 |
| `replication` | Primary-replica write propagation | 8 |
| `membership` | Heartbeats and failure detection | 9 |
| `metrics` | Counters, timers, gauges | 11 |
| `util` | Small helpers with strict review before inclusion | Any |

## Planned Single-Node Request Lifecycle

```mermaid
sequenceDiagram
    participant User
    participant Client
    participant Protocol
    participant Storage
    participant TTL
    participant Eviction
    participant Metrics

    User->>Client: PUT key value
    Client->>Protocol: Encode command
    Protocol->>Storage: Store entry
    Storage->>TTL: Register expiration metadata
    Storage->>Eviction: Record access/write
    Storage->>Metrics: Record latency and write count
    Storage-->>Protocol: Result
    Protocol-->>Client: Response
    Client-->>User: OK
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

## Class Diagram Placeholder

Phase 2 will add the first concrete classes: `CacheStore`, `CacheEntry`, and storage-facing tests. The class diagram will be added when those responsibilities are implemented.

## Data Flow

No runtime data flow exists yet. The intended flow is:

1. Client sends a command.
2. Protocol layer parses and validates it.
3. Networking layer dispatches it to the correct local or remote node.
4. Storage layer executes the operation.
5. TTL, eviction, replication, and metrics observe or modify the operation according to their contracts.

## Request Lifecycle

No request lifecycle exists yet because Phase 1 does not implement a server. Phase 5 will define the concrete lifecycle for TCP requests.

## Cluster Topology

No cluster topology exists yet. The first cluster abstraction is scheduled for Phase 6, after the local storage and networking path are stable.
