import model.Graph;
import service.InputHandler;

public class App {

    public static void main(String[] args) throws Exception {

        Graph graph = InputHandler.readGraph("input/sample.txt");

        int[][] matrix = graph.getWeightMatrix();

        System.out.println("Number of buildings: "
                + graph.getNumberOfVertices());

        System.out.println("Weight Matrix:");

        for (int[] row : matrix) {
            for (int value : row) {
                if (value == InputHandler.INF) {
                    System.out.print("INF\t");
                } else {
                    System.out.print(value + "\t");
                }
            }
            System.out.println();
        }
    }
}