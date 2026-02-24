package datastructures2.pkg1.structures;


//NODE CLASS
//The fundamental building block for the Linked List, Stack, and Queue.
public class Node<T> {
    
    // The actual payload (The Book, Member, or String).
    // Made public so the LinkedList class can access 'node.data' directly.
    public T data;
    
    // The reference(pointer) to the next node in the sequence.
    // If this is null, it means we have reached the end of the list.
    public Node<T> next;

    /*
     * Constructor, Creates a new Node containing the given data.
     * The 'next' pointer is set to null by default (it's not connected to anything yet).
    */
    public Node(T data) {
        this.data = data;
        this.next = null;
    } 
}