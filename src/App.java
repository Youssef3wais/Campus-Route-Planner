import algorithms.BruteForceAlgorithm;
import algorithms.FloydAlgorithm;
import model.AlgorithmResult;
import model.Graph;
import model.PathResult;
import service.AlgorithmComparator;
import service.InputHandler;
import service.OutputHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class App {

    private static final long TIMEOUT_MINUTES = 5;

    public static void main(String[] args) {
        String inputFile;
        try (Scanner scanner = new Scanner(System.in)) {
            inputFile = args.length > 0 ? args[0] : selectInputFile(scanner);
        } catch (IOException e) {
            System.err.println("Unable to list input files: " + e.getMessage());
            return;
        }

        if (inputFile == null) {
            return;
        }

        Graph graph;
        try {
            graph = InputHandler.readGraph(inputFile);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Unable to read input file: " + e.getMessage());
            return;
        }

        OutputHandler.printHeader(inputFile, graph.getNumberOfVertices());

        RunResult<PathResult[][]> bruteRun = run(
                () -> BruteForceAlgorithm.bruteForce(graph)
        );
        RunResult<AlgorithmResult> floydRun = run(
                () -> FloydAlgorithm.floyd(graph)
        );

        if (bruteRun.result != null) {
            OutputHandler.printBruteForceResults(bruteRun.result);
        }
        if (floydRun.result != null) {
            OutputHandler.printFloydResults(floydRun.result);
        }
        if (bruteRun.result != null && floydRun.result != null) {
            OutputHandler.printComparison(AlgorithmComparator.areResultsEqual(
                    bruteRun.result, floydRun.result
            ));
        }

        System.out.println("\nPERFORMANCE");
        System.out.printf("%-18s %-12s %12s%n",
                "Algorithm", "Status", "Time (ms)");
        System.out.println("---------------------------------------------");
        printPerformance("Brute Force", bruteRun);
        printPerformance("Floyd-Warshall", floydRun);
    }

    private static String selectInputFile(Scanner scanner) throws IOException {
        Path inputDirectory = Path.of("input");

        while (true) {
            System.out.println("================================");
            System.out.println("      CAMPUS ROUTE PLANNER");
            System.out.println("================================");
            System.out.println("\nSelect input method:\n");
            System.out.println("1. Choose an existing input file");
            System.out.println("2. Enter a custom file path");
            System.out.print("\nEnter your choice: ");

            if (!scanner.hasNextLine()) {
                return null;
            }

            String choice = scanner.nextLine().trim();
            if ("1".equals(choice)) {
                List<Path> inputFiles = findInputFiles(inputDirectory);
                if (inputFiles.isEmpty()) {
                    System.out.println("No .txt files found under input/.");
                    continue;
                }

                System.out.println("\nAvailable input files:\n");
                for (int i = 0; i < inputFiles.size(); i++) {
                    System.out.printf("%d. %s%n", i + 1,
                            displayInputPath(inputDirectory, inputFiles.get(i)));
                }

                while (true) {
                    System.out.print("\nChoose a file number: ");
                    if (!scanner.hasNextLine()) {
                        return null;
                    }

                    String selection = scanner.nextLine().trim();
                    try {
                        int fileNumber = Integer.parseInt(selection);
                        if (fileNumber >= 1 && fileNumber <= inputFiles.size()) {
                            return inputFiles.get(fileNumber - 1).toString();
                        }
                    } catch (NumberFormatException e) {
                        // Report the same selection error as out-of-range numbers.
                    }
                    System.out.printf("Invalid file number. Choose a number from 1 to %d.%n",
                            inputFiles.size());
                }
            }

            if ("2".equals(choice)) {
                while (true) {
                    System.out.print("Enter the path of your input file: ");
                    if (!scanner.hasNextLine()) {
                        return null;
                    }

                    String customPath = scanner.nextLine().trim();
                    try {
                        return validateCustomPath(customPath).toString();
                    } catch (IOException | IllegalArgumentException | SecurityException e) {
                        System.out.println("Invalid input file: " + e.getMessage());
                    }
                }
            }

            System.out.println("Invalid choice. Enter 1 or 2.\n");
        }
    }

    private static List<Path> findInputFiles(Path inputDirectory) throws IOException {
        if (!Files.isDirectory(inputDirectory)) {
            return List.of();
        }

        try (Stream<Path> paths = Files.walk(inputDirectory)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString()
                            .toLowerCase(Locale.ROOT).endsWith(".txt"))
                    .sorted(Comparator.comparing(
                            path -> displayInputPath(inputDirectory, path)))
                    .collect(Collectors.toList());
        }
    }

    private static String displayInputPath(Path inputDirectory, Path file) {
        String relativePath = inputDirectory.relativize(file).toString()
                .replace('\\', '/');
        return inputDirectory.toString().replace('\\', '/') + "/" + relativePath;
    }

    private static Path validateCustomPath(String inputPath) throws IOException {
        if (inputPath.isEmpty()) {
            throw new IllegalArgumentException("File path cannot be empty.");
        }

        Path path = Path.of(inputPath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("File does not exist: " + inputPath);
        }
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Path is not a regular file: " + inputPath);
        }
        if (!path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            throw new IllegalArgumentException("Input file must have a .txt extension.");
        }

        try (InputStream input = Files.newInputStream(path)) {
            input.read();
        }
        return path;
    }

    private static <T> RunResult<T> run(Callable<T> task) {
        long start = System.nanoTime();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<T> future = executor.submit(task);

        try {
            T result = future.get(TIMEOUT_MINUTES, TimeUnit.MINUTES);
            return new RunResult<>(result, elapsedMillis(start), false);
        } catch (TimeoutException e) {
            future.cancel(true);
            return new RunResult<>(null, elapsedMillis(start), true);
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new CancellationException("Algorithm run was interrupted.");
        } catch (ExecutionException e) {
            throw new IllegalStateException("Algorithm run failed.", e.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    private static double elapsedMillis(long start) {
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    private static void printPerformance(String name, RunResult<?> run) {
        System.out.printf("%-18s %-12s %12.3f%n",
                name, run.timedOut ? "TIMEOUT" : "completed", run.milliseconds);
    }

    private static final class RunResult<T> {
        private final T result;
        private final double milliseconds;
        private final boolean timedOut;

        private RunResult(T result, double milliseconds, boolean timedOut) {
            this.result = result;
            this.milliseconds = milliseconds;
            this.timedOut = timedOut;
        }
    }
}
