package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.functions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SleepTrackerAppTest {

    private List<SleepingSession> testSessions;

    @BeforeEach
    void setUp() {
        testSessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 15),
                        LocalDateTime.of(2025, 10, 2, 7, 30),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 23, 50),
                        LocalDateTime.of(2025, 10, 3, 6, 40),
                        SleepQuality.NORMAL
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 14, 10),
                        LocalDateTime.of(2025, 10, 3, 15, 0),
                        SleepQuality.NORMAL
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 23, 40),
                        LocalDateTime.of(2025, 10, 4, 8, 0),
                        SleepQuality.BAD
                )
        );
    }

    // === TotalSessionsFunction Tests ===

    @Test
    @DisplayName("TotalSessionsFunction: подсчёт количества сессий")
    void totalSessionsFunction_shouldReturnCorrectCount() {
        TotalSessionsFunction function = new TotalSessionsFunction();
        SleepAnalysisResult result = function.apply(testSessions);
        assertEquals(4L, result.getValue());
    }

    @Test
    @DisplayName("TotalSessionsFunction: пустой список возвращает 0")
    void totalSessionsFunction_emptyList_shouldReturnZero() {
        TotalSessionsFunction function = new TotalSessionsFunction();
        SleepAnalysisResult result = function.apply(Collections.emptyList());
        assertEquals(0L, result.getValue());
    }

    // === MinDurationFunction Tests ===

    @Test
    @DisplayName("MinDurationFunction: минимальная продолжительность")
    void minDurationFunction_shouldReturnMinDuration() {
        MinDurationFunction function = new MinDurationFunction();
        SleepAnalysisResult result = function.apply(testSessions);
        assertEquals(50L, result.getValue());
    }

    @Test
    @DisplayName("MinDurationFunction: одна сессия")
    void minDurationFunction_singleSession_shouldReturnItsDuration() {
        MinDurationFunction function = new MinDurationFunction();
        List<SleepingSession> single = Collections.singletonList(testSessions.get(0));
        SleepAnalysisResult result = function.apply(single);
        assertEquals(495L, result.getValue());
    }

    // === MaxDurationFunction Tests ===

    @Test
    @DisplayName("MaxDurationFunction: максимальная продолжительность")
    void maxDurationFunction_shouldReturnMaxDuration() {
        MaxDurationFunction function = new MaxDurationFunction();
        SleepAnalysisResult result = function.apply(testSessions);
        assertEquals(500L, result.getValue());
    }

    @Test
    @DisplayName("MaxDurationFunction: пустой список возвращает 0")
    void maxDurationFunction_emptyList_shouldReturnZero() {
        MaxDurationFunction function = new MaxDurationFunction();
        SleepAnalysisResult result = function.apply(Collections.emptyList());
        assertEquals(0L, result.getValue());
    }

    // === AverageDurationFunction Tests ===

    @Test
    @DisplayName("AverageDurationFunction: средняя продолжительность")
    void averageDurationFunction_shouldReturnAverageDuration() {
        AverageDurationFunction function = new AverageDurationFunction();
        SleepAnalysisResult result = function.apply(testSessions);
        long expected = Math.round((495 + 410 + 50 + 500) / 4.0);
        assertEquals(expected, result.getValue());
    }

    @Test
    @DisplayName("AverageDurationFunction: одна сессия")
    void averageDurationFunction_singleSession_shouldReturnItsDuration() {
        AverageDurationFunction function = new AverageDurationFunction();
        List<SleepingSession> single = Collections.singletonList(testSessions.get(0));
        SleepAnalysisResult result = function.apply(single);
        assertEquals(495L, result.getValue());
    }

    // === BadQualitySessionsFunction Tests ===

    @Test
    @DisplayName("BadQualitySessionsFunction: количество плохих сессий")
    void badQualitySessionsFunction_shouldCountBadSessions() {
        BadQualitySessionsFunction function = new BadQualitySessionsFunction();
        SleepAnalysisResult result = function.apply(testSessions);
        assertEquals(1L, result.getValue());
    }

    @Test
    @DisplayName("BadQualitySessionsFunction: нет плохих сессий")
    void badQualitySessionsFunction_noBadSessions_shouldReturnZero() {
        BadQualitySessionsFunction function = new BadQualitySessionsFunction();
        List<SleepingSession> goodSessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 0),
                        LocalDateTime.of(2025, 10, 2, 7, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 23, 0),
                        LocalDateTime.of(2025, 10, 3, 7, 0),
                        SleepQuality.NORMAL
                )
        );
        SleepAnalysisResult result = function.apply(goodSessions);
        assertEquals(0L, result.getValue());
    }

    // === SleeplessNightsFunction Tests ===

    @Test
    @DisplayName("SleeplessNightsFunction: нет бессонных ночей при непрерывном сне")
    void sleeplessNightsFunction_continuousSleep_shouldReturnZero() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 0),
                        LocalDateTime.of(2025, 10, 2, 7, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 23, 0),
                        LocalDateTime.of(2025, 10, 3, 7, 0),
                        SleepQuality.GOOD
                )
        );
        SleepAnalysisResult result = function.apply(sessions);
        assertEquals(0L, result.getValue());
    }

    @Test
    @DisplayName("SleeplessNightsFunction: одна бессонная ночь")
    void sleeplessNightsFunction_oneSleeplessNight_shouldReturnOne() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 0),
                        LocalDateTime.of(2025, 10, 2, 7, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 23, 0),
                        LocalDateTime.of(2025, 10, 4, 7, 0),
                        SleepQuality.GOOD
                )
        );
        SleepAnalysisResult result = function.apply(sessions);
        assertEquals(1L, result.getValue());
    }

    @Test
    @DisplayName("SleeplessNightsFunction: пустой список возвращает 0")
    void sleeplessNightsFunction_emptyList_shouldReturnZero() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        SleepAnalysisResult result = function.apply(Collections.emptyList());
        assertEquals(0L, result.getValue());
    }

    @Test
    @DisplayName("SleeplessNightsFunction: сон только днём считается бессонной ночью")
    void sleeplessNightsFunction_daytimeSleepOnly_shouldCountAsSleepless() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 0),
                        LocalDateTime.of(2025, 10, 2, 7, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 7, 0),
                        LocalDateTime.of(2025, 10, 3, 11, 0),
                        SleepQuality.NORMAL
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 23, 0),
                        LocalDateTime.of(2025, 10, 4, 7, 0),
                        SleepQuality.GOOD
                )
        );
        SleepAnalysisResult result = function.apply(sessions);
        assertEquals(1L, result.getValue());
    }

    // === ChronotypeFunction Tests ===

    @Test
    @DisplayName("ChronotypeFunction: определение совы")
    void chronotypeFunction_shouldDetectOwl() {
        ChronotypeFunction function = new ChronotypeFunction();
        List<SleepingSession> owlSessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 30),
                        LocalDateTime.of(2025, 10, 2, 9, 30),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 23, 45),
                        LocalDateTime.of(2025, 10, 3, 10, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 23, 15),
                        LocalDateTime.of(2025, 10, 4, 9, 15),
                        SleepQuality.GOOD
                )
        );
        SleepAnalysisResult result = function.apply(owlSessions);
        assertEquals(Chronotype.OWL, result.getValue());
    }

    @Test
    @DisplayName("ChronotypeFunction: определение жаворонка")
    void chronotypeFunction_shouldDetectLark() {
        ChronotypeFunction function = new ChronotypeFunction();
        List<SleepingSession> larkSessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 21, 30),
                        LocalDateTime.of(2025, 10, 2, 6, 30),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 21, 0),
                        LocalDateTime.of(2025, 10, 3, 6, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 21, 45),
                        LocalDateTime.of(2025, 10, 4, 6, 45),
                        SleepQuality.GOOD
                )
        );
        SleepAnalysisResult result = function.apply(larkSessions);
        assertEquals(Chronotype.LARK, result.getValue());
    }

    @Test
    @DisplayName("ChronotypeFunction: определение голубя при равном количестве")
    void chronotypeFunction_equalCounts_shouldReturnDove() {
        ChronotypeFunction function = new ChronotypeFunction();
        List<SleepingSession> mixedSessions = Arrays.asList(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 23, 30),
                        LocalDateTime.of(2025, 10, 2, 9, 30),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 21, 0),
                        LocalDateTime.of(2025, 10, 3, 6, 0),
                        SleepQuality.GOOD
                )
        );
        SleepAnalysisResult result = function.apply(mixedSessions);
        assertEquals(Chronotype.DOVE, result.getValue());
    }

    @Test
    @DisplayName("ChronotypeFunction: пустой список возвращает голубя")
    void chronotypeFunction_emptyList_shouldReturnDove() {
        ChronotypeFunction function = new ChronotypeFunction();
        SleepAnalysisResult result = function.apply(Collections.emptyList());
        assertEquals(Chronotype.DOVE, result.getValue());
    }
}