package com.advanced.javaAdvanced;

import com.advanced.javaAdvanced.agent.AgentConfig;
import com.advanced.javaAdvanced.agent.AgentConfigReader;
import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.description.method.MethodDescription;
import net.bytebuddy.matcher.ElementMatcher;

import java.lang.instrument.Instrumentation;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static net.bytebuddy.matcher.ElementMatchers.isAbstract;
import static net.bytebuddy.matcher.ElementMatchers.isMethod;
import static net.bytebuddy.matcher.ElementMatchers.isNative;
import static net.bytebuddy.matcher.ElementMatchers.nameMatches;
import static net.bytebuddy.matcher.ElementMatchers.not;

/**
 * Java-агент, который считает, сколько раз вызываются методы указанных классов.
 */
public class MethodCounterAgent {

    private static final String CONFIG_FILE = "agent-config.xml";
    private static final String STATISTICS_FILE = "method-statistics.txt";

    /**
     * Точка входа агента: вызывается JVM до запуска приложения.
     *
     * @param agentArgs аргументы агента (не используются)
     * @param inst      объект для модификации загружаемых классов (реализация агента в JVM).
     */
    public static void premain(String agentArgs, Instrumentation inst) {
        try {
            AgentConfig config = AgentConfigReader.read(CONFIG_FILE);

            installInstrumentation(config, inst);
            System.out.println("Method Counter Agent started");

            startStatisticsTimer(config.getDuration());

        } catch (Exception e) {
            System.err.println("Failed to start Method Counter Agent: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Навешивает счётчик вызовов на методы классов из конфигурации.
     */
    private static void installInstrumentation(AgentConfig config, Instrumentation inst) {
        new AgentBuilder.Default()
                .type(nameMatches(regexOf(config.getClasses().stream()
                        .map(AgentConfig.ClassConfig::getName)
                        .toList())))
                .transform((builder, typeDescription, classLoader, module, protectionDomain) ->
                        builder.visit(Advice.to(MethodCounterAdvice.class)
                                .on(methodMatcherFor(config, typeDescription.getName()))))
                .installOn(inst);
    }

    /**
     * Строит матчер методов конкретного класса: только обычные (не абстрактные
     * и не native) методы, чьи имена перечислены в конфигурации.
     */
    private static ElementMatcher.Junction<MethodDescription> methodMatcherFor(AgentConfig config, String typeName) {
        AgentConfig.ClassConfig classConfig = findClassConfig(config, typeName);

        return isMethod()
                .and(not(isAbstract()))
                .and(not(isNative()))
                .and(nameMatches(regexOf(classConfig.getMethods())));
    }

    /**
     * Находит в конфигурации описание класса по его полному имени.
     */
    private static AgentConfig.ClassConfig findClassConfig(AgentConfig config, String typeName) {
        return config.getClasses().stream()
                .filter(c -> c.getName().equals(typeName))
                .findFirst()
                .orElseThrow();
    }

    /**
     * Собирает из списка имён одно регулярное выражение вида имя1|имя2|...
     */
    private static String regexOf(List<String> names) {
        return names.stream()
                .map(Pattern::quote)
                .collect(Collectors.joining("|"));
    }

    /**
     * Запускает фоновый поток, который через {@code durationSeconds} секунд
     * остановит подсчёт и сохранит статистику.
     *
     * @param durationSeconds время работы счётчика в секундах
     */
    private static void startStatisticsTimer(long durationSeconds) {
        Thread timer = new Thread(() -> writeStatisticsAfterDelay(durationSeconds));
        timer.setDaemon(false);
        timer.start();
    }

    /**
     * Ждёт заданное время, затем останавливает подсчёт и пишет статистику в файл.
     *
     * @param durationSeconds время ожидания в секундах
     */
    private static void writeStatisticsAfterDelay(long durationSeconds) {
        try {
            Thread.sleep(durationSeconds * 1000);

            MethodCallCounter.stop();
            System.out.println("Method counting stopped");

            MethodCallCounter.writeStatistics(STATISTICS_FILE);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Statistics timer was interrupted");
        } catch (RuntimeException e) {
            System.err.println("Failed to save statistics: " + e.getMessage());
        }
    }

}
