package com.advanced.javaAdvanced.agent;

import java.util.List;

/**
 * Конфигурация агента.
 */
public class AgentConfig {

    private long duration;
    private List<ClassConfig> classes;

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public List<ClassConfig> getClasses() {
        return classes;
    }

    public void setClasses(List<ClassConfig> classes) {
        this.classes = classes;
    }

    /**
     * Конфигурация одного отслеживаемого класса: его имя и имена методов в нём.
     */
    public static class ClassConfig {

        private String name;
        private List<String> methods;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<String> getMethods() {
            return methods;
        }

        public void setMethods(List<String> methods) {
            this.methods = methods;
        }
    }

}
