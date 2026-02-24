package datastructures2.pkg1.structures;

//STACK CLASS
// A linear data structure that follows the LIFO (Last In, First Out) principle.
// Stores the history of user actions
// When the user clicks "Undo", we pop the most recent action off the top to reverse it.
public class Stack<T> {
    
    //Pointer to the top element of the stack. This is the only element we can access directly.
    private Node<T> top;

    /*
     * PUSH (Add to Top)
     * Adds a new item to the top of the stack.
     * Time Complexity: O(1)
     */
    public void push(T data) {
        Node<T> newNode = new Node<>(data);
        
        // Link the new node to the current top
        newNode.next = top;
        
        // Update the top pointer to the new node
        top = newNode;
    } 

    /*
     * POP (Remove from Top)
     * Removes and returns the most recently added item.
     * Time Complexity: O(1)
     * returns the data from the top, or null if empty.
     */
    public T pop() {
        if (top == null) return null; // Stack is empty
        
        T data = top.data;
        top = top.next; // Move pointer down to the next item
        return data;
    }

    /*
     * Checks if the stack is empty.
     * returns true if empty, false otherwise.
     */
    public boolean isEmpty() {
        return top == null;
    }
}