package com.advanced.myCustomCache.cache;

import java.lang.ref.Reference;
import java.lang.ref.SoftReference;

public class SoftReferenceCache<K, V> extends AbstractCache<K, V> {

    public SoftReferenceCache(CacheLoader<K, V> cacheLoader) {
        super(cacheLoader);
    }

    @Override
    protected Reference<V> createReference(V value) {
        return new SoftReference<>(value);
    }

}
