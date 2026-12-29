package java.traverse.graph;

import java.util.Arrays;
import java.util.Objects;

public class GraphBuilder {
    private final double[] latitudes;
    private final double[] longitudes;
    private int vertexCount;

    private int[] from;
    private int[] to;
    private int[] weights;
    private int edgeCount;
    private boolean built;

    public GraphBuilder(int expectedVertices) {
        if (expectedVertices < 0 || expectedVertices == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid vertex count");
        }
        latitudes = new double[expectedVertices];
        longitudes = new double[expectedVertices];
    }

    public void addVertex(double latitude, double longitude) {
        if (vertexCount == latitudes.length) {
            throw new IllegalStateException("All vertices have already been added");
        }
        latitudes[vertexCount] = latitude;
        longitudes[vertexCount] = longitude;
        vertexCount++;
    }

    public void beginEdges(int expectedEdges) {
        if (built || from != null || vertexCount != latitudes.length) {
            throw new IllegalStateException("Call beginEdges once after adding all vertices");
        }
        if (expectedEdges < 0) {
            throw new IllegalArgumentException("Negative edge count");
        }
        from = new int[expectedEdges];
        to = new int[expectedEdges];
        weights = new int[expectedEdges];
    }

    public void addEdge(int source, int target, int weightDm) {
        if (from == null || edgeCount == from.length) {
            throw new IllegalStateException("No available edge slots");
        }
        Objects.checkIndex(source, vertexCount);
        Objects.checkIndex(target, vertexCount);
        if (weightDm < 0) {
            throw new IllegalArgumentException("Negative road length");
        }
        from[edgeCount] = source;
        to[edgeCount] = target;
        weights[edgeCount] = weightDm;
        edgeCount++;
    }

    public Graph build() {
        if (from == null || edgeCount != from.length) {
            throw new IllegalStateException("Expected a complete, unused edge list");
        }

        CsrGraph forward = buildCsr(from, to);
        CsrGraph reverse = buildCsr(to, from);

        from = null;
        to = null;
        weights = null;
        built = true;
        return new Graph(forward, reverse, latitudes, longitudes);
    }

    private CsrGraph buildCsr(int[] sources, int[] destinations) {
        int[] offsets = new int[vertexCount + 1];

        for (int source : sources) {
            offsets[source + 1]++;
        }

        for (int u = 0; u < vertexCount; u++) {
            offsets[u + 1] += offsets[u];
        }

        int[] next = Arrays.copyOf(offsets, vertexCount);
        int[] targets = new int[edgeCount];
        int[] lengths = new int[edgeCount];
        for (int i = 0; i < edgeCount; i++) {
            int slot = next[sources[i]]++;
            targets[slot] = destinations[i];
            lengths[slot] = weights[i];
        }
        return new CsrGraph(offsets, targets, lengths);
    }

}
