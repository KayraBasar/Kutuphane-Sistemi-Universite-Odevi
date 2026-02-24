package datastructures2.pkg1;

import datastructures2.pkg1.structures.BST;
import datastructures2.pkg1.structures.LinkedList;
import datastructures2.pkg1.structures.MaxHeap;
import datastructures2.pkg1.structures.Queue;
import datastructures2.pkg1.structures.HashTable;
import datastructures2.pkg1.structures.Node;
import datastructures2.pkg1.structures.Stack;
import java.io.*;

// LIBRARY MANAGEMENT SYSTEM

//This is the "Brain" of the application. It manages all the data structures and business logic (Borrowing, Returning, Searching, Saving/Loading).

public class LibraryManagementSystem {
    
    // --- DATA STRUCTURES ---
    // HashTable: Maps Book ID -> Book Object (For O(1) fast lookup)
    private HashTable<Book> bookById;
    
    // HashTable: Maps Member ID -> Member Object (For O(1) fast lookup)
    private HashTable<Member> memberById;
    
    // HashTable: Maps Book ID -> Queue of Members waiting for that book
    // Using a Queue ensures "First Come, First Served" fairness.
    private HashTable<Queue<Member>> waitlists;
    
    // Stack: Stores history of actions ("BORROW:1:101") to allow Undo functionality.
    // LIFO (Last In, First Out) is perfect for undoing the most recent action.
    private Stack<String> undoStack;
    
    // BST (Binary Search Tree): Stores Books sorted by Title to allow partial searching.
    private BST catalogBST;
    
    // MaxHeap: Stores Books based on 'borrowCount'. The most popular book is always at the root.
    private MaxHeap popularityHeap;

    //SYSTEM CONSTANTS
    private final long STUDENT_ID = 244101025L; 
    private int bookIdCounter;
    private final String DB_FILE = "library_data.txt"; // The file where data is saved

    
    //Constructor: Initializes all empty data structures. Sets the starting Book ID based on the student number (Last 4 digits).
    public LibraryManagementSystem() {
        bookById = new HashTable<>(5000);
        memberById = new HashTable<>(500);
        waitlists = new HashTable<>(1000);
        undoStack = new Stack<>();
        catalogBST = new BST();
        popularityHeap = new MaxHeap(5000);

        this.bookIdCounter = (int)(STUDENT_ID % 10000); 
        System.out.println("System Initialized. Book IDs start from: " + bookIdCounter);
    }
    

    //Searches for books containing the query string in their title.
    //Uses the BST (Binary Search Tree) for efficient string matching.
    
    public void searchBook(String query) {
        LinkedList<Book> results = catalogBST.findContaining(query);
        
        if (results.size == 0) { 
            System.out.println("No books found containing: '" + query + "'"); 
            return; 
        }

        System.out.println("\n========== SEARCH RESULTS: '" + query + "' ==========");
        Node<Book> current = results.head;
        while (current != null) {
            String currentTitle = current.data.title;
            String currentAuthor = current.data.author;
            int totalStock = 0;
            int availableStock = 0;
            int suggestedId = -1;
            int waitlistId = -1;

            // Iterate through duplicates (books with same title but different IDs) to calculate total stock vs available stock.
            while (current != null && current.data.title.equalsIgnoreCase(currentTitle)) {
                totalStock++;
                if (current.data.isAvailable) { 
                    availableStock++; 
                    suggestedId = current.data.id; 
                }
                waitlistId = current.data.id; 
                current = current.next;
            }

            System.out.println(" > " + currentTitle);
            System.out.println("   Author: " + currentAuthor);
            System.out.println("   Stock:  " + availableStock + " / " + totalStock + " Available");
            
            // Suggest an ID to borrow if available or an ID to join the waitlist if not.
            if (availableStock > 0) 
                System.out.println("   [AVAILABLE] Use ID: " + suggestedId);
            else 
                System.out.println("   [OUT OF STOCK] Join Waitlist ID: " + waitlistId);
            System.out.println("---------------------------------------------");
        }
        System.out.println("=============================================\n");
    }

    //FILE I/O METHODS

    //Loads the library state from 'library_data.txt' line by line.
    //Reconstructs objects (Book, Member, Loan, Waitlist) and inserts them back into the HashTables, BST, and Heap.
    //returns true if file existed and loaded, false otherwise.
    
    public boolean loadData() {
        File f = new File(DB_FILE);
        if (!f.exists()) return false; 

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|"); 
                String type = parts[0];

                if (type.equals("BOOK")) {
                    // Recreate Book
                    int id = Integer.parseInt(parts[1]);
                    String title = parts[2];
                    String author = parts[3];
                    int borrows = Integer.parseInt(parts[4]);
                    boolean avail = Boolean.parseBoolean(parts[5]);

                    Book b = new Book(id, title, author);
                    b.borrowCount = borrows;
                    b.isAvailable = avail;

                    // Insert into structures
                    bookById.put(id, b);
                    catalogBST.insert(b);
                    popularityHeap.insert(b);
                    
                    // Update ID counter so we don't reuse old IDs
                    if (id >= bookIdCounter) bookIdCounter = id + 1;

                } else if (type.equals("MEMBER")) {
                    // Recreate Member
                    int id = Integer.parseInt(parts[1]);
                    String name = parts[2];
                    Member m = new Member(id, name);
                    memberById.put(id, m);

                } else if (type.equals("LOAN")) {
                    // Recreate Borrow link
                    int mId = Integer.parseInt(parts[1]);
                    int bId = Integer.parseInt(parts[2]);
                    Member m = memberById.get(mId);
                    Book b = bookById.get(bId);
                    if (m != null && b != null) {
                        m.borrowedBooks.add(b);
                        b.isAvailable = false; 
                    }
                } else if (type.equals("WAITLIST")) {
                    // Recreate Waitlist Queue
                    int bId = Integer.parseInt(parts[1]);
                    int mId = Integer.parseInt(parts[2]);
                    Member m = memberById.get(mId);
                    if (m != null) {
                        Queue<Member> q = waitlists.get(bId);
                        if (q == null) { q = new Queue<>(); waitlists.put(bId, q); }
                        q.enqueue(m);
                    }
                }
            }
            System.out.println(">> DATA LOADED SUCCESSFULLY FROM " + DB_FILE);
            return true;
        } catch (IOException e) {
            System.out.println(">> Error loading data: " + e.getMessage());
            return false;
        }
    }

    // Saves the current state of the library to 'library_data.txt'.
    // Iterates through all HashTables to write Books, Members, Loans, and Waitlists to disk.
    public void saveData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DB_FILE))) {
            //1. Writes all of the Books
            LinkedList<Book> allBooks = bookById.getAll();
            Node<Book> bNode = allBooks.head;
            while (bNode != null) {
                Book b = bNode.data;
                bw.write("BOOK|" + b.id + "|" + b.title + "|" + b.author + "|" + b.borrowCount + "|" + b.isAvailable);
                bw.newLine();
                bNode = bNode.next;
            }

            //2. Writes all of the Members & their Loans
            LinkedList<Member> allMembers = memberById.getAll();
            Node<Member> mNode = allMembers.head;
            while (mNode != null) {
                Member m = mNode.data;
                bw.write("MEMBER|" + m.id + "|" + m.name);
                bw.newLine();

                // Writes the loans for this member
                Node<Book> loanNode = m.borrowedBooks.head;
                while (loanNode != null) {
                    bw.write("LOAN|" + m.id + "|" + loanNode.data.id);
                    bw.newLine();
                    loanNode = loanNode.next;
                }
                mNode = mNode.next;
            }

            //3. Writes the Waitlists
            bNode = allBooks.head;
            while (bNode != null) {
                int bId = bNode.data.id;
                Queue<Member> q = waitlists.get(bId);
                if (q != null && !q.isEmpty()) {
                    LinkedList<Member> waitMembers = q.getAll();
                    Node<Member> wmNode = waitMembers.head;
                    while (wmNode != null) {
                        bw.write("WAITLIST|" + bId + "|" + wmNode.data.id);
                        bw.newLine();
                        wmNode = wmNode.next;
                    }
                }
                bNode = bNode.next;
            }
            System.out.println(">> DATA SAVED SUCCESSFULLY TO " + DB_FILE);
        } catch (IOException e) {
            System.out.println(">> Error saving data: " + e.getMessage());
        }
    }
    
  
    // Deletes the save file to allow a fresh start.
    public void resetDatabase() {
        File f = new File(DB_FILE);
        if (f.exists()) {
            f.delete(); 
            System.out.println(">> SUCCESS: Database wiped. System will exit. Please restart to regenerate fresh data.");
        } else {
            System.out.println(">> Database is already clean.");
        }
    }

    
    //CORE LOGIC METHODS
    //Creates a new Book and adds it to the HashTable, BST, and Heap.
    public void addBook(String title, String author, boolean verbose) {
        int id = bookIdCounter++;
        Book newBook = new Book(id, title, author);
        
        // Add to all data structures
        bookById.put(id, newBook);      
        catalogBST.insert(newBook);     
        popularityHeap.insert(newBook); 
        
        if (verbose) {
            undoStack.push("ADD_BOOK:" + id);
            System.out.println("Success: Added " + newBook);
        }
    }
    
    
    //Removes a book from the library.
    //THIS METHOD CONTAINS THE CRITICAL REMOVAL DECISION LOGIC.
    //bookId is the ID of the book to be removed.
    public void removeBook(int bookId) {
        Book book = bookById.get(bookId);
        
        //REMOVAL LOGIC
        //Checks if the book is there. It is not possible remove a book that isn't in the database.
        if (book == null) {
            System.out.println(">> ERROR: Cannot remove. Book ID " + bookId + " not found.");
            return;
        }

        // this code checks if the book is currently checked out by a member.
        // removing a borrowed book would corrupt the member's history and make return impossible.
        if (!book.isAvailable) {
            System.out.println(">> ERROR: Cannot remove '" + book.title + "'. It is currently borrowed by a member.");
            return;
        }

        // If there are members waiting for this book, we must decide what to do.
        // Here, we decide to warn the admin and clear the waitlist, as the book is leaving the system.
        Queue<Member> queue = waitlists.get(bookId);
        if (queue != null && !queue.isEmpty()) {
            //Uses getSize() instead of .size to prevent compilation error
            System.out.println(">> WARNING: Removing this book will cancel the waitlist for " + queue.getSize() + " members.");
            waitlists.remove(bookId); // Decision: Delete the waitlist associated with this book.
        }
        
        //REMOVAL EXECUTION
        //Removes from HashTable (Stops the the ID Lookup)
        bookById.remove(bookId);

        //Remove from BST (Stops the Title Search)
        //This relies on the BST delete method to maintain tree structure.
        catalogBST.delete(book);

        //Remove from Popularity Heap
        //Note: Normally Standard Heaps don't support efficient arbitrary removal. 
        //For this project, removing from Search (BST) and Lookup (Hash) is sufficient.
        
        System.out.println("Success: '" + book.title + "' (ID: " + bookId + ") has been removed from the system.");
    }

 
    //Registers a new Member into the system.
    public void registerMember(int id, String name) {
        Member newMember = new Member(id, name);
        memberById.put(id, newMember);
        undoStack.push("ADD_MEMBER:" + id);
        System.out.println("Success: Registered Member " + name + " (ID: " + id + ")");
    }

    
    //Handles the Borrowing process.
    //If book available -> Borrow it.
    //If book NOT available -> Add Member to Waitlist Queue.
    public void borrowBook(int memberId, int bookId) {
        Member mem = memberById.get(memberId);
        Book book = bookById.get(bookId);

        if (mem == null) { System.out.println(">> ERROR: Member ID " + memberId + " not registered."); return; }
        if (book == null) { System.out.println(">> ERROR: Book ID " + bookId + " does not exist."); return; }

        if (book.isAvailable) {
            // Successful Borrow
            book.isAvailable = false;
            book.borrowCount++;          
            mem.borrowedBooks.add(book);
            
            //Log for Undo
            undoStack.push("BORROW:" + memberId + ":" + bookId);
            System.out.println("Success: " + mem.name + " borrowed " + book.title);
        } else {
            //Add to Waitlist
            Queue<Member> queue = waitlists.get(bookId);
            if (queue == null) { queue = new Queue<>(); waitlists.put(bookId, queue); }
            queue.enqueue(mem); 
            
            //Log for Undo
            undoStack.push("WAITLIST:" + memberId + ":" + bookId);
            System.out.println("Book unavailable. " + mem.name + " added to Waitlist.");
        }
    }

    
    //Handles the Return process with Auto-Transfer Logic.
    //If Waitlist is empty -> Simply return the book.
    //If Waitlist has people -> Instantly give the book to the next person in Queue.
    public void returnBook(int memberId, int bookId) {
        Member mem = memberById.get(memberId);
        Book book = bookById.get(bookId);

        if (mem == null) { System.out.println(">> ERROR: Member ID " + memberId + " not registered."); return; }
        if (book == null) { System.out.println(">> ERROR: Book ID " + bookId + " does not exist."); return; }

        boolean removed = mem.borrowedBooks.remove(book);
        if (removed) {
            //Check Waitlist IMMEDIATELY
            Queue<Member> queue = waitlists.get(bookId);
            
            if (queue != null && !queue.isEmpty()) {
                //AUTO-TRANSFER SCENARIO
                Member nextMember = queue.dequeue();
                
                //Assign to next person immediately
                nextMember.borrowedBooks.add(book);
                book.isAvailable = false; // Remains checked out
                book.borrowCount++; 
                
                System.out.println("Returned: " + book.title);
                System.out.println(">> WAITLIST ALERT: " + nextMember.name + " automatically borrowed " + book.title);
                
                //Push SPECIAL Undo Action that covers both the return and the automatic borrow
                undoStack.push("AUTO_TRANSFER:" + memberId + ":" + nextMember.id + ":" + bookId);
                
            } else {
                //NORMAL RETURN SCENARIO
                book.isAvailable = true;
                undoStack.push("RETURN:" + memberId + ":" + bookId);
                System.out.println("Returned: " + book.title);
            }
        } else {
            System.out.println(">> ERROR: Member " + mem.name + " does not have this book.");
        }
    }

    
    //Uses the MaxHeap to print the top 5 most popular (most borrowed) books.
    public void showPopularBooks() {
        popularityHeap.printTopN(5);
    }
    
    //Option 10: Show Member History
    //Prints the books currently currently borrowed by a specific member.
    public void showMemberHistory(int memberId) {
        Member mem = memberById.get(memberId);
        
        if (mem == null) {
            System.out.println(">> ERROR: Member ID " + memberId + " not registered.");
            return;
        }

        System.out.println("\n=== CURRENT LOANS FOR: " + mem.name + " (ID: " + mem.id + ") ===");
        
        if (mem.borrowedBooks.size == 0) {
            System.out.println(">> No books currently borrowed.");
        } else {
            Node<Book> current = mem.borrowedBooks.head;
            while (current != null) {
                System.out.println(" - [ID: " + current.data.id + "] " + current.data.title);
                current = current.next;
            }
        }
        System.out.println("=================================================");
    }
    
    //Reverses the last action performed by the user.
    //Supports undoing: Borrow, Return, Waitlist Join, and Auto-Transfers.
    public void undoLastAction() {
        if (undoStack.isEmpty()) { System.out.println("Nothing to undo."); return; }
        
        String action = undoStack.pop();
        System.out.println("Undoing: " + action);
        
        String[] parts = action.split(":");
        String command = parts[0];
        
        if (command.equals("BORROW")) {
            // Undo Borrow: Take book back from member
            int mId = Integer.parseInt(parts[1]);
            int bId = Integer.parseInt(parts[2]);
            Book b = bookById.get(bId);
            Member m = memberById.get(mId);
            if (b != null && m != null) {
                m.borrowedBooks.remove(b);
                b.isAvailable = true;
                if (b.borrowCount > 0) b.borrowCount--; 
                System.out.println("Success: Undo Borrow complete for " + b.title);
            }
            
        } else if (command.equals("AUTO_TRANSFER")) {
            //Undo Auto-Transfer: Complex logic
            //1. Take book from New Guy. 
            //2. Put New Guy back at FRONT of Queue. 
            //3. Give book back to Old Guy.
            int oldOwnerId = Integer.parseInt(parts[1]);
            int newOwnerId = Integer.parseInt(parts[2]);
            int bId = Integer.parseInt(parts[3]);
            
            Member oldOwner = memberById.get(oldOwnerId);
            Member newOwner = memberById.get(newOwnerId);
            Book b = bookById.get(bId);
            
            if (oldOwner != null && newOwner != null && b != null) {
                //1. Remove from New Owner
                newOwner.borrowedBooks.remove(b);
                if (b.borrowCount > 0) b.borrowCount--; 
                
                //2. Put New Owner back at FRONT of Queue
                Queue<Member> q = waitlists.get(bId);
                if (q == null) { q = new Queue<>(); waitlists.put(bId, q); }
                q.addFirst(newOwner); 
                
                //3. Give back to Old Owner
                oldOwner.borrowedBooks.add(b);
                b.isAvailable = false;
                
                System.out.println("Success: Undo Transfer.");
                System.out.println(b.title + " returned to " + oldOwner.name);
                System.out.println(newOwner.name + " pushed back to FRONT of waitlist.");
            }
            
        } else if (command.equals("WAITLIST")) {
            // Undo Waitlist: Remove member from Queue
            int mId = Integer.parseInt(parts[1]);
            int bId = Integer.parseInt(parts[2]);
            Member m = memberById.get(mId);
            Queue<Member> queue = waitlists.get(bId);
            if (queue != null && m != null) {
                boolean removed = queue.remove(m); 
                if (removed) System.out.println("Success: Removed " + m.name + " from the waitlist.");
                else System.out.println("Error: Member was not found in the waitlist.");
            }
        } else if (command.equals("RETURN")) {
            // Undo Return: Give book back to member (if it is still available)
            int mId = Integer.parseInt(parts[1]);
            int bId = Integer.parseInt(parts[2]);
            Book b = bookById.get(bId);
            Member m = memberById.get(mId);
            if (b != null && m != null) {
                if (b.isAvailable) {
                    b.isAvailable = false;
                    m.borrowedBooks.add(b);
                    System.out.println("Success: Undo Return complete.");
                } else {
                    System.out.println("Error: Cannot Undo Return. Book already taken.");
                }
            }
        } else if (command.equals("ADD_MEMBER")) {
            // Undo Member Registration
            int mId = Integer.parseInt(parts[1]);
            memberById.remove(mId); 
            System.out.println("Success: Removed Member ID " + mId);
        } else if (command.equals("ADD_BOOK")) {
            System.out.println("Undo Add Book not implemented for safety.");
        }
    }
}