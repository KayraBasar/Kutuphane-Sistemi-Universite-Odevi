package datastructures2.pkg1.structures;

/*
 *LINKED LIST CLASS
 *A linear data structure where elements are not stored in contiguous memory locations. Instead, each element (Node) points to the next one. 
 *T is The type of data stored (e.g., Book, Member).
 * Key Features:
 * -Dynamic Size: Can grow or shrink at runtime (unlike arrays).
 * -O(n) Access: Must traverse from the head to find an element.
 */
public class LinkedList<T> {
    
    // The entry point to the list. 
    // Made 'public' so LibraryManagementSystem can iterate manually (for example, current = results.head).
    public Node<T> head;
    
    // Tracks the number of elements in the list.
    // Made 'public' so we can check "list.size == 0" easily.
    public int size;

    /*
     * Adds a new element to the END of the list.
     * Time Complexity: O(n) because we must traverse to the end.
     * data: The data to store.
     */
    public void add(T data) {
        Node<T> newNode = new Node<>(data);
        
        //Case 1: List is empty
        if (head == null) {
            head = newNode;
        } else {
            //Case 2: List has items. Traverse to the last node.
            Node<T> current = head;
            while (current.next != null) {
                current = current.next;
            }
            //Link the last node to the new node
            current.next = newNode;
        }
        size++;
    }

    /*
     * Removes the first occurrence of the specified data.
     * Time Complexity: O(n) to find the node.
     * Returns true if found and removed, false otherwise.
     * data: The data to remove.
     */
    public boolean remove(T data) {
        if (head == null) return false; // List is empty
        
        //Case 1: The Head node holds the data we want to remove
        if (head.data.equals(data)) {
            head = head.next; //Move head to the second node
            size--;
            return true;
        }
        
        //Case 2: Data is somewhere else in the list
        //IT needs to stop at the node BEFORE the one we want to delete.
        Node<T> current = head;
        while (current.next != null) {
            
            //Check if the NEXT node is the one to delete
            if (current.next.data.equals(data)) {
                //Unlink it: Skip over the next node
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        
        return false; //Not found
    }
}