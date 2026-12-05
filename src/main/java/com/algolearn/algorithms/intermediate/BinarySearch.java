package com.algolearn.algorithms.intermediate;

/**
 * Binary search: on a sorted array, look at the middle and throw away the half
 * that cannot contain the target. Repeat until found or nothing is left.
 */
public final class BinarySearch {

    private BinarySearch() {
    }

    /**
     * @param sorted an array sorted in ascending order
     * @return the index of {@code target}, or -1 if it is not there
     */
    public static int search(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;
        while (low <= high) {
            // Written this way instead of (low + high) / 2 to avoid integer overflow.
            int mid = low + (high - low) / 2;
            if (sorted[mid] == target) {
                return mid;
            } else if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }
}
