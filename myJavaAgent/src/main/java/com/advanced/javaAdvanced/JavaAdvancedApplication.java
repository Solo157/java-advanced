package com.advanced.javaAdvanced;

import com.advanced.javaAdvanced.agent.AgentConfig;
import com.advanced.javaAdvanced.agent.AgentConfigReader;
import com.advanced.javaAdvanced.service.TestService;

public class JavaAdvancedApplication {

    public static void main(String[] args) throws InterruptedException {
        AgentConfig config = AgentConfigReader.read("agent-config.xml");
        System.out.println("Duration: " + config.getDuration());
        config.getClasses().forEach(classConfig -> {
            System.out.println("Class: " + classConfig.getName());
            System.out.println("Methods: " + classConfig.getMethods());
        });

        System.out.println("Application started");

        TestService testService = new TestService();
        testService.doWork();
        testService.anotherWork();

        // останавливаем поток для теста. имитация длительности выполнения приложения.
        Thread.sleep(10000);

        testService.doWork();
        testService.anotherWork();

        // печатаем статистику по подсчитанным методам
        MethodCallCounter.printStatistics();
    }

}
