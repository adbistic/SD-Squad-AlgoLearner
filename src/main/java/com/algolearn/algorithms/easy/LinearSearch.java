package com.algolearn.algorithms.easy;

/**
 * Linear search: check every element from left to right until the target is found.
 */
public final class LinearSearch {

    private LinearSearch() {
    }

    /**
     * @return the index of {@code target} in {@code array}, or -1 if it is not there
     */
    public static int search(int[] array, int target) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == target) {
                return i;
            }
        }
        return -1;
    }
}
