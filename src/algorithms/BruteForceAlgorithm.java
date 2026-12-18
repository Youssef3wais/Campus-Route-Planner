package algorithms;

import model.Graph;
import model.PathResult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;

public class BruteForceAlgorithm {

    private static final long INF = Long.MAX_VALUE / 4;

    public static PathResult[][] bruteForce(Graph graph) {

        int n = graph.getNumberOfVertices();
        long[][] matrix = graph.getWeightMatrix();

        PathResult[][] results = new PathResult[n][n];

        // Check every source and destination pair
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {

                results[i][j] = findShortestPath(i, j, matrix);
            }
        }

        return results;
    }

    private static PathResult findShortestPath(int source, int destination, long[][] matrix) {

        boolean[] visited = new boolean[matrix.length];
        List<Integer> currentPath = new ArrayList<>();

        currentPath.add(source);
        visited[source] = true;           //protect us against cycles

        return explorePaths(source, destination, 0, matrix, visited, currentPath);
    }

    private static PathResult explorePaths(
            int current,
            int destination,
            long currentCost,
            long[][] matrix,
            boolean[] visited,
            List<Integer> currentPath
    ) {
        if (Thread.currentThread().isInterrupted()) {
            throw new CancellationException("Brute Force run timed out.");
        }

        // Destination reached
        if (current == destination) {
            return new PathResult(currentCost, new ArrayList<>(currentPath));
        }

        long minDistance = INF;
        List<Integer> shortestPath = new ArrayList<>();

        // Try every possible next vertex
        for (int next = 0; next < matrix.length; next++) {

            //if vertix is infinity or already checked you dont need to check it =.
            if (matrix[current][next] == INF || visited[next]) {
                continue;
            }

            long newCost = addDistance(currentCost, matrix[current][next]);

            //means if it still infinity -> skip
            if (newCost >= INF) {
                continue;
            }

            visited[next] = true;
            currentPath.add(next);

            PathResult result = explorePaths(
                    next,
                    destination,
                    newCost,
                    matrix,
                    visited,
                    currentPath
            );

            // Keep the cheapest path
            if (result.getDistance() < minDistance) {
                minDistance = result.getDistance();
                shortestPath = result.getPath();
            }

            // remove current node to explore the other neighbors
            currentPath.remove(currentPath.size() - 1);
            visited[next] = false;
        }

        return new PathResult(minDistance, shortestPath);
    }

    private static long addDistance(long first, long second) {
        if (first >= INF || second >= INF) {
            return INF;
        }
        if (first > INF - second) {
            return INF;
        }
        return first + second;
    }
}
