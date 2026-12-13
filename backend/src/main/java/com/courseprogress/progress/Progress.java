package com.courseprogress.progress;

/**
 * A Student's Progress in a Course. The only place the percentage is computed: callers pass counts in,
 * never a percentage.
 */
public record Progress(int completed, int total, int percent) {

    public static Progress of(int completed, int total) {
        int percent = total == 0 ? 0 : (int) (completed * 100L / total);
        return new Progress(completed, total, percent);
    }
}
