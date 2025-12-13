package list;

public class DList {

    protected DListNode head;
    protected DListNode tail;
    protected long size;

    public DList() {
        head = null;
        tail = null;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public long length() {
        return size;
    }

    public DListNode front() {
        return head;
    }

    /**
     * insertBack() inserts an item at the end of this DList.
     * Returns the new DListNode.
     */
    public DListNode insertBack(Object item) {
        DListNode newNode = new DListNode(item, this, tail, null);
        if (head == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }
        tail = newNode;
        size++;
        return newNode;
    }

    /**
     * remove() removes a specific node from the list.
     * This is crucial for O(1) removal in WUGraph.
     */
    public void remove(DListNode node) {
        if (node == null || node.myList != this) {
            return;
        }

        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next; // Node was head
        }

        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev; // Node was tail
        }

        node.myList = null;
        node.prev = null;
        node.next = null;
        size--;
    }
}