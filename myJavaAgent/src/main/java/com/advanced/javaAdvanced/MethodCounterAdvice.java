package com.advanced.javaAdvanced;

import net.bytebuddy.asm.Advice;

/**
 * Совет, который подмешивается к каждому методу. Реализуется с помощью ByteBuddy.
 */
public class MethodCounterAdvice {

    /**
     * Выполняется при входе в отслеживаемый метод: увеличивает счётчик его вызовов.
     *
     * @param methodName имя метода в формате: класс, метод.
     */
    @Advice.OnMethodEnter
    public static void onEnter(@Advice.Origin("#t.#m") String methodName) {
        MethodCallCounter.increment(methodName);

        System.out.println("Intercepted: " + methodName);
    }

}
