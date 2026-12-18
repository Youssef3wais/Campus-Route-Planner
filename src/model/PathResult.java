package model;
import java.util.List;

public class PathResult {

    private final int distance;
    private final List<Integer> path;

    public PathResult(int distance, List<Integer> path) {
        this.distance = distance;
        this.path = path;
    }

    public int getDistance() {
        return distance;
    }

    public List<Integer> getPath() {
        return path;
    }
}
