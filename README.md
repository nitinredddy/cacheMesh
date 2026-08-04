# CacheMesh

> A Redis-inspired distributed in-memory key-value cache built in Java to explore concurrent programming, caching algorithms, and distributed systems.

![Java](https://img.shields.io/badge/Java-21-orange)
![Gradle](https://img.shields.io/badge/Gradle-9.2-blue)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

---

## Overview

CacheMesh is a production-oriented distributed caching system built from scratch in Java.

The goal of this project is **not to recreate Redis**, but to understand and implement the engineering principles behind modern distributed caching systems.

The project begins as a high-performance, thread-safe, single-node cache and gradually evolves into a distributed system supporting networking, persistence, replication, and cluster management.

This project focuses on clean architecture, concurrency, performance, and scalable system design.

---

## Why CacheMesh?

Modern applications cannot rely solely on databases for every request.

Imagine a backend serving millions of users.

```
Client
   │
   ▼
Backend
   │
   ▼
Database
```

Every request hitting the database leads to:

- Increased latency
- Higher infrastructure costs
- Database bottlenecks
- Poor scalability

Caching solves this problem.

```
Client
   │
   ▼
Backend
   │
   ▼
Cache
   │
   ▼
Database
```

Frequently accessed data is served directly from memory, reducing response times from milliseconds to microseconds while significantly decreasing database load.

CacheMesh is an educational implementation of these concepts.

---

# Project Goals

- Build a production-quality caching engine
- Learn concurrent programming in Java
- Understand cache eviction algorithms
- Implement expiration strategies
- Build networking from scratch
- Explore persistence techniques
- Learn distributed systems through implementation
- Write clean, maintainable, testable code

---

# Technology Stack

| Component | Technology |
|------------|------------|
| Language | Java 21 |
| Build Tool | Gradle |
| Testing | JUnit 5 |
| Concurrency | ConcurrentHashMap |
| Networking | Java TCP Sockets *(Planned)* |
| Persistence | Snapshot + Write-Ahead Log *(Planned)* |

---

# Architecture

```
                    Client
                       │
                       ▼
                 Cache API Layer
                       │
        ┌──────────────┼──────────────┐
        ▼              ▼              ▼
   Storage Engine   Expiration    Eviction
                        │              │
                        └──────┬───────┘
                               ▼
                         Cache Entries
```

The project follows the Single Responsibility Principle where every module owns exactly one responsibility.

| Module | Responsibility |
|---------|----------------|
| api | Public cache interface |
| storage | Data storage engine |
| model | Cache objects |
| expiration | TTL management |
| eviction | Cache replacement policies |
| metrics | Runtime statistics |
| benchmark | Performance measurement |
| exceptions | Custom exceptions |

---

# Development Roadmap

## Version 0.1 — Single Node Cache

### Features

- Thread-safe storage
- PUT
- GET
- DELETE
- EXISTS
- SIZE
- CLEAR

---

## Version 0.2 — Expiration

### Features

- Time-To-Live (TTL)
- Lazy expiration
- Background cleanup scheduler
- Automatic removal of expired entries

---

## Version 0.3 — Eviction

### Features

- Configurable cache capacity
- Custom LRU eviction policy
- Access tracking
- Automatic eviction on capacity overflow

---

## Version 0.4 — Networking

### Features

- TCP Server
- TCP Client
- Redis-inspired text protocol

Example

```
PUT user123 hello

GET user123

DELETE user123
```

---

## Version 0.5 — Persistence

### Features

- Snapshot persistence
- Write-Ahead Log (WAL)
- Crash recovery
- Startup restoration

---

## Version 0.6 — Distributed Cache

### Features

- Multiple cache nodes
- Consistent hashing
- Replication
- Heartbeats
- Failure detection
- Cluster rebalancing

---

# Project Structure

```
src
└── main
    └── java
        └── com
            └── cachemesh
                ├── api
                ├── benchmark
                ├── eviction
                ├── exceptions
                ├── expiration
                ├── metrics
                ├── model
                └── storage
```

---

# Running App.java

Run the app from the project root so Java can resolve packages from `src/main/java`.

Using Gradle, if it is installed:

```bash
gradle run
```

Using `javac` directly:

```bash
javac -d build/classes/java/main $(find src/main/java -name "*.java")
java -cp build/classes/java/main com.cachemesh.App
```

Do not compile from inside `src/main/java/com/cachemesh`; that makes Java look for imported packages in the wrong place.

---

# Design Principles

CacheMesh follows several software engineering principles.

- SOLID Principles
- Composition over Inheritance
- Clean Architecture
- Separation of Concerns
- Thread Safety by Design
- Immutable Data Models where appropriate
- Defensive Programming

---

# Learning Objectives

This project explores several important computer science topics.

- Concurrent Programming
- Java Collections
- Thread Safety
- Scheduling
- Cache Eviction Algorithms
- Networking
- Serialization
- Persistence
- Distributed Systems
- Consistent Hashing
- Replication
- Fault Tolerance

---

# Current Status

🚧 **Under Active Development**

Current Version

```
v0.1.0
```

Completed

- [ ] Storage Engine
- [ ] Cache API
- [ ] Cache Entry Model
- [ ] Unit Tests

Upcoming

- TTL Expiration
- LRU Eviction
- TCP Server
- Persistence
- Distributed Cluster

---

# Inspiration

This project is inspired by the design principles behind:

- Redis
- Memcached
- Hazelcast
- Apache Ignite

CacheMesh is an educational implementation and is not intended to replace these production-grade systems.

---

# License

This project is licensed under the MIT License.
