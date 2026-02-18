package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.functions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public class SleepTrackerApp {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private final List<Function<List<SleepingSession>, SleepAnalysisResult>> analysisFunctions = Arrays.asList(
            new TotalSessionsFunction(),
            new MinDurationFunction(),
            new MaxDurationFunction(),
            new AverageDurationFunction(),
            new BadQualitySessionsFunction(),
            new SleeplessNightsFunction(),
            new ChronotypeFunction()
    );

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Использование: java SleepTrackerApp <путь_к_файлу_лога>");
            return;
        }

        String filePath = args[0];
        SleepTrackerApp app = new SleepTrackerApp();
        app.run(filePath);
    }

    public void run(String filePath) {
        List<SleepingSession> sessions = loadSessions(filePath);

        if (sessions.isEmpty()) {
            System.out.println("Файл пуст или не содержит данных о сне.");
            return;
        }

        System.out.println("Анализ сна");
        System.out.println();

        analysisFunctions.stream()
                .map(function -> function.apply(sessions))
                .forEach(System.out::println);
    }

    public List<SleepingSession> loadSessions(String filePath) {
        try (Stream<String> lines = Files.lines(Path.of(filePath))) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(this::parseSession)
                    .toList();
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
            return List.of();
        }
    }

    public SleepingSession parseSession(String line) {
        String[] parts = line.split(";");
        LocalDateTime fallAsleepTime = LocalDateTime.parse(parts[0].trim(), DATE_TIME_FORMATTER);
        LocalDateTime wakeUpTime = LocalDateTime.parse(parts[1].trim(), DATE_TIME_FORMATTER);
        SleepQuality quality = SleepQuality.valueOf(parts[2].trim());
        return new SleepingSession(fallAsleepTime, wakeUpTime, quality);
    }

    public List<Function<List<SleepingSession>, SleepAnalysisResult>> getAnalysisFunctions() {
        return analysisFunctions;
    }
}