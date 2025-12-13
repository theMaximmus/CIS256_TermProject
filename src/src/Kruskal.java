/**
 * The Kruskal class contains the method minSpanTree(), which implements
 * Kruskal's algorithm for computing a minimum spanning tree of a graph.
 */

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

        // Create a new graph T with the same vertices
        // Map vertices to integer IDs (0 to V-1) for DisjointSets
        HashTable vertexToID = new HashTable();
        for (int i = 0; i < vertices.length; i++) {
            t.addVertex(vertices[i]);
            vertexToID.insert(vertices[i], i);
        }

        // Collect all edges from G
        int E = g.edgeCount();
        KruskalEdge[] allEdges = new KruskalEdge[E];
        int edgeIndex = 0;

        for (Object v : vertices) {
            Neighbors neighbors = g.getNeighbors(v);
            // Handle isolated vertices (null neighbors)
            if (neighbors != null) {
                for (int i = 0; i < neighbors.neighborList.length; i++) {
                    Object u = v;
                    Object w = neighbors.neighborList[i];
                    int weight = neighbors.weightList[i];

                    // Find integer IDs to enforce unique edge collection
                    Object uIdObj = vertexToID.find(u);
                    Object wIdObj = vertexToID.find(w);

                    if (uIdObj != null && wIdObj != null) {
                        int uID = (Integer) uIdObj;
                        int wID = (Integer) wIdObj;

                        // Add edge only if u < w to avoid duplicates (u,v) vs (v,u)
                        // and to skip self-loops (u == w) which are not needed for MST
                        if (uID < wID) {
                            if (edgeIndex < E) {
                                allEdges[edgeIndex] = new KruskalEdge(u, w, weight);
                                edgeIndex++;
                            }
                        }
                    }
                }
            }
        }

        // Sort the collected edges by weight
        mergeSort(allEdges, 0, edgeIndex - 1);

        // Kruskal's Algorithm: Add edges if they connect different components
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

    // Internal helper class for edges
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

    // Standard MergeSort implementation
    private static void mergeSort(KruskalEdge[] edges, int low, int high) {
        if (low < high) {
            int mid = (low + high) / 2;
            mergeSort(edges, low, mid);
            mergeSort(edges, mid + 1, high);
            merge(edges, low, mid, high);
        }
    }

    private static void merge(KruskalEdge[] edges, int low, int mid, int high) {
        // Create temp array
        KruskalEdge[] temp = new KruskalEdge[high - low + 1];
        int i = low;
        int j = mid + 1;
        int k = 0;

        // Merge two sorted halves
        while (i <= mid && j <= high) {
            // <= ensures stability and correct ascending order
            if (edges[i].weight <= edges[j].weight) {
                temp[k++] = edges[i++];
            } else {
                temp[k++] = edges[j++];
            }
        }

        // Copy remaining elements
        while (i <= mid) temp[k++] = edges[i++];
        while (j <= high) temp[k++] = edges[j++];

        // Copy back to original array
        for (i = 0; i < temp.length; i++) {
            edges[low + i] = temp[i];
        }
    }
}