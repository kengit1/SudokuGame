package Model;

import java.util.Iterator;

public class PermutationIterator implements Iterator<int[]>{
    private int[] current;
    private boolean hasNext = true;
    private final int size;

    public PermutationIterator(int size) {
        this.size = size;
        this.current = new int[size];
        // Initialize all with 1 (since sudoku numbers are 1-9)
        for (int i = 0; i < size; i++) {
            current[i] = 1;
        }
    }

    @Override
    public boolean hasNext() {
        return hasNext;
    }

    @Override
    public int[] next() {
        // Return a copy of the current state because arrays are mutable references
        int[] result = current.clone();

        // Prepare the next state
        prepareNext();
        return result;
    }

    // Logic to increment the combination like a counter (base 9)
    // e.g., [1,1] -> [2,1] ... -> [9,1] -> [1,2] ...
    private void prepareNext() {
        int i = 0;
        while (i < size) {
            current[i]++;
            if (current[i] > 9) {
                current[i] = 1; // Reset this digit
                i++; // Carry over to next digit
            } else {
                return; // Increment successful
            }
        }
        // If we overflowed the last digit, we are done
        hasNext = false;
    }
}
