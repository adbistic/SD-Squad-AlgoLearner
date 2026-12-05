package com.algolearn.algorithms.easy;

/**
 * Bubble sort: repeatedly swap neighbours that are in the wrong order.
 * After each pass the largest remaining value has "bubbled" to the end.
 */
public final class BubbleSort {

    private BubbleSort() {
    }

    /** Sorts {@code array} in place in ascending order. */
    public static void sort(int[] array) {
        int n = array.length;
        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - pass; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                    swapped = true;
                }
            }
            // No swaps means the array is already sorted, so we can stop early.
            if (!swapped) {
                return;
            }
        }
    }
}
