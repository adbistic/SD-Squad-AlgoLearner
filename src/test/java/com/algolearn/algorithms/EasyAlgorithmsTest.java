package com.algolearn.algorithms;

import com.algolearn.algorithms.easy.BubbleSort;
import com.algolearn.algorithms.easy.LinearSearch;
import com.algolearn.algorithms.easy.SelectionSort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EasyAlgorithmsTest {

    @Test
    void linearSearchFindsFirstMatch() {
        assertEquals(2, LinearSearch.search(new int[] {7, 3, 9, 9}, 9));
    }

    @Test
    void linearSearchReturnsMinusOneWhenMissing() {
        assertEquals(-1, LinearSearch.search(new int[] {1, 2, 3}, 42));
        assertEquals(-1, LinearSearch.search(new int[0], 1));
    }

    @Test
    void bubbleSortSortsAscending() {
        int[] array = {5, 1, 4, 2, 8, 2};
        BubbleSort.sort(array);
        assertArrayEquals(new int[] {1, 2, 2, 4, 5, 8}, array);
    }

    @Test
    void bubbleSortHandlesEdgeCases() {
        int[] empty = {};
        BubbleSort.sort(empty);
        assertArrayEquals(new int[] {}, empty);

        int[] sorted = {1, 2, 3};
        BubbleSort.sort(sorted);
        assertArrayEquals(new int[] {1, 2, 3}, sorted);
    }

    @Test
    void selectionSortSortsAscending() {
        int[] array = {64, 25, 12, 22, 11, -3};
        SelectionSort.sort(array);
        assertArrayEquals(new int[] {-3, 11, 12, 22, 25, 64}, array);
    }
}
