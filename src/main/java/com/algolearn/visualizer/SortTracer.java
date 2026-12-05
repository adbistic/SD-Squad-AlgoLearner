package com.algolearn.visualizer;

import com.algolearn.model.Visualization;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Runs a sorting algorithm and records a snapshot ("step") after every
 * comparison or change, so the visualizer can replay it as an animation.
 */
public final class SortTracer {

    /** What happens in a step; decides the colours and the first word of the caption. */
    public enum Action {
        START("Start:"),
        COMPARE("Compare:"),
        SWAP("Swap:"),
        MOVE("Move:"),
        PIVOT("Pivot:"),
        DONE("Done!");

        private final String verb;

        Action(String verb) {
            this.verb = verb;
        }

        public String verb() {
            return verb;
        }
    }

    /**
     * One frame of the animation.
     *
     * @param values      the array at this moment
     * @param first       first highlighted index, or -1
     * @param second      second highlighted index, or -1
     * @param action      what is happening
     * @param sorted      positions that already hold their final value
     * @param description what is happening, in words
     */
    public record Step(int[] values, int first, int second, Action action, boolean[] sorted, String description) {
    }

    private final List<Step> steps = new ArrayList<>();
    private final int[] a;
    private final boolean[] sorted;

    private SortTracer(int[] input) {
        this.a = input.clone();
        this.sorted = new boolean[input.length];
    }

    public static List<Step> trace(Visualization type, int[] input) {
        if (!type.isSort()) {
            throw new IllegalArgumentException(type + " is not a sorting algorithm");
        }
        SortTracer tracer = new SortTracer(input);
        tracer.record(-1, -1, Action.START, "The array is not sorted yet. Press Play or Step.");
        switch (type) {
            case BUBBLE_SORT -> tracer.bubble();
            case SELECTION_SORT -> tracer.selection();
            case INSERTION_SORT -> tracer.insertion();
            case MERGE_SORT -> tracer.mergeSort(new int[input.length], 0, input.length - 1);
            case QUICK_SORT -> tracer.quickSort(0, input.length - 1);
            default -> throw new IllegalArgumentException(type + " is not a sorting algorithm");
        }
        Arrays.fill(tracer.sorted, true);
        tracer.record(-1, -1, Action.DONE, "The array is sorted.");
        return tracer.steps;
    }

    private void record(int first, int second, Action action, String description) {
        steps.add(new Step(a.clone(), first, second, action, sorted.clone(), description));
    }

    private void swap(int i, int j) {
        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }

    private void bubble() {
        int n = a.length;
        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - pass; j++) {
                record(j, j + 1, Action.COMPARE, "Is " + a[j] + " bigger than " + a[j + 1] + "?");
                if (a[j] > a[j + 1]) {
                    swap(j, j + 1);
                    swapped = true;
                    record(j, j + 1, Action.SWAP,
                            a[j + 1] + " is bigger than " + a[j] + ", so it moves to the right.");
                }
            }
            sorted[n - 1 - pass] = true;
            if (!swapped) {
                Arrays.fill(sorted, true);
                record(-1, -1, Action.MOVE, "No swaps in this pass, so the array is sorted. Stop early!");
                return;
            }
        }
    }

    private void selection() {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int min = i;
            for (int j = i + 1; j < n; j++) {
                record(min, j, Action.COMPARE, "Is " + a[j] + " smaller than the smallest so far, " + a[min] + "?");
                if (a[j] < a[min]) {
                    min = j;
                }
            }
            if (min != i) {
                swap(i, min);
                sorted[i] = true;
                record(i, min, Action.SWAP, a[i] + " is the smallest left, so it moves to position " + i + ".");
            } else {
                sorted[i] = true;
                record(i, -1, Action.MOVE, a[i] + " is already the smallest left, so it stays.");
            }
        }
    }

    private void insertion() {
        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            record(i, -1, Action.COMPARE, "Take " + key + " and slide it into the sorted part on its left.");
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];
                a[j] = key;
                record(j, j + 1, Action.SWAP, a[j + 1] + " is bigger than " + key + ", so it shifts right.");
                j--;
            }
            record(j + 1, -1, Action.MOVE, key + " is in place at position " + (j + 1) + ".");
        }
    }

    private void mergeSort(int[] buffer, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(buffer, left, mid);
        mergeSort(buffer, mid + 1, right);

        boolean finalMerge = left == 0 && right == a.length - 1;
        System.arraycopy(a, left, buffer, left, right - left + 1);
        int i = left;
        int j = mid + 1;
        for (int k = left; k <= right; k++) {
            if (j > right || (i <= mid && buffer[i] <= buffer[j])) {
                a[k] = buffer[i++];
            } else {
                a[k] = buffer[j++];
            }
            if (finalMerge) {
                sorted[k] = true;
            }
            record(k, -1, Action.MOVE, "Merge positions " + left + "–" + right + ": the next smallest is "
                    + a[k] + ", write it at position " + k + ".");
        }
    }

    private void quickSort(int low, int high) {
        if (low > high) {
            return;
        }
        if (low == high) {
            sorted[low] = true;
            return;
        }
        int pivot = a[high];
        record(high, -1, Action.PIVOT, "The last value, " + pivot + ", is the pivot.");
        int i = low - 1;
        for (int j = low; j < high; j++) {
            record(j, high, Action.COMPARE, "Is " + a[j] + " smaller than the pivot " + pivot + "?");
            if (a[j] < pivot) {
                i++;
                swap(i, j);
                record(i, j, Action.SWAP, a[i] + " is smaller, so it moves to the left side.");
            }
        }
        swap(i + 1, high);
        sorted[i + 1] = true;
        record(i + 1, high, Action.SWAP, "The pivot " + pivot + " goes to its final position " + (i + 1) + ".");
        quickSort(low, i);
        quickSort(i + 2, high);
    }
}
