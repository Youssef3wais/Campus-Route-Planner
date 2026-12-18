package model;

public class Graph {

    private final long[][] weightMatrix;

    public Graph(long[][] weightMatrix) {
        this.weightMatrix = weightMatrix;
    }

    public int getNumberOfVertices() {
        return weightMatrix.length;
    }

    public long[][] getWeightMatrix() {
        return weightMatrix;
    }
}
