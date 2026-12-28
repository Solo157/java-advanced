package com.advanced.myCustomCache.cache;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Загрузчик по файлам: читает текстовые файлы из заданной директории.
 * Ключ - путь до файла.
 * Значение - содержимое файла.
 */
public class FileLoader implements CacheLoader<String, String> {

    private final Path directory;

    public FileLoader(String directory) {
        this.directory = Path.of(directory);
    }

    @Override
    public String load(String key) {
        if (!Files.isDirectory(directory)) {
            throw new RuntimeException("Кэш-директория не существует: " + directory);
        }

        Path file = directory.resolve(key);
        if (!Files.isRegularFile(file)) {
            throw new RuntimeException("Кэш-файл не существует: " + file);
        }

        try {
            return Files.readString(file);
        } catch (IOException e) {
            // Покрывает и недоступный файл (AccessDeniedException),
            // и не-текстовое содержимое (MalformedInputException при не-UTF-8).
            throw new RuntimeException("Не удалось прочитать кэш-файл: " + file, e);
        }
    }
}
