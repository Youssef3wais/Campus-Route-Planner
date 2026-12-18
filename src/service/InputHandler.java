package service;

import model.Graph;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class InputHandler {

    public static final int INF = 1_000_000_000;

    public static Graph readGraph(String filePath) throws IOException {

        String content = Files.readString(Path.of(filePath)).trim();

        if (content.isEmpty()) {
            throw new IllegalArgumentException("Input file is empty.");
        }

        String[] data = content.split("\\s+");

        int index = 0;

        int n = Integer.parseInt(data[index++]);
        int m = Integer.parseInt(data[index++]);

        if (n <= 0) {
            throw new IllegalArgumentException("Number of vertices must be positive.");
        }

        if (m < 0) {
            throw new IllegalArgumentException("Number of edges cannot be negative.");
        }

        if (data.length != 2 + 3 * m) {
            throw new IllegalArgumentException("Invalid number of input values.");
        }

        int[][] matrix = new int[n][n];

        // Initialize the matrix
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matrix[i][j] = (i == j) ? 0 : INF;
            }
        }

        // Read edges
        for (int i = 0; i < m; i++) {

            int u = Integer.parseInt(data[index++]);
            int v = Integer.parseInt(data[index++]);
            int weight = Integer.parseInt(data[index++]);

            if (u < 0 || u >= n || v < 0 || v >= n) {
                throw new IllegalArgumentException("Invalid vertex ID.");
            }

            if (weight < 0 || weight >= INF) {
                throw new IllegalArgumentException("Invalid edge weight.");
            }

            // Keep the minimum weight for duplicate edges
            matrix[u][v] = Math.min(matrix[u][v], weight);
        }

        return new Graph(matrix);
    }
}
