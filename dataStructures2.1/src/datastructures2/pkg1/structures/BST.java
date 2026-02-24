package datastructures2.pkg1.structures;

import datastructures2.pkg1.Book;

/*
 *BINARY SEARCH TREE (BST)
 * A tree-based data structure used to store Books sorted alphabetically by Title.
 *  Purpose:
 *  -Allows for O(log n) efficient searching of books by name.
 *  -Supports partial matching (finding all books that contain "Potter").
 *  -Uses In-Order Traversal to return results in alphabetical order.
 */

public class BST {
    
    // The root node of the tree. If this is null, the tree is empty.
    BSTNode root;

    /*
     * Inserts a new Book into the BST.
     * The book is placed based on alphabetical order of its Title.
     * book: The book object to insert.
     */
    public void insert(Book book) {
        root = insertRec(root, book);
    }

    /*
     * Recursive helper for insertion.
     * Logic:
     *  -If tree is empty -> create new node.
     *  -If new title < current title -> go LEFT.
     *  -If new title >= current title -> go RIGHT.
     *NOTE: The code uses >= for right traversal to handle duplicate titles (multiple copies of the same book).
     */
    private BSTNode insertRec(BSTNode root, Book book) {
        if (root == null) return new BSTNode(book);
            //Compare titles case-insensitively using direct field access (.title)
        if (book.title.compareToIgnoreCase(root.book.title) < 0) {
            root.left = insertRec(root.left, book);
        } else {
            // Duplicates (or alphabetically greater titles) go right
            root.right = insertRec(root.right, book);
        }
        return root;
    }

    //REMOVAL LOGIC

    /*
     * Removes a book from the BST.
     * book: The book object to remove.
     */
    public void delete(Book book) {
        root = deleteRec(root, book);
    }

    /*
     *Recursive helper for deletion.
     * This handles the 3 main scenarios of deleting a node from a BST.
     * Returns the updated node to link back to the parent.
     * root: The current node we are checking.
     * book: The book we want to delete.
     */
    private BSTNode deleteRec(BSTNode root, Book book) {
        //Base Case: If the tree is empty or book not found
        if (root == null) return root;

        //1. SEARCH: Traverse the tree to find the node to delete
        //If the book title is smaller, go Left
        if (book.title.compareToIgnoreCase(root.book.title) < 0) {
            root.left = deleteRec(root.left, book);
        }
        //If the book title is larger, go Right
        else if (book.title.compareToIgnoreCase(root.book.title) > 0) {
            root.right = deleteRec(root.right, book);
        }
        else {
            //MATCH FOUND: root.book has the same title as the book we want to delete.
            
            //DECISION: HOW TO REMOVE? (3 Cases)

            // CASE 1 and 2: Node has NO child (Leaf) OR only ONE child.
            // Action: Replace the node with its child (or null if no child).
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;

            // CASE 3: Node has TWO children.
            // This is the tricky problem. It ıs not possible to just delete it because it breaks the tree structure.
            // Action: 
            // 1.Find the "In-Order Successor" (Smallest value in the Right Subtree).
            // 2.Replace current node's value with that successor.
            // 3.Delete the original successor node from the right subtree.
            
            root.book = minValue(root.right); // Find successor
            
            //Delete the successor (which is now a duplicate)
            root.right = deleteRec(root.right, root.book);
        }
        return root;
    }

    /*
     * Helper to find the smallest value in a subtree.
     * Used for Case 3 of deletion (finding the in-order successor).
     */
    private Book minValue(BSTNode root) {
        Book minVal = root.book;
        while (root.left != null) {
            minVal = root.left.book;
            root = root.left;
        }
        return minVal;
    }

    

    /*PARTIAL SEARCH LOGIC
     * Finds ALL books whose titles contain the specific query substring.
     * Example: Query "Ring" finds "Lord of the Rings" and "The Ring".
     * Returns a LinkedList containing all matching books.
     * query:The partial string to search for.
     */
    public LinkedList<Book> findContaining(String query) {
        LinkedList<Book> results = new LinkedList<>();
        //Converts query to lowercase once to ensure case-insensitive matching logic inside the recursion
        findContainingRec(root, query.toLowerCase(), results);
        return results;
    }

    /*
     * Recursive In-Order Traversal to find matches.
     * This part of the code visits every node (O(n)) because we are looking for a substring match,not an exact prefix match, so we cannot skip branches easily.
     * In-Order Traversal (Left -> Root -> Right) ensures results are added alphabetically.
     */
    private void findContainingRec(BSTNode root, String query, LinkedList<Book> results) {
        if (root == null) return;

        //1. Traverse Left Subtree first
        findContainingRec(root.left, query, results);

        //2. Visit Current Node
        //Checks if the book's title contains the query string (e.g., "Harry Potter" contains "potter")
        if (root.book.title.toLowerCase().contains(query)) {
            results.add(root.book);
        }

        //3. Traverse Right Subtree
        findContainingRec(root.right, query, results);
    }
    
   
    
    /*EXACT MATCH HELPER
     * Searches for a book with an EXACT title match.
     * This uses standard BST properties for O(log n) efficiency.
     * Returns the Book object if found, null otherwise.
     * title: The exact title to look for.
     */
    public Book search(String title) {
        return searchRec(root, title);
    }

    private Book searchRec(BSTNode root, String title) {
        if (root == null) return null;
        
        if (root.book.title.equalsIgnoreCase(title)) return root.book;
        
        //Decide direction based on alphabetical order
        if (title.compareToIgnoreCase(root.book.title) < 0)
            return searchRec(root.left, title); //Go Left
        else
            return searchRec(root.right, title); //Go Right
    }
}