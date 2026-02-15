package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SleeplessNightsFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final LocalTime NIGHT_START = LocalTime.of(0, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);
    private static final LocalTime NOON = LocalTime.of(12, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult("Количество бессонных ночей", 0L);
        }

        Set<LocalDate> nightsWithSleep = sessions.stream()
                .filter(this::coversNightInterval)
                .map(this::getNightDate)
                .collect(Collectors.toSet());

        long totalNights = calculateTotalNights(sessions);
        long sleeplessNights = totalNights - nightsWithSleep.size();

        return new SleepAnalysisResult("Количество бессонных ночей", Math.max(0, sleeplessNights));
    }

    private boolean coversNightInterval(SleepingSession session) {
        LocalTime fallAsleepTime = session.getFallAsleepTime().toLocalTime();
        LocalTime wakeUpTime = session.getWakeUpTime().toLocalTime();
        LocalDate fallAsleepDate = session.getFallAsleepTime().toLocalDate();
        LocalDate wakeUpDate = session.getWakeUpTime().toLocalDate();

        boolean crossesMidnight = wakeUpDate.isAfter(fallAsleepDate);

        if (crossesMidnight) {
            return true;
        }

        boolean fallAsleepAfterMidnight = !fallAsleepTime.isBefore(NIGHT_START) && fallAsleepTime.isBefore(NIGHT_END);
        boolean wakeUpBeforeSix = wakeUpTime.isAfter(NIGHT_START) && !wakeUpTime.isAfter(NIGHT_END);

        return fallAsleepAfterMidnight || wakeUpBeforeSix;
    }

    private LocalDate getNightDate(SleepingSession session) {
        LocalDate fallAsleepDate = session.getFallAsleepTime().toLocalDate();
        LocalDate wakeUpDate = session.getWakeUpTime().toLocalDate();

        if (wakeUpDate.isAfter(fallAsleepDate)) {
            return wakeUpDate;
        }

        LocalTime fallAsleepTime = session.getFallAsleepTime().toLocalTime();
        if (fallAsleepTime.isBefore(NIGHT_END)) {
            return fallAsleepDate;
        }

        return fallAsleepDate.plusDays(1);
    }

    private long calculateTotalNights(List<SleepingSession> sessions) {
        SleepingSession firstSession = sessions.get(0);
        SleepingSession lastSession = sessions.get(sessions.size() - 1);

        LocalDate startDate = firstSession.getFallAsleepTime().toLocalDate();
        LocalTime startTime = firstSession.getFallAsleepTime().toLocalTime();

        if (!startTime.isBefore(NOON)) {
            startDate = startDate.plusDays(1);
        }

        LocalDate endDate = lastSession.getWakeUpTime().toLocalDate();
        LocalTime endTime = lastSession.getWakeUpTime().toLocalTime();

        if (endTime.isAfter(NIGHT_END)) {
            endDate = endDate.plusDays(1);
        }

        return ChronoUnit.DAYS.between(startDate, endDate);
    }
}
