package com.advanced.javaAdvanced;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Хранилище счётчиков вызовов методов.
 */
public class MethodCallCounter {

    private static final ConcurrentHashMap<String, Long> counters = new ConcurrentHashMap<String, Long>();

    /** Флаг остановки подсчета вызовов */
    private static volatile boolean enabled = true;

    /**
     * Увеличивает счётчик вызовов метода на единицу.
     */
    public static void increment(String methodName) {
        if (enabled) {
            counters.merge(methodName, 1L, Long::sum);
        }
    }

    /**
     * Печатает статистику вызовов в консоль.
     */
    public static void printStatistics() {
        counters.forEach((method, count) -> {
            System.out.println(method + " = " + count);
        });
    }

    /**
     * Останавливает подсчёт.
     */
    public static void stop() {
        enabled = false;
    }

    /**
     * Сохраняет статистику вызовов в текстовый файл.
     */
    public static void writeStatistics(String fileName) {
        try {
            Files.writeString(Path.of(fileName), formatStatistics());
            System.out.println("Statistics saved to " + fileName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write statistics", e);
        }
    }

    /**
     * Форматировать текст статистики.
     */
    private static String formatStatistics() {
        StringBuilder result = new StringBuilder();

        counters.forEach((method, count) ->
                result.append(method)
                        .append(" = ")
                        .append(count)
                        .append(System.lineSeparator())
        );

        return result.toString();
    }
}
