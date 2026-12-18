package algorithms;

import model.AlgorithmResult;
import model.Graph;

import java.util.concurrent.CancellationException;

public class FloydAlgorithm {

    private static final long INF = Long.MAX_VALUE / 4;

    public static AlgorithmResult floyd(Graph graph) {

        long[][] weightMatrix = graph.getWeightMatrix();
        int n = graph.getNumberOfVertices();

        long[][] dist = new long[n][n];
        int[][] next = new int[n][n];

        // Initialize distance and next matrices
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = weightMatrix[i][j];

                //next matrix intiallization if not infinity is to remain where you are 
                //if we want to travel from biulding 2 to building 2 simply it is stary at 2
                if (i == j || weightMatrix[i][j] != INF) {  
                    next[i][j] = j;
                } else {
                    next[i][j] = -1;
                }
            }
        }

        // Floyd-Warshall algorithm
        for (int k = 0; k < n; k++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new CancellationException("Floyd-Warshall run timed out.");
            }
            for (int i = 0; i < n; i++) {

                //if there is no path from i -> k skip.
                if (dist[i][k] == INF) continue;        //handeles an edge case -> to skip adding to infinity values

                for (int j = 0; j < n; j++) {

                    //if there is no path from k -> j skip.
                    if (dist[k][j] == INF) continue;        //handeles the same edge case

                    long newDistance = addDistance(dist[i][k], dist[k][j]);


                    //dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
                    //but here we use this to update next matrix
                    if (newDistance < dist[i][j]) {
                        dist[i][j] = newDistance;

                        // First step from i towards j
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        return new AlgorithmResult(dist, next);
    }

    //handle infinity addition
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
