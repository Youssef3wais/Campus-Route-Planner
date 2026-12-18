package model;

import java.util.ArrayList;
import java.util.List;

public class AlgorithmResult {

    private final int[][] distanceMatrix;
    //ex: to travel from (0, 3), we store 1 in nextMatrix[0][3]. This means: to travel from 0 to 3, the next vertex is 1.
    private final int[][] nextMatrix;

    public AlgorithmResult(int[][] distanceMatrix, int[][] nextMatrix) {
        this.distanceMatrix = distanceMatrix;
        this.nextMatrix = nextMatrix;
    }

    public int[][] getDistanceMatrix() {
        return distanceMatrix;
    }

    public int[][] getNextMatrix() {
        return nextMatrix;
    }

    // Reconstruct the shortest path between two vertices
    public List<Integer> getPath(int source, int destination) {

        List<Integer> path = new ArrayList<>();

        if (nextMatrix[source][destination] == -1) {
            return path;
        }

        path.add(source);

        int current = source;
        int steps = 0;

        while (current != destination) {

            current = nextMatrix[current][destination];
            path.add(current);

            // Prevent infinite loops if the next matrix is invalid
            if (++steps > nextMatrix.length) {
                throw new IllegalStateException("Invalid path reconstruction.");
            }
        }

        return path;
    }
}
