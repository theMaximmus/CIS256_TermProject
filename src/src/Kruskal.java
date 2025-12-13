/* Kruskal.java */

/**
 * The Kruskal class contains the method minSpanTree(), which implements
 * Kruskal's algorithm for computing a minimum spanning tree of a graph.
 */

import graph.*;
import set.*;
import dict.*;
import list.*;

public class Kruskal {

    /**
     * minSpanTree() returns a WUGraph that represents the minimum spanning tree
     * of the WUGraph g. The original WUGraph g is NOT changed.
     *
     * @param g The weighted undirected graph for which to find the MST.
     * @return A new WUGraph containing the MST.
     */
    public static WUGraph minSpanTree(WUGraph g) {
        WUGraph t = new WUGraph();
        Object[] vertices = g.getVertices();

        // Add all vertices to the new graph T and map them to integers for DisjointSets
        HashTable vertexToID = new HashTable();
        for (int i = 0; i < vertices.length; i++) {
            t.addVertex(vertices[i]);
            vertexToID.insert(vertices[i], i); // Map Object -> Integer ID
        }

        // Collect all edges from G
        int E = g.edgeCount();
        KruskalEdge[] allEdges = new KruskalEdge[E];
        int edgeIndex = 0;

        for (Object v : vertices) {
            Neighbors neighbors = g.getNeighbors(v);
            for (int i = 0; i < neighbors.neighborList.length; i++) {
                Object u = v;
                Object w = neighbors.neighborList[i];
                int weight = neighbors.weightList[i];

                // To avoid adding the same undirected edge (u, v) twice,
                // we only add it if u.hashCode() <= w.hashCode().
                int uID = (Integer) vertexToID.find(u);
                int wID = (Integer) vertexToID.find(w);

                if (uID < wID) {
                    if (edgeIndex < E) {
                        allEdges[edgeIndex] = new KruskalEdge(u, w, weight);
                        edgeIndex++;
                    }
                }
            }
        }

        // Sort edges by weight using a custom Merge Sort (O(E log E))
        mergeSort(allEdges, 0, edgeIndex - 1);

        // Kruskal's Algorithm using DisjointSets
        DisjointSets ds = new DisjointSets(vertices.length);

        for (int i = 0; i < edgeIndex; i++) {
            KruskalEdge e = allEdges[i];
            int uID = (Integer) vertexToID.find(e.u);
            int vID = (Integer) vertexToID.find(e.v);

            int rootU = ds.find(uID);
            int rootV = ds.find(vID);

            if (rootU != rootV) {
                ds.union(rootU, rootV);
                t.addEdge(e.u, e.v, e.weight);
            }
        }

        return t;
    }

    // INTERNAL EDGE CLASS
    private static class KruskalEdge {
        Object u;
        Object v;
        int weight;

        KruskalEdge(Object u, Object v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }
    }

    // CUSTOM MERGE SORT (O(N log N))
    private static void mergeSort(KruskalEdge[] edges, int low, int high) {
        if (low < high) {
            int mid = (low + high) / 2;
            mergeSort(edges, low, mid);
            mergeSort(edges, mid + 1, high);
            merge(edges, low, mid, high);
        }
    }

    private static void merge(KruskalEdge[] edges, int low, int mid, int high) {
        KruskalEdge[] temp = new KruskalEdge[high - low + 1];
        int i = low;
        int j = mid + 1;
        int k = 0;

        while (i <= mid && j <= high) {
            if (edges[i].weight <= edges[j].weight) {
                temp[k++] = edges[i++];
            } else {
                temp[k++] = edges[j++];
            }
        }

        while (i <= mid) temp[k++] = edges[i++];
        while (j <= high) temp[k++] = edges[j++];

        for (i = 0; i < temp.length; i++) {
            edges[low + i] = temp[i];
        }
    }
}