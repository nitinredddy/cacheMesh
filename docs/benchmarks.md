# CacheMesh Benchmarks

Benchmarks are recorded as the system gains runtime behavior. Early benchmarks are intentionally simple and should not be treated as production-grade performance claims.

## Planned Measurements

| Measurement | Status |
| --- | --- |
| Average GET latency | Started in Phase 2 |
| Average PUT latency | Started in Phase 2 |
| P50 latency | Not started |
| P95 latency | Not started |
| P99 latency | Not started |
| Requests per second | Started in Phase 2 |
| Hit rate | Started in Phase 2 |
| Memory usage | Not started |
| Eviction count | Not started |
| Expired keys | Not started |
| Replication lag | Not started |
| Key migration time | Not started |

## Phase 1 Notes

No benchmark is applicable yet. The only verification performed in Phase 1 is source compilation of the skeleton with the locally installed Java compiler.

## Phase 2 - Single-Node Storage Microbenchmark

Date: 2026-07-10

Environment:

- OS: Darwin 24.1.0 arm64
- JVM available locally: Java 23.0.1
- Benchmark harness: `./scripts/benchmark-local.sh`
- Data structure: `ConcurrentHashMap<String, CacheEntry>`
- Operations: 10,000 warmup operations, then 100,000 measured operations
- Value size: 15 bytes

Results:

| Operation | Operations | Total ms | Average ns/op | Ops/sec | Hits |
| --- | ---: | ---: | ---: | ---: | ---: |
| `PUT` | 100,000 | 92.377 | 923 | 1,082,522 | 0 |
| `GET` | 100,000 | 16.782 | 167 | 5,958,884 | 100,000 |

Interpretation:

- `GET` is faster than `PUT` because it avoids map mutation and timestamp creation.
- `PUT` includes key mapping, value defensive copy, `Instant` creation, and `ConcurrentHashMap.compute`.
- This is a local smoke benchmark, not a statistically rigorous JMH benchmark.

Future benchmark improvements:

- Add JMH once the build wrapper and dependency resolution are available.
- Track p50, p95, and p99 latency.
- Include mixed read/write workloads.
- Include larger value sizes.
- Add multi-threaded throughput measurements.
