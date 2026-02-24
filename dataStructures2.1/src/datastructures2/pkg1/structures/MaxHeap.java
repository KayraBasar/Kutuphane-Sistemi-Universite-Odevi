package datastructures2.pkg1.structures;

import datastructures2.pkg1.Book;

/*
 *MAX HEAP CLASS
 *A Priority Queue data structure implemented as a binary heap array.
 * Purpose:
 * -Efficiently tracks the "Most Popular" books.
 * -The book with the HIGHEST 'borrowCount' always floats to the top (root).
 * -Insertion takes O(log n) time.
 */
public class MaxHeap {
    
    // Array to store the Heap elements (Books).
    // We use an array because Heaps are "Complete Binary Trees", so we can map parent/child relationships using simple math indices.
    private Book[] heap;
    
    // Current number of elements in the heap.
    private int size;
    
    // Maximum number of elements the heap can hold.
    private int capacity;

    /*
     *Constructor
     *Initializes the heap with a fixed capacity.
     *capacity: Maximum size of the heap.
     */
    public MaxHeap(int capacity) {
        this.capacity = capacity;
        this.size = 0;
        this.heap = new Book[capacity];
    }

    /*
     * Calculates the index of the parent node.
     * Formula: (i - 1) / 2
     */
    private int parent(int i) { return (i - 1) / 2; }

    /*
     *Inserts a new Book into the Heap.
     * Algorithm:
     * 1.Add the book to the very bottom (end of array).
     * 2."Bubble Up" (or Swim): Compare with parent. If child > parent, swap.
     * 3.Repeat until the max-heap property is restored.
     *book: The book to track.
     */
    public void insert(Book book) {
        if (size == capacity) {
            System.out.println("Heap overflow");
            return;
        }
        
        //1.Insert at the end
        heap[size] = book;
        int current = size;
        size++;

        //2.Bubble Up Logic
        //While not root AND Current Book is more popular than Parent Book
        while (current != 0 && heap[parent(current)].borrowCount < heap[current].borrowCount) {
            swap(current, parent(current));
            current = parent(current);
        }
    }

    /*
     *Displays the Top N most popular books.
     * * Strategy:
     * Since extracting items from the heap would destroy it, we create a TEMPORARY copy of the array and sort it manually to show the top items without affecting the main data structure.
     * n: Number of top books to show (for example 5).
     */
    public void printTopN(int n) {
        System.out.println("--- Top Popular Books ---");
        
        //1. Create a copy of the current heap data
        Book[] temp = new Book[size];
        for(int i=0; i<size; i++) temp[i] = heap[i];
        
        //2. Sort the copy descendingly (using Bubble Sort here for simplicity)
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                //If current has FEWER borrows than next, swap them (Descending Order)
                if (temp[j].borrowCount < temp[j+1].borrowCount) {
                    Book t = temp[j];
                    temp[j] = temp[j+1];
                    temp[j+1] = t;
                }
            }
        }
        
        //3. Print the top N (or fewer if size < n)
        int count = (n < size) ? n : size;
        for(int i=0; i<count; i++) {
            System.out.println((i+1) + ". " + temp[i].title + " (Borrows: " + temp[i].borrowCount + ")");
        }
    }

    //Swaps two elements in the array.
    private void swap(int i, int j) {
        Book temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}