package com.advanced.myCustomCache.cache;

import java.lang.ref.Reference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * K - тип ключа, V - тип объекта.
 */
public abstract class AbstractCache<K, V> {

    private final CacheLoader<K, V> cacheLoader;
    final Map<K, Reference<V>> cache = new ConcurrentHashMap<>();

    protected AbstractCache(CacheLoader<K, V> cacheLoader) {
        this.cacheLoader = cacheLoader;
    }

    /**
     * Создаем ссылку weak/soft.
     */
    protected abstract Reference<V> createReference(V value);

    public V get(K key) {
        Reference<V> reference = cache.get(key);

        if (reference == null) {
            System.out.println("Значение по ключу не сущестует - загружаем объект");
            return loadToCache(key);
        }

        V v = reference.get();
        if (v == null) {
            System.out.println("Значение по ключу существует, но ссылка не содержит объект - загружаем объект");
            return loadToCache(key);
        }

        return v;
    }

    /**
     * Загружаем файл и кладем в кэш. Возвращаем загруженный файл.
     */
    private V loadToCache(K key) {
        V loadedObj = cacheLoader.load(key);
        cache.put(key, createReference(loadedObj));
        return loadedObj;
    }

}
