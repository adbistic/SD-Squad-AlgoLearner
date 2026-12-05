package com.algolearn.algorithms.intermediate;

/**
 * Insertion sort: grow a sorted section on the left, inserting each new value
 * into its correct place - like sorting playing cards in your hand.
 */
public final class InsertionSort {

    private InsertionSort() {
    }

    /** Sorts {@code array} in place in ascending order. */
    public static void sort(int[] array) {
        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;
            // Shift bigger values one step right to make room for key.
            while (j >= 0 && array[j] > key) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
    }
}
