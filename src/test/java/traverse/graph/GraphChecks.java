package java.traverse.graph;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.StringTokenizer;

public final class GraphChecks {
    public static void main(String[] args) throws IOException {
        checkSample();
        checkUnsortedEdges();
        checkEmptyEdges();
        for (String file : args) {
            checkMap(Path.of(file));
        }
        System.out.println("All graph checks passed.");
    }

    private static void checkSample() {
        GraphBuilder builder = new GraphBuilder(4);
        builder.addVertex(36.4630044, 52.8572068);
        builder.addVertex(36.4633183, 52.8565292);
        builder.addVertex(36.4626213, 52.8569462);
        builder.addVertex(36.4629599, 52.8562378);
        builder.beginEdges(4);
        builder.addEdge(0, 1, 700);
        builder.addEdge(0, 2, 485);
        builder.addEdge(1, 3, 476);
        builder.addEdge(2, 3, 738);
        Graph graph = builder.build();

        check(graph.latitude(1) == 36.4633183 && graph.longitude(1) == 52.8565292);
        checkCsr(graph.forward(), new int[]{0, 2, 3, 4, 4},
                new int[]{1, 2, 3, 3}, new int[]{700, 485, 476, 738});
        checkCsr(graph.reverse(), new int[]{0, 0, 1, 2, 4},
                new int[]{0, 0, 1, 2}, new int[]{700, 485, 476, 738});
    }

    private static void checkUnsortedEdges() {
        GraphBuilder builder = new GraphBuilder(4);
        for (int i = 0; i < 4; i++) {
            builder.addVertex(0, 0);
        }
        builder.beginEdges(4);
        builder.addEdge(2, 1, 40);
        builder.addEdge(0, 2, 0);
        builder.addEdge(2, 1, 15);
        builder.addEdge(0, 0, 9);
        Graph graph = builder.build();
        checkCsr(graph.forward(), new int[]{0, 2, 2, 4, 4},
                new int[]{2, 0, 1, 1}, new int[]{0, 9, 40, 15});
        checkCsr(graph.reverse(), new int[]{0, 1, 3, 4, 4},
                new int[]{0, 2, 2, 0}, new int[]{9, 40, 15, 0});
    }

    private static void checkEmptyEdges() {
        GraphBuilder builder = new GraphBuilder(1);
        builder.addVertex(0, 0);
        builder.beginEdges(0);
        Graph graph = builder.build();
        check(graph.forward().outDegree(0) == 0);
        check(graph.reverse().outDegree(0) == 0);
    }

    private static void checkCsr(CsrGraph csr, int[] offsets, int[] targets, int[] weights) {
        check(csr.vertexCount() == offsets.length - 1);
        check(csr.edgeCount() == targets.length);
        for (int v = 0; v < csr.vertexCount(); v++) {
            check(csr.edgeStart(v) == offsets[v]);
            check(csr.edgeEnd(v) == offsets[v + 1]);
        }
        for (int e = 0; e < targets.length; e++) {
            check(csr.target(e) == targets[e]);
            check(csr.weightDm(e) == weights[e]);
        }
    }

    private static void checkMap(Path path) throws IOException {
        try (BufferedReader in = Files.newBufferedReader(path)) {
            int n = Integer.parseInt(in.readLine().trim());
            GraphBuilder builder = new GraphBuilder(n);
            for (int i = 0; i < n; i++) {
                StringTokenizer row = new StringTokenizer(in.readLine());
                builder.addVertex(Double.parseDouble(row.nextToken()), Double.parseDouble(row.nextToken()));
            }
            int m = Integer.parseInt(in.readLine().trim());
            builder.beginEdges(m);
            int[] from = new int[m];
            int[] to = new int[m];
            int[] weight = new int[m];
            for (int i = 0; i < m; i++) {
                StringTokenizer row = new StringTokenizer(in.readLine());
                from[i] = Integer.parseInt(row.nextToken());
                to[i] = Integer.parseInt(row.nextToken());
                weight[i] = new BigDecimal(row.nextToken()).movePointRight(1).intValueExact();
                builder.addEdge(from[i], to[i], weight[i]);
            }
            Graph graph = builder.build();
            check(graph.vertexCount() == n && graph.edgeCount() == m);
            checkEdges(graph.forward(), from, to, weight);
            checkEdges(graph.reverse(), to, from, weight);
            System.out.printf("%s: %,d vertices and %,d edges verified both ways.%n", path, n, m);
        }
    }

    private static void checkEdges(CsrGraph csr, int[] from, int[] to, int[] weight) {
        int[] seen = new int[csr.vertexCount()];
        for (int i = 0; i < from.length; i++) {
            int u = from[i];
            int edge = csr.edgeStart(u) + seen[u]++;
            check(edge < csr.edgeEnd(u));
            check(csr.target(edge) == to[i] && csr.weightDm(edge) == weight[i]);
        }
        for (int u = 0; u < seen.length; u++) {
            check(csr.outDegree(u) == seen[u]);
        }
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("Graph check failed");
        }
    }
}
