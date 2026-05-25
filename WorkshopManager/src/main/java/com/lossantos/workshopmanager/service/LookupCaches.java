package com.lossantos.workshopmanager.service;

/**
 * Invalida caches de etiquetas usadas en tablas y formularios.
 */
public final class LookupCaches {

    private LookupCaches() { }

    public static void invalidateAll() {
        CatalogLabels.invalidate();
        MecanicoLabels.invalidate();
        NameResolver.invalidate();
    }
}
