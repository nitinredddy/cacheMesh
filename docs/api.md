# CacheMesh API

The public protocol is not implemented in Phase 1. This document records the intended direction and will become authoritative when networking begins in Phase 5.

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

Examples will be added when the protocol is implemented.
