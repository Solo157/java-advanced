package com.advanced.practice;

import java.util.HashMap;
import java.util.Map;

/**
 * Главный класс модуля практики.
 * <p>
 * Демонстрация работы Serial GC: долгоживущий процесс с постоянной
 * аллокацией короткоживущих объектов (заполняет Eden -> Minor GC)
 * и постепенным переносом «выживших» в Old-поколение.
 * Нужен, чтобы Visual GC в VisualVM было что показывать.
 */
public class Practice {


    public static void main(String[] args) throws InterruptedException {

        Map<String, String> stringContainer = new HashMap<>();

        System.out.println("Start of program!");


        String stringWithPrefix = "stringWithPrefix";

        final long startTime = System.currentTimeMillis();


        while (System.currentTimeMillis() - startTime <= 30_000) {

            for (int i = 0; i < 200_000; i++) {

                String newString = stringWithPrefix + i;

                stringContainer.put(newString, newString);

            }

            for (int i = 0; i < 200_000; i++) {

                String newString = stringWithPrefix + i;

                stringContainer.remove(newString);

            }

            Thread.sleep(100);

        }

    }

}
