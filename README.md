# Campus Route Planner

Campus Route Planner finds shortest routes in a directed, weighted graph using
Brute Force DFS and Floyd-Warshall. It prints distance matrices, objective
values, reconstructed routes, and a timing comparison.

## Project structure

- `src/App.java` starts input processing, runs both algorithms, and prints output.
- `src/model/Graph.java` stores the vertex count and weighted adjacency matrix.
- `src/model/PathResult.java` stores one route and its distance.
- `src/model/AlgorithmResult.java` stores Floyd-Warshall distances and next-hop data.
- `src/service/InputHandler.java` validates input and builds the graph.
- `src/service/OutputHandler.java` formats matrices, objective values, and routes.
- `src/service/AlgorithmComparator.java` compares distance matrices.
- `src/algorithms/BruteForceAlgorithm.java` enumerates simple DFS paths.
- `src/algorithms/FloydAlgorithm.java` runs Floyd-Warshall and reconstructs paths.

## Input format

```text
V E
from to weight
...
```

Vertex IDs are zero-based. Edges are directed and weights are nonnegative.
Duplicate directed edges keep the minimum weight. Whitespace may separate all
values.

Example:

```text
4 5
0 1 2
0 2 5
1 2 1
1 3 6
2 3 2
```

Compile and run:

```powershell
javac -d bin (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName)
java -cp bin App input\sample.txt
```

If no input argument is supplied, `App` uses `input/sample.txt`.

## Algorithms

### Brute Force

For each ordered pair, DFS explores every simple path and retains the minimum
cost. It does not revisit vertices in the current path.

```text
for each source u:
    for each destination v:
        DFS(u, v, visited, currentCost)
        retain the lowest-cost simple path
```

Worst-case time is exponential/factorial in the number of vertices. Space is
controlled by DFS depth and stored results and paths.

### Floyd-Warshall

Floyd-Warshall considers each vertex as a possible intermediate vertex:

```text
D[i][j] = min(D[i][j], D[i][k] + D[k][j])
next[i][j] = next[i][k] if D[i][j] improves
```

It runs in `O(V^3)` time and uses `O(V^2)` space. The next matrix reconstructs
the first hop of every shortest route. `INF` is displayed for unreachable pairs.

| Algorithm | Time complexity | Space complexity |
|---|---|---|
| Brute Force | Exponential/factorial worst case | DFS depth plus `O(V^2)` results and paths |
| Floyd-Warshall | `O(V^3)` | `O(V^2)` |

Brute Force becomes impractical as graph size grows because it enumerates simple
paths. Floyd-Warshall scales predictably with the vertex count.

## Benchmarks

The fixed requirements benchmark has 12 buildings (IDs 0–11) and 20 directed
roads in `input/benchmarks/benchmark12.txt`:

```text
(0,1,4), (0,3,9), (1,2,3), (1,4,5), (2,5,6), (3,4,2), (3,6,7), (4,5,1),
(4,7,4), (5,8,5), (6,7,3), (6,9,8), (7,8,2), (7,10,6), (8,11,4),
(9,10,2), (10,11,3), (11,0,12), (2,9,10), (5,10,3)
```

Additional benchmark datasets cover 5, 10, 15, 20, 25, 30, 35, and 40
buildings. Each file contains a sparse directed graph with two outgoing edges
for each building:

| Buildings | Edges | File |
|---:|---:|---|
| 5 | 10 | `input/benchmarks/benchmark5.txt` |
| 10 | 20 | `input/benchmarks/benchmark10.txt` |
| 15 | 30 | `input/benchmarks/benchmark15.txt` |
| 20 | 40 | `input/benchmarks/benchmark20.txt` |
| 25 | 50 | `input/benchmarks/benchmark25.txt` |
| 30 | 60 | `input/benchmarks/benchmark30.txt` |
| 35 | 70 | `input/benchmarks/benchmark35.txt` |
| 40 | 80 | `input/benchmarks/benchmark40.txt` |

Sparse graphs have relatively few edges (about `4V`). Dense graphs have about
25% of all possible directed edges without self-loops. Disconnected graphs
contain two separate vertex groups with edges only within each group.

| Graph type | Vertices | Edges | File |
|---|---:|---:|---|
| Sparse | 20 | 80 | `input/benchmarks/sparse20.txt` |
| Sparse | 40 | 160 | `input/benchmarks/sparse40.txt` |
| Dense | 20 | 95 | `input/benchmarks/dense20.txt` |
| Dense | 40 | 390 | `input/benchmarks/dense40.txt` |
| Disconnected | 20 | 80 | `input/benchmarks/disconnected20.txt` |
| Disconnected | 40 | 160 | `input/benchmarks/disconnected40.txt` |

Benchmark edge weights range from 1 through 100. All files use the input
format described above.

## Experimental results

Each algorithm has a five-minute timeout. Timed-out runs are labeled `TIMEOUT`
and do not produce a result for comparison.

### Performance comparison

The chart compares measured execution times and estimated memory consumption
across the building-count benchmarks.

![Campus Route Planner performance comparison](assets/algorithm-comparisons.webp)

### Experimental benchmarks

Actual measurements collected locally:

| Dataset | Brute Force | Floyd-Warshall | Match |
|---|---:|---:|---|
| sparse20.txt | 7034.240 ms | 1.637 ms | Yes |
| dense20.txt | 64710.492 ms | 1.230 ms | Yes |
| disconnected20.txt | 34.344 ms | 0.973 ms | Yes |
| sparse40.txt | TIMEOUT at 300010.793 ms | 4.245 ms | Not compared |
| disconnected40.txt | 39915.321 ms | 1.312 ms | Yes |
| dense40.txt | TIMEOUT at 300011.089 ms | 5.017 ms | Not compared |

### Building-count benchmarks

Actual measurements collected locally for the building-count benchmarks,
including the fixed 12-building requirements benchmark:

| Dataset | Buildings | Brute Force | Floyd-Warshall | Objective value | Match |
|---|---:|---:|---:|---:|---|
| benchmark5.txt | 5 | 4.065 ms | 0.721 ms | 772 | Yes |
| benchmark10.txt | 10 | 4.753 ms | 0.980 ms | 6663 | Yes |
| benchmark12.txt | 12 | 62.797 ms | 4.095 ms | 2521 | Yes |
| benchmark15.txt | 15 | 18.631 ms | 0.964 ms | 23307 | Yes |
| benchmark20.txt | 20 | 108.937 ms | 0.903 ms | 54368 | Yes |
| benchmark25.txt | 25 | 1646.266 ms | 0.867 ms | 111364 | Yes |
| benchmark30.txt | 30 | 29500.857 ms | 0.896 ms | 193159 | Yes |
| benchmark35.txt | 35 | TIMEOUT at 300009.280 ms | 2.110 ms | 305046 | Not compared |
| benchmark40.txt | 40 | TIMEOUT at 300013.045 ms | 3.003 ms | 458854 | Not compared |
