package datastructures2.pkg1.structures;

/*
 *HASH TABLE CLASS
 * A custom implementation of a Hash Map using Separate Chaining for collision resolution. 
 * V is the type of value stored (e.g., Book, Member).
 * Key Feature:
 * -Maps an Integer Key (ID) to a Generic Value (Book, Member, Queue).
 * -Uses an array of Linked List nodes (buckets) to store data.
 * -If two keys hash to the same index (Collision), they are chained together in a list.
 */
public class HashTable<V> {
    
    // The "Buckets": An array where each slot holds the head of a linked list (HashNode).
    private HashNode<V>[] buckets;
    
    // The total number of slots in the array. 
    // A larger capacity reduces collisions but uses more memory.
    private int capacity;
    
    // The total number of items currently stored in the table.
    private int size;

    /*
     *Constructor
     * Initializes the bucket array.
     * capacity: The size of the internal array.
     */
    @SuppressWarnings("unchecked")
    public HashTable(int capacity) {
        this.capacity = capacity;
        //It is not possible to create a generic array directly in Java (new HashNode<V>[]), so we create a raw array and rely on the @SuppressWarnings annotation.
        this.buckets = new HashNode[capacity];
        this.size = 0;
    }

    /*
     *Hash Function
     * Converts a unique Key (ID) into a valid Array Index.
     * Logic:
     * 1.Math.abs(key): Ensures the key is positive (array indices can't be negative).
     * 2.% capacity: Wraps the value so it fits within the array bounds [0 to capacity-1].
     */
    private int getBucketIndex(int key) {
        return Math.abs(key) % capacity;
    }

    /*
     * Inserts or Updates a Key-Value pair.
     * Time Complexity: Average O(1), Worst case O(n) if many collisions.
     */
    public void put(int key, V value) {
        int index = getBucketIndex(key);
        HashNode<V> head = buckets[index];

        //1. Check if Key already exists (Update logic)
        while (head != null) {
            if (head.key == key) {
                head.value = value; //Update existing value
                return;
            }
            head = head.next;
        }

        //2. Key does not exist (Insert logic)
        size++;
        head = buckets[index]; //Reset head to start of chain
        
        //Create new node and insert it at the FRONT of the chain (fastest insertion)
        HashNode<V> newNode = new HashNode<>(key, value);
        newNode.next = head;
        buckets[index] = newNode;
    }

    /*
     * Retrieves a value by its Key.
     * returns the value (V) if found, or null if not found.
     */
    public V get(int key) {
        int index = getBucketIndex(key);
        HashNode<V> head = buckets[index];
        
        //Traverse the chain at this index
        while (head != null) {
            if (head.key == key) return head.value;
            head = head.next;
        }
        return null; //Key not found
    }

    
    //Removes a Key-Value pair from the table.
    public void remove(int key) {
        int index = getBucketIndex(key);
        HashNode<V> head = buckets[index];
        HashNode<V> prev = null;

        //Traverse chain to find the node
        while (head != null) {
            if (head.key == key) {
                //Node found. Unlink it.
                if (prev == null) {
                    //It was the first node in the chain
                    buckets[index] = head.next;
                } else {
                    //It was in the middle or end
                    prev.next = head.next;
                }
                size--;
                return;
            }
            //Move pointers forward
            prev = head;
            head = head.next;
        }
    }

    /*
     *Collects ALL values stored in the Hash Table.
     * Used for saving data to a file.
     * returns A LinkedList containing every value in the table.
     */
    public LinkedList<V> getAll() {
        LinkedList<V> list = new LinkedList<>();
        
        //Loop through every bucket (array slot)
        for (int i = 0; i < capacity; i++) {
            HashNode<V> node = buckets[i];
            
            //Loop through every node in the chain at this bucket
            while (node != null) {
                list.add(node.value);
                node = node.next;
            }
        }
        return list;
    }
}