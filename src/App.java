import algorithms.BruteForceAlgorithm;
import algorithms.FloydAlgorithm;
import model.AlgorithmResult;
import model.Graph;
import model.PathResult;
import service.AlgorithmComparator;
import service.InputHandler;
import service.OutputHandler;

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

    public static void main(String[] args) throws Exception {

        String inputFile = args.length > 0  
                ? args[0]
                : "input/sample.txt";

        Graph graph = InputHandler.readGraph(inputFile);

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
