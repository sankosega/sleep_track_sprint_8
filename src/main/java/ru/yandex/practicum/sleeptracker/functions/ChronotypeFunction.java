package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.Chronotype;
import ru.yandex.practicum.sleeptracker.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ChronotypeFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final LocalTime OWL_SLEEP_AFTER = LocalTime.of(23, 0);
    private static final LocalTime OWL_WAKE_AFTER = LocalTime.of(9, 0);
    private static final LocalTime LARK_SLEEP_BEFORE = LocalTime.of(22, 0);
    private static final LocalTime LARK_WAKE_BEFORE = LocalTime.of(7, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        Map<Chronotype, Long> chronotypeCounts = sessions.stream()
                .filter(this::isNightSession)
                .map(this::determineSessionChronotype)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Chronotype result = determineOverallChronotype(chronotypeCounts);
        return new SleepAnalysisResult("Хронотип пользователя", result);
    }

    private boolean isNightSession(SleepingSession session) {
        LocalDate fallAsleepDate = session.getFallAsleepTime().toLocalDate();
        LocalDate wakeUpDate = session.getWakeUpTime().toLocalDate();
        LocalTime fallAsleepTime = session.getFallAsleepTime().toLocalTime();
        LocalTime wakeUpTime = session.getWakeUpTime().toLocalTime();

        boolean crossesMidnight = wakeUpDate.isAfter(fallAsleepDate);

        if (crossesMidnight) {
            return true;
        }

        boolean fallAsleepAfterMidnight = fallAsleepTime.isBefore(NIGHT_END);
        boolean wakeUpBeforeSix = wakeUpTime.isAfter(LocalTime.MIDNIGHT) && !wakeUpTime.isAfter(NIGHT_END);

        return fallAsleepAfterMidnight || wakeUpBeforeSix;
    }

    private Chronotype determineSessionChronotype(SleepingSession session) {
        LocalTime fallAsleepTime = session.getFallAsleepTime().toLocalTime();
        LocalTime wakeUpTime = session.getWakeUpTime().toLocalTime();

        boolean isOwl = fallAsleepTime.isAfter(OWL_SLEEP_AFTER) && wakeUpTime.isAfter(OWL_WAKE_AFTER);
        boolean isLark = fallAsleepTime.isBefore(LARK_SLEEP_BEFORE) && wakeUpTime.isBefore(LARK_WAKE_BEFORE);

        if (isOwl) {
            return Chronotype.OWL;
        } else if (isLark) {
            return Chronotype.LARK;
        } else {
            return Chronotype.DOVE;
        }
    }

    private Chronotype determineOverallChronotype(Map<Chronotype, Long> counts) {
        long owlCount = counts.getOrDefault(Chronotype.OWL, 0L);
        long larkCount = counts.getOrDefault(Chronotype.LARK, 0L);
        long doveCount = counts.getOrDefault(Chronotype.DOVE, 0L);

        if (owlCount > larkCount && owlCount > doveCount) {
            return Chronotype.OWL;
        } else if (larkCount > owlCount && larkCount > doveCount) {
            return Chronotype.LARK;
        } else {
            return Chronotype.DOVE;
        }
    }
}
