package com.advanced.myCustomCache.cache;

import java.lang.ref.Reference;

/**
 * Главный класс приложения.
 */
public class Emulator {

    public static void main(String[] args) {
        String directory = "myCustomCache/src/main/java/com/advanced/myCustomCache/cache";

        try {
            FileLoader fileLoader = new FileLoader(directory);
            AbstractCache<String, String> weakCache = new WeakReferenceCache<>(fileLoader);

            String fileName = "names.txt";

            String fileValue = weakCache.get(fileName);
            System.out.println(fileValue);

            Reference<String> reference = weakCache.cache.get(fileName);
            if (reference == null) {
                throw new IllegalStateException("File was not added to cache");
            }
            // имитируем, как будто GC очисти
            reference.clear();

            String fileValue2 = weakCache.get(fileName);
            System.out.println(fileValue2);
        } catch (Exception e) {
            System.err.println("Cache emulator error: " + e.getMessage());
        }
    }
}
