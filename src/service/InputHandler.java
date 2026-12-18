package service;

import model.Graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class InputHandler {

    private static final long INF = Long.MAX_VALUE / 4;

    public static Graph readGraph(String filePath) throws IOException {
        String content;
        try {
            content = Files.readString(Path.of(filePath)).trim();
        } catch (NoSuchFileException e) {
            throw new IllegalArgumentException("Input file does not exist: " + filePath);
        }

        if (content.isEmpty()) {
            throw new IllegalArgumentException("Input file is empty.");
        }

        String[] data = content.split("\\s+");

        int index = 0;

        int n;
        int m;
        if (data.length < 2) {
            throw new IllegalArgumentException("Missing vertex or edge count.");
        }
        try {
            n = Integer.parseInt(data[index++]);
            m = Integer.parseInt(data[index++]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Vertex and edge counts must be integers.");
        }

        if (n <= 0) {
            throw new IllegalArgumentException("Number of vertices must be positive.");
        }

        if (m < 0) {
            throw new IllegalArgumentException("Number of edges cannot be negative.");
        }

        if (data.length != 2 + 3 * m) {
            throw new IllegalArgumentException("Invalid number of input values.");
        }

        long[][] matrix = new long[n][n];

        // Initialize the matrix
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matrix[i][j] = (i == j) ? 0 : INF;
            }
        }

        // Read edges
        for (int i = 0; i < m; i++) {

            int u;
            int v;
            long weight;
            try {
                u = Integer.parseInt(data[index++]);
                v = Integer.parseInt(data[index++]);
                weight = Long.parseLong(data[index++]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Edge values must be integers.");
            }

            if (u < 0 || u >= n || v < 0 || v >= n) {
                throw new IllegalArgumentException("Invalid vertex ID.");
            }

            if (weight < 0 || weight >= INF) {
                throw new IllegalArgumentException("Invalid edge weight.");
            }

            if (u == v) {
                continue;
            }

            // Keep the minimum weight for duplicate edges
            matrix[u][v] = Math.min(matrix[u][v], weight);
        }

        return new Graph(matrix);
    }
}
