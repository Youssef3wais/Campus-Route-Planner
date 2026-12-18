package model;

public class Graph {

    private final int[][] weightMatrix;

    public Graph(int[][] weightMatrix) {
        this.weightMatrix = weightMatrix;
    }

    public int getNumberOfVertices() {
        return weightMatrix.length;
    }

    public int[][] getWeightMatrix() {
        return weightMatrix;
    }
}
