# Smart Scheduling Assignment

> **A Java-based Smart Scheduling system** designed to model and analyze complex task dependencies in Smart City and Smart Campus environments.  
> This project integrates **advanced graph algorithms** — from *SCC detection* to *topological sorting* and *critical path analysis* — to simulate real-world scheduling workflows efficiently.

---

###  Overview

This assignment demonstrates how **graph theory** and **algorithmic design** can be applied to intelligent scheduling.  
It includes:

-  **Strongly Connected Components (SCC)** detection using *Tarjan’s Algorithm*
-  **Condensation Graph** (DAG of SCCs) construction
-  **Topological Sorting** via *Kahn’s Algorithm*
-  **Shortest and Longest Path (Critical Path)** computations on DAGs
-  **Instrumentation** for performance and operation metrics
-  **JUnit5 Tests** for correctness, edge cases, and scalability
-  **Automated Runner** over multiple JSON datasets

Together, these components form a complete scheduling analysis framework that meets all **algorithmic and analytical requirements** of the assignment.

---


---

## 📁 Project Structure

```
src/
├── main/java/
│ ├── graph/common → Graph model, JSON reader, Metrics interface
│ ├── graph/scc → Tarjan SCC implementation + condensation builder
│ ├── graph/topo → Topological sorting (Kahn)
│ ├── graph/dagsp → Shortest & longest path on DAG
│ └── app → Runner / Main entry point
├── test/java → JUnit5 deterministic & edge-case tests
data/ → 9 datasets (small, medium, large)
output/ → results.csv (collected metrics)
```


---

##  Weight Model

All computations use **edge weights** from the JSON datasets.  
Dynamic programming on the **condensation DAG** uses these edge weights to compute **shortest** and **longest (critical)** paths.

---

##  Build & Run

**Requirements:** Java 17 and Maven.

From the project root, run:

```bash
mvn -q test
mvn -q package
java -cp target/smartschedulingassignment-1.0-SNAPSHOT.jar app.App

```

## This will:

- Read all graphs under data/*.json

- Compute SCCs → Condensation DAG → Topological order → DAG shortest & longest paths

- Write results into output/results.csv

---

# Analysis

## The results show clear patterns:

- Tarjan’s SCC algorithm scales linearly with vertices and edges (O(V + E)).

- As graph size and density grow, tarjan_visits and tarjan_edges increase proportionally.

- Most large graphs (datasets 4–8) are fully cyclic, forming one large SCC,
- reducing the condensation DAG to a single node — making Kahn’s topological sort trivial (kahn_pops ≈ 1).

- Smaller graphs show multiple SCCs, leading to nontrivial condensation DAGs and meaningful critical-path computations.

- DAG shortest-path relaxations stay low because many graphs are cyclic — after SCC compression, only small DAGs remain.

- Performance is excellent: even dense graphs with >150 edges finish in under 5 ms.


## Assignment Coverage

| **Requirement** | **Implemented** |
|------------------|-----------------|
| SCC (Tarjan) + condensation DAG | ✅ |
| Topological ordering (Kahn) | ✅ |
| Shortest & longest paths in DAG | ✅ |
| Metrics instrumentation (time, counters) | ✅ |
| Dataset generation (small, medium, large) | ✅ |
| 9 datasets stored in `/data` | ✅ |
| JUnit tests (edge + deterministic) | ✅ |
| Results table per dataset | ✅ |
| Analysis & conclusions | ✅ |
| README as report | ✅ |

---

## Testing

All core algorithms have **JUnit5 tests** under `src/test/java`, covering:

-  Simple DAG (no SCCs)
-  Graph with one cycle
-  Graph with multiple SCCs
-  Empty / single-node graphs


