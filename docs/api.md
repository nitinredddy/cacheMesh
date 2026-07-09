# CacheMesh API

The public network protocol is not implemented yet. Phase 2 exposes an in-process Java storage API. This document records both the current Java API and the planned TCP protocol direction.

## Current Java API

`CacheStore` is the storage boundary for the single-node cache.

| Method | Behavior |
| --- | --- |
| `put(String key, byte[] value)` | Inserts or replaces a value. |
| `get(String key)` | Returns `Optional<byte[]>`; empty means the key is missing. |
| `delete(String key)` | Removes a key and returns whether it existed. |
| `containsKey(String key)` | Returns whether a key is currently stored. |
| `size()` | Returns the current number of entries. |
| `clear()` | Removes all entries. |

## Current Validation Rules

| Input | Rule |
| --- | --- |
| Key | Must not be null. |
| Key | Must not be blank. |
| Value | Must not be null. Empty byte arrays are allowed. |

## Current Storage Semantics

- Values are binary-safe `byte[]` payloads.
- Values are defensively copied on write and read.
- `put` is an upsert: inserting a missing key and replacing an existing key use the same method.
- `delete` is idempotent from a state perspective, but the boolean result reports whether an entry was removed.

## Planned Commands

| Command | Purpose | Planned Phase |
| --- | --- | --- |
| `PUT key value` | Store or replace a value | 5 |
| `GET key` | Read a value | 5 |
| `DELETE key` | Remove a key | 5 |
| `UPDATE key value` | Update an existing value | 5 |
| `PING` | Health check | 5 |
| `SYNC` | Replication synchronization | 8 |

## Planned Responses

| Response | Meaning |
| --- | --- |
| `OK` | Command succeeded |
| `VALUE <payload>` | Read succeeded |
| `NOT_FOUND` | Key does not exist or has expired |
| `ERROR <code> <message>` | Command failed |

## Planned Error Codes

| Code | Meaning |
| --- | --- |
| `BAD_COMMAND` | Unknown command |
| `BAD_ARGUMENTS` | Wrong argument count or invalid argument |
| `KEY_TOO_LARGE` | Key exceeds configured limit |
| `VALUE_TOO_LARGE` | Value exceeds configured limit |
| `NODE_UNAVAILABLE` | Target node cannot be reached |
| `NOT_PRIMARY` | Request was routed to a non-primary node |

## Protocol Direction

The first network protocol will likely be a simple line-oriented TCP protocol. This is easier to inspect with `telnet` or `nc`, keeps parsing educational, and avoids introducing HTTP or gRPC before the project needs them.

## Examples

Java usage:

```java
CacheStore store = new InMemoryCacheStore();
store.put("user:1", "alice".getBytes(StandardCharsets.UTF_8));
byte[] value = store.get("user:1").orElseThrow();
boolean removed = store.delete("user:1");
```

Network examples will be added when the protocol is implemented.
