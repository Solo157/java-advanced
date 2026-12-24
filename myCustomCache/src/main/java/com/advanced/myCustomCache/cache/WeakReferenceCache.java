package com.advanced.myCustomCache.cache;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;

public class WeakReferenceCache<K, V> extends AbstractCache<K, V> {

    public WeakReferenceCache(CacheLoader<K, V> cacheLoader) {
        super(cacheLoader);
    }

    @Override
    protected Reference<V> createReference(V value) {
        return new WeakReference<>(value);
    }

}
