package java.traverse.graph;

public class CsrGraph {
    private  final int[] offsets;
    private final int[] targets;
    private final int[] weights;

    public CsrGraph(int[] offsets, int[] targets, int[] weights) {
        this.offsets = offsets;
        this.targets = targets;
        this.weights = weights;
    }

    public int vertexCount() {
        return offsets.length - 1;
    }

    public int edgeCount() {
        return targets.length;
    }

    public int edgeStart(int vertex) {
        return offsets[vertex];
    }

    public int edgeEnd(int vertex) {
        return offsets[vertex + 1];
    }

    public int outDegree(int vertex) {
        return edgeEnd(vertex) - edgeStart(vertex);
    }

    public int target(int edge) {
        return targets[edge];
    }

    public int weightDm(int edge) {
        return weights[edge];
    }
}
