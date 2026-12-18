import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BenchmarkGenerator {

    private static final int[][] FIXED_EDGES = {
            {0, 1, 4}, {0, 2, 7}, {1, 2, 2}, {1, 3, 5},
            {2, 3, 1}, {2, 4, 6}, {3, 4, 3}, {3, 5, 7},
            {4, 5, 2}, {4, 6, 4}, {5, 6, 1}, {5, 7, 5},
            {6, 7, 2}, {6, 8, 8}, {7, 8, 1}, {7, 9, 6},
            {8, 9, 2}, {8, 10, 5}, {9, 10, 1}, {9, 11, 8},
            {10, 11, 3}
    };

    public static void main(String[] args) throws IOException {
        Path output = args.length == 0
                ? Path.of("input", "benchmarks")
                : Path.of(args[0]);
        Files.createDirectories(output);
        writeGraph(output.resolve("benchmark12.txt"), 12, FIXED_EDGES);

        int[] sizes = {20, 40, 80};
        int[] seeds = {42, 43, 44};
        for (int size : sizes) {
            for (int seed : seeds) {
                writeGenerated(output, "sparse", size, seed, false, 4 * size);
                writeGenerated(output, "dense", size, seed, false,
                        size * (size - 1) / 4);
                writeGenerated(output, "disconnected", size, seed, true,
                        4 * size);
            }
        }
        System.out.println("Benchmark inputs written to " + output.toAbsolutePath());
    }

    private static void writeGenerated(Path output, String type, int size,
                                       int seed, boolean disconnected,
                                       int edgeCount) throws IOException {
        Random random = new Random(seed);
        int split = size / 2;
        List<int[]> possible = new ArrayList<>();
        for (int from = 0; from < size; from++) {
            for (int to = 0; to < size; to++) {
                boolean sameComponent = (from < split) == (to < split);
                if (from != to && (!disconnected || sameComponent)) {
                    possible.add(new int[]{from, to});
                }
            }
        }
        Collections.shuffle(possible, random);

        int[][] edges = new int[edgeCount][3];
        for (int i = 0; i < edgeCount; i++) {
            edges[i][0] = possible.get(i)[0];
            edges[i][1] = possible.get(i)[1];
            edges[i][2] = random.nextInt(30) + 1;
        }
        writeGraph(output.resolve(type + "-v" + size + "-seed" + seed + ".txt"),
                size, edges);
    }

    private static void writeGraph(Path file, int vertices, int[][] edges)
            throws IOException {
        StringBuilder content = new StringBuilder()
                .append(vertices).append(' ').append(edges.length).append('\n');
        for (int[] edge : edges) {
            content.append(edge[0]).append(' ')
                    .append(edge[1]).append(' ')
                    .append(edge[2]).append('\n');
        }
        Files.writeString(file, content);
    }
}
