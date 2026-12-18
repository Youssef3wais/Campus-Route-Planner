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

The official benchmark remains a separate input with 12 vertices and 20
directed edges: `input/benchmarks/benchmark12.txt`. The nine experimental
datasets are provided as static `.txt` files; the project does not generate
them automatically.

Sparse graphs have relatively few edges (about `4V`). Dense graphs have about
25% of all possible directed edges without self-loops. Disconnected graphs
contain two separate vertex groups with edges only within each group.

| Graph type | Vertices | Edges | File |
|---|---:|---:|---|
| Sparse | 20 | 80 | `input/benchmarks/sparse20.txt` |
| Sparse | 40 | 160 | `input/benchmarks/sparse40.txt` |
| Sparse | 80 | 320 | `input/benchmarks/sparse80.txt` |
| Dense | 20 | 95 | `input/benchmarks/dense20.txt` |
| Dense | 40 | 390 | `input/benchmarks/dense40.txt` |
| Dense | 80 | 1580 | `input/benchmarks/dense80.txt` |
| Disconnected | 20 | 80 | `input/benchmarks/disconnected20.txt` |
| Disconnected | 40 | 160 | `input/benchmarks/disconnected40.txt` |
| Disconnected | 80 | 320 | `input/benchmarks/disconnected80.txt` |

Benchmark edge weights range from 1 through 100. All files use the input
format described above.

## Experimental results

Each algorithm has a five-minute timeout. Timed-out runs are labeled `TIMEOUT`
and do not produce a result for comparison.

### Official and edge cases

Measured in the local environment:

| Input | Brute Force | Floyd-Warshall | Match |
|---|---:|---:|---|
| benchmark12.txt | 5.307 ms | 0.936 ms | Yes |
| zero-weight.txt | 3.563 ms | 0.596 ms | Yes |
| equal-paths.txt | 3.864 ms | 0.718 ms | Yes |
| disconnected.txt | 3.950 ms | 0.757 ms | Yes |
| self-path.txt | 3.950 ms | 0.708 ms | Yes |
| duplicate-edges.txt | 3.888 ms | 0.707 ms | Yes |

The official graph produced objective value `559`. Edge-case objective values
were `10`, `12`, `3`, `5`, and `14`, respectively. The equal-cost case had
matching minimum distances; disconnected paths were unreachable; self-pairs had
distance zero; and duplicate edges retained the minimum weight.

### Experimental benchmarks

Actual measurements collected locally:

| Dataset | Brute Force | Floyd-Warshall | Match |
|---|---:|---:|---|
| sparse20.txt | 7034.240 ms | 1.637 ms | Yes |
| dense20.txt | 64710.492 ms | 1.230 ms | Yes |
| disconnected20.txt | 34.344 ms | 0.973 ms | Yes |
| sparse40.txt | TIMEOUT at 300010.793 ms | 4.245 ms | Not compared |
| disconnected40.txt | 39915.321 ms | 1.312 ms | Yes |
| dense40.txt | not executed | not executed | not available |
| sparse80.txt | not executed | not executed | not available |
| dense80.txt | not executed | not executed | not available |
| disconnected80.txt | not executed | not executed | not available |
