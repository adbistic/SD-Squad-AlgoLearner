package com.algolearn.algorithms;

import com.algolearn.algorithms.intermediate.BinarySearch;
import com.algolearn.algorithms.intermediate.InsertionSort;
import com.algolearn.algorithms.intermediate.MergeSort;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IntermediateAlgorithmsTest {

    @Test
    void binarySearchFindsEveryElement() {
        int[] sorted = {1, 3, 5, 7, 9, 11, 13};
        for (int i = 0; i < sorted.length; i++) {
            assertEquals(i, BinarySearch.search(sorted, sorted[i]));
        }
    }

    @Test
    void binarySearchReturnsMinusOneWhenMissing() {
        int[] sorted = {1, 3, 5, 7};
        assertEquals(-1, BinarySearch.search(sorted, 4));
        assertEquals(-1, BinarySearch.search(sorted, 0));
        assertEquals(-1, BinarySearch.search(sorted, 100));
        assertEquals(-1, BinarySearch.search(new int[0], 1));
    }

    @Test
    void insertionSortSortsAscending() {
        int[] array = {12, 11, 13, 5, 6, 5};
        InsertionSort.sort(array);
        assertArrayEquals(new int[] {5, 5, 6, 11, 12, 13}, array);
    }

    @Test
    void mergeSortMatchesJavaSortOnRandomData() {
        Random random = new Random(42);
        for (int round = 0; round < 50; round++) {
            int[] array = random.ints(random.nextInt(40), -100, 100).toArray();
            int[] expected = array.clone();
            Arrays.sort(expected);
            MergeSort.sort(array);
            assertArrayEquals(expected, array);
        }
    }
}
