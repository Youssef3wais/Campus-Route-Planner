# Campus Route Planner

Find shortest routes in a directed, weighted graph using exactly two algorithms:
Brute Force and Floyd-Warshall.

## Input format

Each `.txt` file contains `V E`, then `E` lines of `from to weight`. Vertex IDs
are zero-based; edges are directed; weights must be nonnegative integers. Duplicate
edges keep their minimum weight. Example (`input/sample.txt`):

```text
4 5
0 1 2
0 2 5
1 2 1
1 3 6
2 3 2
```

## Compile and run (PowerShell, from the project folder)

```powershell
javac -d bin (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName)
java -cp bin App input\sample.txt
java -cp bin BenchmarkGenerator
```

Omit the input argument to `App` to use `input/sample.txt`. The generator writes
the fixed 12-building graph and 27 seeded graphs to `input/benchmarks`. Run each
graph with `java -cp bin App input\benchmarks\sparse-v20-seed42.txt`, replacing
the example filename as needed.

Each algorithm has a five-minute limit. The report includes elapsed time and
heap used before and after the run (these are snapshots, not peak memory).
The objective value is the sum of finite shortest-path distances for distinct
ordered vertex pairs; unreachable pairs and self-pairs are excluded.

## Console output

The program starts with the input filename and building count. For each completed
algorithm, it prints a labeled shortest-distance matrix, the objective value, and
a route table with `From`, `To`, `Distance`, and `Path` columns. Paths use arrows
(for example, `0 -> 1 -> 3`); unreachable routes are labeled `unreachable`.
After both results, it reports whether their distance matrices match, followed
by a compact performance table with status, elapsed time, and heap snapshots.
Timed-out algorithms are reported as `TIMEOUT`.

## Algorithms

**Brute Force:** For each ordered pair, depth-first search enumerates simple paths
and keeps the least-cost route. With nonnegative weights, a shortest route can
always be chosen simple. Self-routes have cost zero.

```text
for each source u, destination v:
    DFS all paths from u to v without revisiting vertices
    retain the path with minimum total weight
```

Its worst-case running time is factorial/exponential in `V` because it enumerates
simple paths; result storage is `O(V^2)` plus path data.

**Floyd-Warshall:** Let `D(k,i,j)` be the shortest distance from `i` to `j` whose
internal vertices are among `0..k`.

```text
D(-1,i,j) = weight(i,j)
D(k,i,j) = min(D(k-1,i,j), D(k-1,i,k) + D(k-1,k,j))
```

The implementation processes `k` outermost and stores the first next hop for
path reconstruction. It runs in `O(V^3)` time and uses `O(V^2)` space.

For the sample route `0 -> 3`, the initial cost is infinity. Considering vertex
1 gives cost `2 + 6 = 8`; considering vertex 2 then improves it to
`(2 + 1) + 2 = 5`, reconstructed as `[0, 1, 2, 3]`.

## Comparison

| Algorithm | Main rule | Time | Space | Optimality |
|---|---|---:|---:|---|
| Brute Force | Enumerate simple paths per pair | Factorial/exponential worst case | `O(V^2)` results, plus paths | Examines every simple route |
| Floyd-Warshall | Allow one more intermediate vertex per stage | `O(V^3)` | `O(V^2)` | Recurrence considers every possible intermediate |

The chart shows Floyd-Warshall's number of core triple-loop iterations; it is
theoretical, not measured wall-clock time. Per-run timings and heap snapshots
are printed by the program for each input graph.

```mermaid
xychart-beta
    x-axis "Vertices" [20, 40, 80]
    y-axis "Floyd-Warshall iterations" 0 --> 512000
    bar [8000, 64000, 512000]
```

## Benchmarks

`BenchmarkGenerator` uses seeds `42`, `43`, and `44` for each graph type and size:

| Type | Vertices | Edges |
|---|---|---|
| Fixed benchmark | 12 | 21 |
| Sparse | 20, 40, 80 | `4V` |
| Dense | 20, 40, 80 | `floor(25% × V × (V-1))` |
| Disconnected | 20, 40, 80 | `4V`, split into two components |

Run both algorithms on the same generated input with the command above. Brute
Force may hit the five-minute limit on larger or denser graphs; the timeout is
reported rather than allowing an unbounded run.

One local run of `benchmark12.txt` completed with matching distances and
objective value `522`:

| Algorithm | Time (ms) |
|---|---:|
| Brute Force | 8.5241 |
| Floyd-Warshall | 0.9530 |

Timings vary by machine and JVM; the application prints fresh measurements on
each run.
