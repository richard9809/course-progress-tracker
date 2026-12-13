package com.courseprogress.progress;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProgressTest {

    @ParameterizedTest(name = "{0} of {1} lessons -> {2}%")
    @CsvSource({
            "0, 0, 0",    // course with no lessons shows 0%
            "0, 4, 0",    // nothing done
            "1, 3, 33",   // rounds down, never up
            "2, 3, 66",   // rounds down, never up
            "1, 5, 20",
            "4, 5, 80",
            "3, 3, 100",  // 100% only when every lesson is done
            "199, 200, 99" // 99.5% must not round up to 100
    })
    void percentIsWholeNumberRoundedDown(int completed, int total, int expectedPercent) {
        assertThat(Progress.of(completed, total).percent()).isEqualTo(expectedPercent);
    }

    @org.junit.jupiter.api.Test
    void keepsTheCounts() {
        var progress = Progress.of(2, 4);

        assertThat(progress.completed()).isEqualTo(2);
        assertThat(progress.total()).isEqualTo(4);
    }
}
