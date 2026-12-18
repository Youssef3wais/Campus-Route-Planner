
package service;

import model.AlgorithmResult;
import model.PathResult;

public class AlgorithmComparator {

    public static boolean areResultsEqual(
            PathResult[][] bruteResults,
            AlgorithmResult floydResults
    ) {

        long[][] floydDistances = floydResults.getDistanceMatrix();

        if (bruteResults.length != floydDistances.length) {
            return false;
        }

        for (int i = 0; i < bruteResults.length; i++) {
            for (int j = 0; j < bruteResults.length; j++) {

                if (bruteResults[i][j].getDistance() != floydDistances[i][j]) {
                    return false;
                }
            }
        }

        return true;
    }
}
