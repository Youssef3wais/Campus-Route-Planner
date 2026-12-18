package model;
import java.util.List;

public class PathResult {

    private final long distance;
    private final List<Integer> path;

    public PathResult(long distance, List<Integer> path) {
        this.distance = distance;
        this.path = path;
    }

    public long getDistance() {
        return distance;
    }

    public List<Integer> getPath() {
        return path;
    }
}
