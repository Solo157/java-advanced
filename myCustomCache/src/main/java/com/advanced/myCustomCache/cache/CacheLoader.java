package com.advanced.myCustomCache.cache;

/**
 * Загрузчик для кэша. Нужен для подгрузки в кэш объекта.
 */
public interface CacheLoader<K, V> {

    V load(K key);

}
