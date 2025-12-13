/* Kruskal.java */

/**
 * The Kruskal class contains the method minSpanTree(), which implements
 * Kruskal's algorithm for computing a minimum spanning tree of a graph.
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Kruskal {

    // Disjoint Set (Union-Find)
    private static class DSU {
        private int[] parent;
        private int[] rank;

        public DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        public int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // path compression
            }
            return parent[x];
        }

        public boolean union(int a, int b) {
            int ra = find(a);
            int rb = find(b);

            if (ra == rb) return false;

            if (rank[ra] < rank[rb]) {
                parent[ra] = rb;
            } else if (rank[ra] > rank[rb]) {
                parent[rb] = ra;
            } else {
                parent[rb] = ra;
                rank[ra]++;
            }
            return true;
        }
    }

    public static List<WUGraph.Edge> mst(WUGraph graph) {
        List<WUGraph.Edge> edges = new ArrayList<>(graph.getEdges());

        Collections.sort(edges, new Comparator<WUGraph.Edge>() {
            @Override
            public int compare(WUGraph.Edge e1, WUGraph.Edge e2) {
                return e1.weight - e2.weight;
            }
        });

        DSU dsu = new DSU(graph.getNumVertices());
        List<WUGraph.Edge> mst = new ArrayList<>();

        for (WUGraph.Edge e : edges) {
            if (dsu.union(e.u, e.v)) {
                mst.add(e);
                if (mst.size() == graph.getNumVertices() - 1) {
                    break;
                }
            }
        }
        return mst;
    }

    public static int totalWeight(List<WUGraph.Edge> mst) {
        int sum = 0;
        for (WUGraph.Edge e : mst) {
            sum += e.weight;
        }
        return sum;
    }
}
