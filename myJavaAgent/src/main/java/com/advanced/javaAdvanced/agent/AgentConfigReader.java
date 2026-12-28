package com.advanced.javaAdvanced.agent;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Читает конфигурацию агента из XML-файла.
 */
public class AgentConfigReader {

    /**
     * Читает и проверяет конфигурацию агента из XML-файла.
     */
    public static AgentConfig read(String filePath) {
        try (InputStream inputStream = AgentConfigReader.class.getClassLoader().getResourceAsStream(filePath)) {

            if (inputStream == null) {
                throw new IllegalArgumentException("Configuration file not found: " + filePath);
            }

            Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream).getDocumentElement();

            AgentConfig config = new AgentConfig();
            config.setDuration(parseDuration(root));
            config.setClasses(parseClasses(root));

            validate(config);

            return config;

        } catch (Exception e) {
            throw new RuntimeException("Failed to read agent configuration", e);
        }
    }

    /**
     * Читает длительность работы счётчика в секундах из элемента.
     */
    private static long parseDuration(Element root) {
        String text = root.getElementsByTagName("duration").item(0).getTextContent().trim();
        return Long.parseLong(text);
    }

    /**
     * Читает все отслеживаемые классы из элемента.
     */
    private static List<AgentConfig.ClassConfig> parseClasses(Element root) {
        NodeList classNodes = root.getElementsByTagName("class");

        List<AgentConfig.ClassConfig> classes = new ArrayList<>();
        for (int i = 0; i < classNodes.getLength(); i++) {
            classes.add(parseClass((Element) classNodes.item(i)));
        }
        return classes;
    }

    /**
     * Читает один класс: его имя и список отслеживаемых методов.
     */
    private static AgentConfig.ClassConfig parseClass(Element classElement) {
        AgentConfig.ClassConfig classConfig = new AgentConfig.ClassConfig();
        classConfig.setName(classElement.getAttribute("name"));
        classConfig.setMethods(parseMethods(classElement));
        return classConfig;
    }

    /**
     * Читает имена методов из вложенных элементов.
     */
    private static List<String> parseMethods(Element classElement) {
        NodeList methodNodes = classElement.getElementsByTagName("method");

        List<String> methods = new ArrayList<>();
        for (int i = 0; i < methodNodes.getLength(); i++) {
            methods.add(methodNodes.item(i).getTextContent().trim());
        }
        return methods;
    }

    /**
     * Проверяет, что конфигурация заполнена корректно.
     */
    private static void validate(AgentConfig config) {
        if (config.getDuration() <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero");
        }

        if (config.getClasses().isEmpty()) {
            throw new IllegalArgumentException("No classes configured");
        }

        for (AgentConfig.ClassConfig classConfig : config.getClasses()) {
            validateClass(classConfig);
        }
    }

    /**
     * Проверяет один класс: непустое имя и хотя бы один непустой метод.
     */
    private static void validateClass(AgentConfig.ClassConfig classConfig) {
        if (classConfig.getName() == null || classConfig.getName().isBlank()) {
            throw new IllegalArgumentException("Class name cannot be empty");
        }

        if (classConfig.getMethods().isEmpty()) {
            throw new IllegalArgumentException("No methods configured for class: " + classConfig.getName());
        }

        for (String method : classConfig.getMethods()) {
            if (method.isBlank()) {
                throw new IllegalArgumentException("Method name cannot be empty in class: " + classConfig.getName());
            }
        }
    }

}
