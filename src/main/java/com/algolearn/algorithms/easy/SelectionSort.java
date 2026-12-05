package com.algolearn.algorithms.easy;

/**
 * Selection sort: find the smallest remaining value and move it to the front.
 */
public final class SelectionSort {

    private SelectionSort() {
    }

    /** Sorts {@code array} in place in ascending order. */
    public static void sort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (array[j] < array[minIndex]) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                int temp = array[i];
                array[i] = array[minIndex];
                array[minIndex] = temp;
            }
        }
    }
}
