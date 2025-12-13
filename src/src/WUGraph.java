/* WUGraph.java */

/**
 * The WUGraph class represents a weighted, undirected graph.  Self-edges are
 * permitted.
 */

import java.util.ArrayList;
import java.util.List;

/*
  Weighted Undirected Graph
*/
public class WUGraph {

    public static class Edge {
        public int u;
        public int v;
        public int weight;

        public Edge(int u, int v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "(" + u + " - " + v + " : " + weight + ")";
        }
    }

    private int numVertices;
    private List<Edge> edges;

    public WUGraph(int numVertices) {
        if (numVertices <= 0) {
            throw new IllegalArgumentException("Number of vertices must be positive");
        }
        this.numVertices = numVertices;
        this.edges = new ArrayList<>();
    }

    public int getNumVertices() {
        return numVertices;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public void addEdge(int u, int v, int weight) {
        if (u < 0 || v < 0 || u >= numVertices || v >= numVertices) {
            throw new IllegalArgumentException("Invalid vertex index");
        }
        edges.add(new Edge(u, v, weight));
    }
}
