package com.lossantos.receptionist.service;

import com.lossantos.receptionist.util.ApiEventBus;

/**
 * Cache del contexto de catalogos; se invalida al cambiar datos o configuracion API.
 */
final class CatalogCache {

    private static volatile CatalogResolver resolver;

    static {
        ApiEventBus.getInstance().addListener(CatalogCache::invalidate);
    }

    private CatalogCache() { }

    static CatalogResolver get() {
        CatalogResolver local = resolver;
        if (local == null) {
            synchronized (CatalogCache.class) {
                local = resolver;
                if (local == null) {
                    local = CatalogResolver.load();
                    resolver = local;
                }
            }
        }
        return local;
    }

    static void invalidate() {
        resolver = null;
    }
}
