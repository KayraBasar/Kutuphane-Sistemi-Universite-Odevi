package datastructures2.pkg1;

import datastructures2.pkg1.structures.LinkedList;


//MEMBER CLASS

//Represents a registered user/student in the library system.
//This class acts as a data container that holds the user's details and a history of the books they are currently borrowing.

public class Member {
    
    // Unique identifier for the member
    public int id;
    
    // The full name of the member.
    public String name;
    
    // A Linked List containing the Book objects this member has currently borrowed.
    public LinkedList<Book> borrowedBooks; 

    
    //Constructor
    //Initializes a new Member with a specific ID, Name and an empty Linked List to store future borrowed books.
     
    public Member(int id, String name) {
        this.id = id;
        this.name = name;
        // Initialize the list so we can immediately call .add() on it later without errors.
        this.borrowedBooks = new LinkedList<>();
    }
    

    //Returns a string representation of the Member for debugging or printing lists of members
    @Override
    public String toString() {
        return "Member ID: " + id + " | Name: " + name + " | Books Borrowed: " + borrowedBooks.size;
    }
}