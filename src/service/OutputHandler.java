
package service;

import model.AlgorithmResult;
import model.PathResult;

public class OutputHandler {

    private static final long INF = Long.MAX_VALUE / 4;

    public static void printHeader(String inputFile, int vertices) {
        System.out.println("CAMPUS ROUTE PLANNER");
        System.out.println("--------------------");
        System.out.println("Input: " + inputFile + " | Buildings: " + vertices);
    }

    public static void printBruteForceResults(PathResult[][] results) {

        System.out.println("\nBRUTE FORCE");
        long[][] distances = new long[results.length][results.length];
        for (int i = 0; i < results.length; i++) {
            for (int j = 0; j < results.length; j++) {
                distances[i][j] = results[i][j].getDistance();
            }
        }
        System.out.println("Shortest distance matrix:");
        printDistanceMatrix(distances);
        printObjectiveValue(distances);
        printPathTableHeader();
        for (int i = 0; i < results.length; i++) {
            for (int j = 0; j < results.length; j++) {
                PathResult result = results[i][j];
                printPathRow(i, j, result.getDistance(), result.getPath());
            }
        }
    }

    public static void printFloydResults(AlgorithmResult results) {

        long[][] distances = results.getDistanceMatrix();

        System.out.println("\nFLOYD-WARSHALL");
        System.out.println("Shortest distance matrix:");
        printDistanceMatrix(distances);
        printObjectiveValue(distances);
        printPathTableHeader();
        for (int i = 0; i < distances.length; i++) {
            for (int j = 0; j < distances.length; j++) {
                printPathRow(i, j, distances[i][j], results.getPath(i, j));
            }
        }
    }

    private static void printDistanceMatrix(long[][] matrix) {
        System.out.print("       ");
        for (int j = 0; j < matrix.length; j++) {
            System.out.printf("%8d", j);
        }
        System.out.println();
        for (int i = 0; i < matrix.length; i++) {
            System.out.printf("%5d  ", i);
            for (long value : matrix[i]) {
                System.out.printf("%8s", formatDistance(value));
            }
            System.out.println();
        }
    }

    public static void printComparison(boolean equal) {
        System.out.println("\nDISTANCE CHECK: "
                + (equal ? "MATCH" : "MISMATCH"));
    }

    private static String formatDistance(long distance) {
        return distance >= INF ? "INF" : String.valueOf(distance);
    }

    private static String formatPath(java.util.List<Integer> path) {
        if (path.isEmpty()) {
            return "unreachable";
        }
        StringBuilder text = new StringBuilder();
        for (int vertex : path) {
            if (text.length() > 0) {
                text.append(" -> ");
            }
            text.append(vertex);
        }
        return text.toString();
    }

    private static void printPathTableHeader() {
        System.out.printf("%n%-6s %-6s %-10s %s%n", "From", "To", "Distance", "Path");
        System.out.println("----------------------------------------------");
    }

    private static void printPathRow(int from, int to, long distance,
                                     java.util.List<Integer> path) {
        System.out.printf("%-6d %-6d %-10s %s%n",
                from, to, formatDistance(distance), formatPath(path));
    }

    private static void printObjectiveValue(long[][] distances) {
        long objective = 0;
        for (int i = 0; i < distances.length; i++) {
            for (int j = 0; j < distances.length; j++) {
                if (i != j && distances[i][j] < INF) {
                    if (objective > Long.MAX_VALUE - distances[i][j]) {
                        objective = Long.MAX_VALUE;
                    } else {
                        objective += distances[i][j];
                    }
                }
            }
        }
        System.out.println("Objective value (finite non-self distances): " + objective);
    }
}
