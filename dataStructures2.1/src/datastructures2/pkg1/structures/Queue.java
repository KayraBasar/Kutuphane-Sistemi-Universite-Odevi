package datastructures2.pkg1.structures;

/*
 *QUEUE CLASS
 * A linear data structure that follows the FIFO (First In, First Out) principle. 
 * T is the type of data stored (e.g., Member).
 *
 * Purpose in Library System:
 * -Manages the "Waitlists" for popular books.
 * -The person who joined first is the first one to get the book when it becomes available.
 *
 * Special Features:
 * -Supports `addFirst` to restore priority during an "Undo" operation.
 * -Supports `remove` to let users cancel their waitlist request.
 * -Tracks `size` to allow the system to report how many people are waiting.
 */
public class Queue<T> {
    
    // Pointer to the first item (The one next in line to be served).
    private Node<T> front;
    
    // Pointer to the last item (The one most recently added).
    private Node<T> rear;
    
    // Tracks the number of elements in the queue
    private int size; 

    //constructor
    public Queue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    /*
     *Enqueue (Add to Back)
     * Adds an element to the END of the queue.
     * Time Complexity: O(1)
     * data: The item to add.
     */
    public void enqueue(T data) {
        Node<T> newNode = new Node<>(data);
        
        //Case 1: Queue is empty
        if (rear == null) {
            front = rear = newNode;
        } else {
            //Case 2: Link the current rear to the new node, then move rear pointer
            rear.next = newNode;
            rear = newNode;
        }
        size++; //Increment size
    }
    
    //SPECIAL METHOD FOR UNDO LOGIC
    
    /*
     *Add to Front (Priority Restoration)
     * Adds an element to the BEGINNING of the queue, bypassing the line.
     *  Use Case:
     *  -Used when undoing an "Auto-Transfer". If a book was accidentally transferred to a waiting member, and we undo it, that member must go back to the FRONT of the waitlist, not the back.
     * data: The item to prioritize.
     */
    public void addFirst(T data) {
        Node<T> newNode = new Node<>(data);
        
        if (front == null) {
            front = rear = newNode;
        } else {
            newNode.next = front; //Points new node to current front
            front = newNode;      //Updates the front pointer
        }
        size++; // Increment size
    }

    /*
     *Dequeue (Remove from Front)
     * Removes and returns the item at the FRONT of the queue.
     * Time Complexity: O(1)
     *returns the item from the front, or null if empty.
     */
    public T dequeue() {
        if (front == null) return null;
        
        T data = front.data;
        front = front.next; //Move front pointer to the next person
        
        //If queue becomes empty after removal, ensure rear is also null
        if (front == null) rear = null;
        
        size--; //Decrement size
        return data;
    }

    /*
     *Remove Specific Item (Cancellation)
     * Finds and removes a specific item from anywhere in the queue.
     *  Use Case:
     *  -Used when a user decides to leave the waitlist or when undoing a "Join Waitlist" action.
     * Time Complexity: O(n)
     */
    public boolean remove(T data) {
        if (front == null) return false;

        //Case 1: Removing the Front item
        if (front.data.equals(data)) {
            front = front.next;
            if (front == null) rear = null;
            size--; // Decrement size
            return true;
        }

        //Case 2: Removing from Middle or End
        Node<T> current = front;
        while (current.next != null) {
            if (current.next.data.equals(data)) {
                //Unlink the node
                current.next = current.next.next;
                
                //If we removed the last item, update 'rear'
                if (current.next == null) {
                    rear = current;
                }
                size--; //Decrement size
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /*
     * Checks if the queue is empty.
     * returns true if empty, false otherwise.
     */
    public boolean isEmpty() {
        return front == null;
    }

    /*
     *Converts the Queue into a List.
     * Used by the saveData() method to write the entire waitlist to a file.
     */
    public LinkedList<T> getAll() {
        LinkedList<T> list = new LinkedList<>();
        Node<T> current = front;
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }
    
    /*
     *Get Size
     * Returns the number of elements currently in the queue.
     * Needed for reporting waitlist length.
     */
    public int getSize() {
        return size;
    }
}