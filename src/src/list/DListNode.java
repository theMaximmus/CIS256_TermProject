package list;

public class DListNode {
    public Object item;
    public DListNode prev;
    public DListNode next;
    public DList myList;

    DListNode(Object item, DList myList, DListNode prev, DListNode next) {
        this.item = item;
        this.myList = myList;
        this.prev = prev;
        this.next = next;
    }

    /**
     * remove() removes this node from its DList.
     * Running time: O(1)
     */
    public void remove() {
        if (myList == null) return;
        myList.remove(this);
    }
}