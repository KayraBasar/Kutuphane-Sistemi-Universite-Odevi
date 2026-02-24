 package datastructures2.pkg1.structures;

import datastructures2.pkg1.Book;

/*
 * BSTNODE CLASS
 * Represents a single node within the Binary Search Tree.
 * Each node contains:
 * 1. Data: A Book object.
 * 2. Pointers: References to the Left child (smaller titles) and Right child (larger titles).
 */
public class BSTNode {
    
    // The data payload of this node.
    // Made public to ensure the BST class can easily access the book details.
    public Book book;
    
    // References to child nodes.
    // left: Points to the subtree containing books alphabetically BEFORE this one.
    // right: Points to the subtree containing books alphabetically AFTER this one.
    public BSTNode left, right;

    /*
     * Constructor
     * Creates a new leaf node containing the specified book. Children are initialized to null by default.
     */
    public BSTNode(Book book) {
        this.book = book;
        this.left = null;
        this.right = null;
    }
}