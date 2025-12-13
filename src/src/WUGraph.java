import dict.HashTable;
import list.DList;
import list.DListNode;

/**
 * The WUGraph class represents a weighted, undirected graph.
 * Self-edges are permitted.
 */
public class WUGraph {

    private class VertexNode {
        Object clientVertex;
        DList adjacencyList;
        DListNode listNode;
        int degree;

        VertexNode(Object v, DList adj) {
            this.clientVertex = v;
            this.adjacencyList = adj;
            this.listNode = null;
            this.degree = 0;
        }
    }

    private class HalfEdge {
        Object neighbor;
        int weight;
        HalfEdge partner;
        DListNode listNode;

        HalfEdge(Object neighbor, int weight) {
            this.neighbor = neighbor;
            this.weight = weight;
            this.partner = null;
            this.listNode = null;
        }
    }

    private HashTable vertexHashTable;
    private HashTable edgeHashTable;
    private DList vertexList;
    private int vertexCount;
    private int edgeCount;

    public WUGraph() {
        this.vertexHashTable = new HashTable();
        this.edgeHashTable = new HashTable();
        this.vertexList = new DList();
        this.vertexCount = 0;
        this.edgeCount = 0;
    }

    public int vertexCount() {
        return this.vertexCount;
    }

    public int edgeCount() {
        return this.edgeCount;
    }

    public Object[] getVertices() {
        Object[] results = new Object[vertexCount];
        int i = 0;
        DListNode node = vertexList.front();
        while (node != null) {
            try {
                VertexNode vNode = (VertexNode) node.item;
                results[i] = vNode.clientVertex;
                i++;
                node = node.next;
            } catch (Exception e) {
                break;
            }
        }
        return results;
    }

    public boolean isVertex(Object vertex) {
        return vertexHashTable.find(vertex) != null;
    }

    public int degree(Object vertex) {
        VertexNode vNode = (VertexNode) vertexHashTable.find(vertex);
        if (vNode == null) {
            return 0;
        }
        return vNode.degree;
    }

    public Neighbors getNeighbors(Object vertex) {
        VertexNode vNode = (VertexNode) vertexHashTable.find(vertex);
        if (vNode == null || vNode.degree == 0) {
            return null;
        }

        Neighbors neighbors = new Neighbors();
        neighbors.neighborList = new Object[vNode.degree];
        neighbors.weightList = new int[vNode.degree];

        int i = 0;
        DList adjList = vNode.adjacencyList;
        DListNode node = adjList.front();

        while (node != null) {
            try {
                HalfEdge he = (HalfEdge) node.item;
                neighbors.neighborList[i] = he.neighbor;
                neighbors.weightList[i] = he.weight;
                i++;
                node = node.next;
            } catch (Exception e) {
                break;
            }
        }
        return neighbors;
    }

    public void addVertex(Object vertex) {
        if (isVertex(vertex)) {
            return;
        }
        DList adjList = new DList();
        VertexNode vNode = new VertexNode(vertex, adjList);
        vNode.listNode = vertexList.insertBack(vNode);
        vertexHashTable.insert(vertex, vNode);
        vertexCount++;
    }

    public void removeVertex(Object vertex) {
        VertexNode vNode = (VertexNode) vertexHashTable.remove(vertex);
        if (vNode == null) {
            return;
        }

        DList adjList = vNode.adjacencyList;
        DListNode node = adjList.front();

        while (node != null) {
            try {
                HalfEdge he = (HalfEdge) node.item;
                HalfEdge partner = he.partner;

                if (partner.listNode != null) {
                    partner.listNode.remove();
                }

                VertexNode neighborNode = (VertexNode) vertexHashTable.find(he.neighbor);
                if (neighborNode != null && neighborNode != vNode) {
                    neighborNode.degree--;
                }

                VertexPair pair = new VertexPair(vertex, he.neighbor);
                if (edgeHashTable.remove(pair) != null) {
                    edgeCount--;
                }

                node = node.next;
            } catch (Exception e) {
                break;
            }
        }

        if (vNode.listNode != null) {
            vNode.listNode.remove();
        }
        vertexCount--;
    }

    public void addEdge(Object u, Object v, int weight) {
        VertexNode uNode = (VertexNode) vertexHashTable.find(u);
        VertexNode vNode = (VertexNode) vertexHashTable.find(v);

        if (uNode == null || vNode == null) {
            return;
        }

        VertexPair pair = new VertexPair(u, v);
        HalfEdge existingEdge = (HalfEdge) edgeHashTable.find(pair);

        if (existingEdge != null) {
            existingEdge.weight = weight;
            existingEdge.partner.weight = weight;
            return;
        }

        HalfEdge uToV = new HalfEdge(v, weight);
        HalfEdge vToU = new HalfEdge(u, weight);

        uToV.partner = vToU;
        vToU.partner = uToV;

        uToV.listNode = uNode.adjacencyList.insertBack(uToV);
        vToU.listNode = vNode.adjacencyList.insertBack(vToU);

        // Self-edges only add 1 to degree
        if (u.equals(v)) {
            uNode.degree++;
        } else {
            uNode.degree++;
            vNode.degree++;
        }

        edgeHashTable.insert(pair, uToV);
        edgeCount++;
    }

    public void removeEdge(Object u, Object v) {
        VertexPair pair = new VertexPair(u, v);
        HalfEdge he = (HalfEdge) edgeHashTable.remove(pair);

        if (he == null) {
            return;
        }

        HalfEdge partner = he.partner;

        if (he.listNode != null) he.listNode.remove();
        if (partner.listNode != null) partner.listNode.remove();

        VertexNode uNode = (VertexNode) vertexHashTable.find(u);
        VertexNode vNode = (VertexNode) vertexHashTable.find(v);

        if (u.equals(v)) {
            if (uNode != null) uNode.degree--;
        } else {
            if (uNode != null) uNode.degree--;
            if (vNode != null) vNode.degree--;
        }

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