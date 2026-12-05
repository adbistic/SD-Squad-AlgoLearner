package com.algolearn.visualizer;

import com.algolearn.model.Visualization;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortTracerTest {

    @ParameterizedTest
    @EnumSource(value = Visualization.class,
            names = {"BUBBLE_SORT", "SELECTION_SORT", "INSERTION_SORT", "MERGE_SORT", "QUICK_SORT"})
    void traceStartsUnsortedAndEndsSorted(Visualization type) {
        int[] input = {9, 4, 7, 1, 8, 2, 2, 6};
        int[] expected = input.clone();
        Arrays.sort(expected);

        List<SortTracer.Step> steps = SortTracer.trace(type, input);

        assertTrue(steps.size() > 2, "should record intermediate steps");
        assertArrayEquals(input, steps.get(0).values(), "first step is the original array");
        SortTracer.Step last = steps.get(steps.size() - 1);
        assertArrayEquals(expected, last.values(), "last step is sorted");
        assertEquals(SortTracer.Action.DONE, last.action());
        for (boolean sorted : last.sorted()) {
            assertTrue(sorted, "every bar is green at the end");
        }
        assertArrayEquals(new int[] {9, 4, 7, 1, 8, 2, 2, 6}, input, "input must not be modified");
    }

    @ParameterizedTest
    @EnumSource(value = Visualization.class,
            names = {"BUBBLE_SORT", "SELECTION_SORT", "INSERTION_SORT", "MERGE_SORT", "QUICK_SORT"})
    void sortedBarsNeverChangeAgain(Visualization type) {
        List<SortTracer.Step> steps = SortTracer.trace(type, new int[] {5, 3, 9, 1, 7, 2, 8});
        int[] finalValues = steps.get(steps.size() - 1).values();
        for (SortTracer.Step step : steps) {
            for (int i = 0; i < finalValues.length; i++) {
                if (step.sorted()[i]) {
                    assertEquals(finalValues[i], step.values()[i], "a green bar must already be in its final place");
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = Visualization.class, names = {"NONE", "GRAPH_SEARCH", "DIJKSTRA"})
    void onlySortsCanBeTraced(Visualization type) {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> SortTracer.trace(type, new int[] {2, 1}));
    }
}
