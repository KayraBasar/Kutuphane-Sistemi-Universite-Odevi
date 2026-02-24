package datastructures2.pkg1;

//BOOK CLASS

//Represents a single book entity in the library.

/* This class serves as the payload for our various data structures:
* It is stored in the HashTable (by ID).
* It is sorted in the BST (by Title).
* It is ranked in the MaxHeap (by borrowCount). 
*/

public class Book {
    
    // Unique identifier for the book. 
    // Used as the Key in the HashTable for O(1) retrieval.
    public int id;
    
    // The title of the book. 
    // Used for searching in the BST.
    public String title;
    
    // The author of the book.
    public String author;
    
    // Status flag:
    // true  = The book is on the shelf and can be borrowed.
    // false = The book is currently checked out (or in the process of transfer).
    public boolean isAvailable;
    
    // Popularity Metric:
    // Increments every time the book is borrowed.
    // This value is used by the MaxHeap to determine the "Top 5 Popular Books".
    public int borrowCount;

    
    //Initializes a new Book object.
    //By default, a new book is available and has 0 borrows.
    public Book(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        
        // Default state: Available for borrowing
        this.isAvailable = true;
        
        // Default popularity: 0
        this.borrowCount = 0;
    }


    //Returns a formatted string describing the book's current state for printing search results or status updates to the console.
    @Override
    public String toString() {
        return "[ID: " + id + "] " + title + " by " + author + (isAvailable ? " (Available)" : " (Checked Out)");
    }
}