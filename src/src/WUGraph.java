/* WUGraph.java */

/**
 * The WUGraph class represents a weighted, undirected graph.  Self-edges are
 * permitted.
 */
import dict.HashTable;
import dict.Entry;
import list.DList;
import list.DListNode;

/**
 * The WUGraph class represents a weighted, undirected graph.
 * Self-edges are permitted.
 */
public class WUGraph {

    // =========================================================================
    // INTERNAL DATA STRUCTURES
    // =========================================================================

    /**
     * VertexNode represents a vertex in the graph.
     * It is stored as the value in 'vertexHashTable'.
     */
    private class VertexNode {
        Object clientVertex;   // The application's vertex object
        DList adjacencyList;   // DList of HalfEdges
        DListNode listNode;    // Reference to this node in 'vertexList' (for O(1) removal)
        int degree;            // Cached degree

        VertexNode(Object v, DList adj) {
            this.clientVertex = v;
            this.adjacencyList = adj;
            this.listNode = null; // Set after insertion
            this.degree = 0;
        }
    }

    /**
     * HalfEdge represents one side of an edge (u, v).
     * It resides in u's adjacency list.
     */
    private class HalfEdge {
        Object neighbor;       // The vertex v (application object)
        int weight;
        HalfEdge partner;      // The other HalfEdge (v -> u)
        DListNode listNode;    // Reference to this node in u's adjacencyList (for O(1) removal)

        HalfEdge(Object neighbor, int weight) {
            this.neighbor = neighbor;
            this.weight = weight;
            this.partner = null;
            this.listNode = null;
        }
    }

    // =========================================================================
    // FIELDS
    // =========================================================================

    private HashTable vertexHashTable; // Maps Object (client vertex) -> VertexNode
    private HashTable edgeHashTable;   // Maps VertexPair -> HalfEdge
    private DList vertexList;          // List of all VertexNodes
    private int vertexCount;
    private int edgeCount;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * WUGraph() constructs a graph having no vertices or edges.
     * Running Time: O(1)
     */
    public WUGraph() {
        this.vertexHashTable = new HashTable();
        this.edgeHashTable = new HashTable();
        this.vertexList = new DList();
        this.vertexCount = 0;
        this.edgeCount = 0;
    }

    // =========================================================================
    // ACCESSORS
    // =========================================================================

    public int vertexCount() {
        return this.vertexCount;
    }

    public int edgeCount() {
        return this.edgeCount;
    }

    /**
     * getVertices() returns an array containing all the objects that serve
     * as vertices of the graph.
     * Running Time: O(V)
     */
    public Object[] getVertices() {
        Object[] results = new Object[vertexCount];
        int i = 0;

        // Iterate over the doubly-linked list of vertices
        // TODO: Verify your DList iteration syntax
        DListNode node = vertexList.front();
        while (node != null) {
            try {
                VertexNode vNode = (VertexNode) node.item();
                results[i] = vNode.clientVertex;
                i++;
                node = node.next();
            } catch (Exception e) { // Handle invalid node access if necessary
                break;
            }
        }
        return results;
    }

    public boolean isVertex(Object vertex) {
        // TODO: Verify your HashTable 'find' syntax.
        // Assuming find() returns the value or null.
        return vertexHashTable.find(vertex) != null;
    }

    public int degree(Object vertex) {
        VertexNode vNode = (VertexNode) vertexHashTable.find(vertex);
        if (vNode == null) {
            return 0;
        }
        return vNode.degree;
    }

    /**
     * getNeighbors() returns a new Neighbors object listing the neighbors
     * and edge weights for the given vertex.
     * Running Time: O(d)
     */
    public Neighbors getNeighbors(Object vertex) {
        VertexNode vNode = (VertexNode) vertexHashTable.find(vertex);
        if (vNode == null) {
            return null;
        }

        Neighbors neighbors = new Neighbors();
        neighbors.neighborList = new Object[vNode.degree];
        neighbors.weightList = new int[vNode.degree];

        int i = 0;
        DList adjList = vNode.adjacencyList;
        DListNode node = adjList.front();

        // Iterate through adjacency list
        while (node != null) {
            try {
                HalfEdge he = (HalfEdge) node.item();
                neighbors.neighborList[i] = he.neighbor;
                neighbors.weightList[i] = he.weight;
                i++;
                node = node.next();
            } catch (Exception e) {
                break;
            }
        }
        return neighbors;
    }

    // =========================================================================
    // MUTATORS
    // =========================================================================

    /**
     * addVertex() adds a vertex to the graph.
     * Running Time: O(1)
     */
    public void addVertex(Object vertex) {
        if (isVertex(vertex)) {
            return;
        }

        // 1. Create internal representation
        DList adjList = new DList();
        VertexNode vNode = new VertexNode(vertex, adjList);

        // 2. Add to Vertex List and capture the list.DListNode
        // TODO: Verify 'insertBack' returns the new list.DListNode or you have a way to get it
        // If your insertBack doesn't return the node, you might need insertBack(node)
        vNode.listNode = vertexList.insertBack(vNode);

        // 3. Add to Hash Table
        vertexHashTable.insert(vertex, vNode);

        // 4. Update count
        vertexCount++;
    }

    /**
     * removeVertex() removes a vertex from the graph.
     * Running Time: O(d)
     */
    public void removeVertex(Object vertex) {
        VertexNode vNode = (VertexNode) vertexHashTable.remove(vertex);
        if (vNode == null) {
            return; // Vertex not found
        }

        // Iterate through all incident edges to remove them from neighbors
        DList adjList = vNode.adjacencyList;
        DListNode node = adjList.front();

        while (node != null) {
            try {
                HalfEdge he = (HalfEdge) node.item();
                HalfEdge partner = he.partner;

                // 1. Remove partner from the neighbor's adjacency list (O(1))
                // TODO: Verify list.DListNode.remove() or DList.remove(node) syntax
                if (partner.listNode != null) {
                    partner.listNode.remove();
                }

                // 2. Update neighbor's degree
                VertexNode neighborNode = (VertexNode) vertexHashTable.find(he.neighbor);
                if (neighborNode != null) {
                    neighborNode.degree--;
                }

                // 3. Remove from Edge Hash Table
                // We need to construct the VertexPair key to remove it
                VertexPair pair = new VertexPair(vertex, he.neighbor);
                edgeHashTable.remove(pair);

                // 4. Decrement global edge count
                edgeCount--;

                node = node.next();
            } catch (Exception e) {
                break;
            }
        }

        // Remove the vertex itself from the main vertex list (O(1))
        if (vNode.listNode != null) {
            vNode.listNode.remove();
        }

        vertexCount--;
    }

    /**
     * addEdge() adds an edge to the graph.
     * Running Time: O(1)
     */
    public void addEdge(Object u, Object v, int weight) {
        VertexNode uNode = (VertexNode) vertexHashTable.find(u);
        VertexNode vNode = (VertexNode) vertexHashTable.find(v);

        if (uNode == null || vNode == null) {
            return; // One or both vertices don't exist
        }

        VertexPair pair = new VertexPair(u, v);
        HalfEdge existingEdge = (HalfEdge) edgeHashTable.find(pair);

        if (existingEdge != null) {
            // Edge exists, just update weight
            existingEdge.weight = weight;
            existingEdge.partner.weight = weight;
            return;
        }

        // Create HalfEdges
        HalfEdge uToV = new HalfEdge(v, weight);
        HalfEdge vToU = new HalfEdge(u, weight);

        // Link partners
        uToV.partner = vToU;
        vToU.partner = uToV;

        // Add to adjacency lists and store list nodes (for O(1) removal)
        uToV.listNode = uNode.adjacencyList.insertBack(uToV);
        vToU.listNode = vNode.adjacencyList.insertBack(vToU);

        // Update degrees
        uNode.degree++;
        vNode.degree++;

        // Add to Edge Hash Table (Store ONE of the half-edges)
        edgeHashTable.insert(pair, uToV);

        edgeCount++;
    }

    /**
     * removeEdge() removes an edge from the graph.
     * Running Time: O(1)
     */
    public void removeEdge(Object u, Object v) {
        VertexPair pair = new VertexPair(u, v);
        HalfEdge he = (HalfEdge) edgeHashTable.remove(pair);

        if (he == null) {
            return; // Edge doesn't exist
        }

        HalfEdge partner = he.partner;

        // Remove from both adjacency lists
        if (he.listNode != null) he.listNode.remove();
        if (partner.listNode != null) partner.listNode.remove();

        // Update degrees
        VertexNode uNode = (VertexNode) vertexHashTable.find(u);
        VertexNode vNode = (VertexNode) vertexHashTable.find(v);

        if (uNode != null) uNode.degree--;
        if (vNode != null) vNode.degree--;

        edgeCount--;
    }

    public boolean isEdge(Object u, Object v) {
        VertexPair pair = new VertexPair(u, v);
        return edgeHashTable.find(pair) != null;
    }

    public int weight(Object u, Object v) {
        VertexPair pair = new VertexPair(u, v);
        HalfEdge he = (HalfEdge) edgeHashTable.find(pair);
        if (he == null) {
            return 0;
        }
        return he.weight;
    }

}