package com.algolearn.algorithms.intermediate;

/**
 * Merge sort: split the array in half, sort each half, then merge the two
 * sorted halves together. A classic "divide and conquer" algorithm.
 */
public final class MergeSort {

    private MergeSort() {
    }

    /** Sorts {@code array} in place in ascending order. */
    public static void sort(int[] array) {
        if (array.length < 2) {
            return;
        }
        int[] buffer = new int[array.length];
        sort(array, buffer, 0, array.length - 1);
    }

    private static void sort(int[] array, int[] buffer, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        sort(array, buffer, left, mid);
        sort(array, buffer, mid + 1, right);
        merge(array, buffer, left, mid, right);
    }

    private static void merge(int[] array, int[] buffer, int left, int mid, int right) {
        System.arraycopy(array, left, buffer, left, right - left + 1);
        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            // "<=" keeps equal values in their original order (stable sort).
            if (buffer[i] <= buffer[j]) {
                array[k++] = buffer[i++];
            } else {
                array[k++] = buffer[j++];
            }
        }
        while (i <= mid) {
            array[k++] = buffer[i++];
        }
        while (j <= right) {
            array[k++] = buffer[j++];
        }
    }
}
