package datastructures2.pkg1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;


//MAIN CLASS
//This class handles the Command Line Interface (CLI).
//It manages user input, displays the menu, and calls the appropriate methods in the LibraryManagementSystem to perform actions.
public class Main {
    
    // Pre-defined data arrays to populate the library with the inital data if no save file exists. These arrays hold 100 classic book titles and their authors.
    private static final String[] TITLES = {
        "Don Quixote", "Alice's Adventures in Wonderland", "The Adventures of Huckleberry Finn", "The Adventures of Tom Sawyer", "Treasure Island", 
        "Pride and Prejudice", "Wuthering Heights", "Jane Eyre", "Moby Dick", "The Scarlet Letter", 
        "Gulliver's Travels", "The Pilgrim's Progress", "A Christmas Carol", "David Copperfield", "A Tale of Two Cities", 
        "Little Women", "Great Expectations", "The Hobbit, or, There and Back Again", "Frankenstein, or, the Modern Prometheus", "Oliver Twist", 
        "Uncle Tom's Cabin", "Crime and Punishment", "Madame Bovary: Patterns of Provincial life", "The Return of the King", "Dracula", 
        "The Three Musketeers", "Brave New World", "War and Peace", "To Kill a Mockingbird", "The Wizard of Oz", 
        "Les Misérables", "The Secret Garden", "Animal Farm", "The Great Gatsby", "The Little Prince", 
        "The Call of the Wild", "20,000 Leagues Under the Sea", "Anna Karenina", "The Wind in the Willows", "The Picture of Dorian Gray", 
        "The Grapes of Wrath", "Sense and Sensibility", "The Last of the Mohicans", "Tess of the d'Urbervilles", "Harry Potter and the Sorcerer's Stone", 
        "Heidi", "Ulysses", "The Complete Sherlock Holmes", "The Count of Monte Cristo", "The Old Man and the Sea", 
        "The Lion, the Witch, and the Wardrobe", "The Hunchback of Notre Dame", "Pinocchio", "One Hundred Years of Solitude", "Ivanhoe", 
        "The Red Badge of Courage", "Anne of Green Gables", "Black Beauty", "Peter Pan", "A Farewell to Arms", 
        "The House of the Seven Gables", "Lord of the Flies", "The Prince and the Pauper", "A Portrait of the Artist as a Young Man", "Lord Jim", 
        "Harry Potter and the Chamber of Secrets", "The Red & the Black", "The Stranger", "The Trial", "Lady Chatterley's Lover", 
        "Kidnapped: The Adventures of David Balfour", "The Catcher in the Rye", "Fahrenheit 451", "A Journey to the Center of the Earth", "Vanity Fair", 
        "All Quiet on the Western Front", "Gone with the Wind", "My Ántonia", "Of Mice and Men", "The Vicar of Wakefield", 
        "A Connecticut Yankee in King Arthur's Court", "White Fang", "Fathers and Sons", "Doctor Zhivago", "The Decameron", 
        "Nineteen Eighty-Four", "The Jungle", "The Da Vinci Code", "Persuasion", "Mansfield Park", 
        "Candide", "For Whom the Bell Tolls", "Far from the Madding Crowd", "The Fellowship of the Ring", "The Return of the Native", 
        "Sons and Lovers", "Charlotte's Web", "The Swiss Family Robinson", "Bleak House", "Père Goriot"
    };

    private static final String[] AUTHORS = {
        "Miguel de Cervantes", "Lewis Carroll", "Mark Twain", "Mark Twain", "Robert Louis Stevenson", 
        "Jane Austen", "Emily Brontë", "Charlotte Brontë", "Herman Melville", "Nathaniel Hawthorne", 
        "Jonathan Swift", "John Bunyan", "Charles Dickens", "Charles Dickens", "Charles Dickens", 
        "Louisa May Alcott", "Charles Dickens", "J.R.R. Tolkien", "Mary Shelley", "Charles Dickens", 
        "Harriet Beecher Stowe", "Fyodor Dostoyevsky", "Gustave Flaubert", "J.R.R. Tolkien", "Bram Stoker", 
        "Alexandre Dumas", "Aldous Huxley", "Leo Tolstoy", "Harper Lee", "L. Frank Baum", 
        "Victor Hugo", "Frances Hodgson Burnett", "George Orwell", "F. Scott Fitzgerald", "Antoine de Saint-Exupéry", 
        "Jack London", "Jules Verne", "Leo Tolstoy", "Kenneth Grahame", "Oscar Wilde", 
        "John Steinbeck", "Jane Austen", "James Fenimore Cooper", "Thomas Hardy", "J.K. Rowling", 
        "Johanna Spyri", "James Joyce", "Arthur Conan Doyle", "Alexandre Dumas", "Ernest Hemingway", 
        "C.S. Lewis", "Victor Hugo", "Carlo Collodi", "Gabriel García Márquez", "Walter Scott", 
        "Stephen Crane", "L.M. Montgomery", "Anna Sewell", "J.M. Barrie", "Ernest Hemingway", 
        "Nathaniel Hawthorne", "William Golding", "Mark Twain", "James Joyce", "Joseph Conrad", 
        "J.K. Rowling", "Stendhal", "Albert Camus", "Franz Kafka", "D.H. Lawrence", 
        "Robert Louis Stevenson", "J.D. Salinger", "Ray Bradbury", "Jules Verne", "William Makepeace Thackeray", 
        "Erich Maria Remarque", "Margaret Mitchell", "Willa Cather", "John Steinbeck", "Oliver Goldsmith", 
        "Mark Twain", "Jack London", "Ivan Sergeevich Turgenev", "Boris Leonidovich Pasternak", "Giovanni Boccaccio", 
        "George Orwell", "Upton Sinclair", "Dan Brown", "Jane Austen", "Jane Austen", 
        "Voltaire", "Ernest Hemingway", "Thomas Hardy", "J.R.R. Tolkien", "Thomas Hardy", 
        "D.H. Lawrence", "E.B. White", "Johann David Wyss", "Charles Dickens", "Honoré de Balzac"
    };
    
    public static void main(String[] args) throws IOException {
        LibraryManagementSystem lib = new LibraryManagementSystem();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        
        System.out.println("Checking for previous data...");
        
        //Loads or Generates data needed for the system
        boolean loaded = lib.loadData();
        
        if (!loaded) {
            System.out.println("No save file found. Generating new library database...");
            int totalBooksAdded = 0;
            
            for (int i = 0; i < TITLES.length; i++) {
                int stock;
                if (TITLES[i].equalsIgnoreCase("Don Quixote")) {
                    stock = 1; 
                } else {
                    stock = 10 + (int)(Math.random() * 46); 
                }
                
                for (int j = 0; j < stock; j++) {
                    lib.addBook(TITLES[i], AUTHORS[i], false); 
                    totalBooksAdded++;
                }
            }
            lib.registerMember(1025, "Student User");
            lib.registerMember(2025, "Teammate One");
            System.out.println("Database Generated! Total Books: " + totalBooksAdded);
        } else {
            System.out.println("Previous session loaded successfully.");
        }

        boolean running = true;
        System.out.println("\n--- LIBRARY CLI STARTED ---");

        //MAIN MENU LOOP
        while (running) {
            System.out.println("\n1. Add Book | 2. Register Member | 3. Borrow | 4. Return | 5. Search | 6. Popular | 7. Undo | 8. RESET DATA | 9. Remove Book | 10. History | 0. Exit");
            System.out.print("Enter Choice: ");
            String input = reader.readLine();
            
            try {
                if (input.trim().isEmpty()) {
                    System.out.println(">> WRONG INPUT: Please enter a number.");
                    continue;
                }

                int choice = Integer.parseInt(input);
                switch (choice) {
                    case 1:
                        // Add Book
                        System.out.print("Title: "); String t = reader.readLine();
                        System.out.print("Author: "); String a = reader.readLine();
                        lib.addBook(t, a, true); 
                        break;
                    case 2:
                        // Register Member
                        System.out.print("ID: "); int mid = Integer.parseInt(reader.readLine());
                        System.out.print("Name: "); String n = reader.readLine();
                        lib.registerMember(mid, n);
                        break;
                    case 3:
                        // Borrow
                        System.out.print("Member ID: "); int mBorrow = Integer.parseInt(reader.readLine());
                        System.out.print("Book ID: "); int bBorrow = Integer.parseInt(reader.readLine());
                        lib.borrowBook(mBorrow, bBorrow);
                        break;
                    case 4:
                        // Return
                        System.out.print("Member ID: "); int mRet = Integer.parseInt(reader.readLine());
                        System.out.print("Book ID: "); int bRet = Integer.parseInt(reader.readLine());
                        lib.returnBook(mRet, bRet);
                        break;
                    case 5:
                        // Search
                        System.out.print("Search Title: "); String searchT = reader.readLine();
                        lib.searchBook(searchT);
                        break;
                    case 6: 
                        // Popular Books
                        lib.showPopularBooks(); 
                        break;
                    case 7: 
                        // Undo
                        lib.undoLastAction(); 
                        break;
                    case 8: 
                        // RESET
                        System.out.print("Are you sure you want to wipe all data? (yes/no): ");
                        String confirm = reader.readLine();
                        if (confirm.equalsIgnoreCase("yes")) {
                            lib.resetDatabase();
                            running = false; 
                        }
                        break;
                    case 9:
                        // Remove Book
                        System.out.print("Enter Book ID to Remove: ");
                        try {
                            int bRem = Integer.parseInt(reader.readLine());
                            lib.removeBook(bRem);
                        } catch (NumberFormatException e) {
                            System.out.println(">> ERROR: Invalid ID format.");
                        }
                        break;
                    case 10:
                        // Member History (Current Loans)
                        System.out.print("Enter Member ID to view history: ");
                        try {
                            int mHist = Integer.parseInt(reader.readLine());
                            lib.showMemberHistory(mHist);
                        } catch (NumberFormatException e) {
                            System.out.println(">> ERROR: Invalid ID format.");
                        }
                        break;
                    case 0: 
                        // Save & Exit
                        System.out.println("Saving data...");
                        lib.saveData(); 
                        running = false; 
                        break;
                    default: 
                        System.out.println(">> WRONG INPUT: Invalid menu option.");
                }
            } catch (NumberFormatException e) {
                System.out.println(">> WRONG INPUT: Please enter a valid number.");
            } catch (Exception e) {
                System.out.println(">> ERROR: An unexpected error occurred.");
                e.printStackTrace();
            }
        }
    }
}