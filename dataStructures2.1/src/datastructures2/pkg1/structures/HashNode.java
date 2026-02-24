package datastructures2.pkg1.structures;

/*
 *HASH NODE CLASS
 *Represents a single entry in a Hash Table bucket.
 *V is the type of value stored (e.g., Book, Member, Queue).
 * Purpose:
 * -Stores the Key-Value pair (e.g., ID -> Book).
 * -Acts as a Linked List Node to handle "Collisions" (Separate Chaining).
 * -If two items hash to the same index, they form a chain using the 'next' pointer.
 */
public class HashNode<V> {
    
    // The unique Key used to look up data (Book ID or Member ID etc).
    // The original key is stored here to handle collision correctly.
    public int key;
    
    // The actual data stored in this node.
    public V value;
    
    // Pointer to the next node in the chain.
    // If a collision occurs (two keys map to index 5), this 'next' field links them together so no data is lost.
    public HashNode<V> next;

    /*
     * Constructor
     * Creates a new HashNode.
     * key:  The integer ID acting as the key.
     * value: The object to store (Book, Member, etc).
     */
    public HashNode(int key, V value) {
        this.key = key;
        this.value = value;
        this.next = null; // End of chain by default
    } 
}