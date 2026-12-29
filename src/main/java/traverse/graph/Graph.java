package java.traverse.graph;

public class Graph {
    private final CsrGraph forward;
    private final CsrGraph reverse;

    private final double[] latitudes;
    private final double[] longitudes;

    public Graph(CsrGraph forward, CsrGraph reverse, double[] latitudes, double[] longitudes) {
        this.forward = forward;
        this.reverse = reverse;
        this.latitudes = latitudes;
        this.longitudes = longitudes;
    }

    public CsrGraph forward() {
        return forward;
    }

    public CsrGraph reverse() {
        return reverse;
    }

    public int vertexCount() {
        return forward.vertexCount();
    }

    public int edgeCount() {
        return forward.edgeCount();
    }

    public double latitude(int vertex) {
        return latitudes[vertex];
    }

    public double longitude(int vertex) {
        return longitudes[vertex];
    }
}
