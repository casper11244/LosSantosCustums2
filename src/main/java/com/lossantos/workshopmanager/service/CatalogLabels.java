package com.lossantos.workshopmanager.service;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resuelve nombres legibles de catalogos a partir de sus ids.
 * Los mapas se cargan una sola vez por recurso para no bloquear la UI
 * (antes cada celda de la tabla hacia un GET al API).
 */
public final class CatalogLabels {

    private static final ConcurrentHashMap<ApiResource, Map<String, String>> CACHE =
            new ConcurrentHashMap<>();

    private CatalogLabels() { }

    public static void invalidate() {
        CACHE.clear();
    }

    /** Precarga tipos y estados de servicio (opcional al abrir la vista). */
    public static void preloadServicioCatalogos() {
        mapa(ApiResource.TIPO_SERVICIO);
        mapa(ApiResource.ESTADO_SERVICIO);
    }

    public static String tipoServicio(Integer id) {
        return nombreCatalogo(ApiResource.TIPO_SERVICIO, id, "Tipo");
    }

    public static String estadoServicio(Integer id) {
        return nombreCatalogo(ApiResource.ESTADO_SERVICIO, id, "Estado");
    }

    private static String nombreCatalogo(ApiResource resource, Integer id, String prefijo) {
        if (id == null) {
            return null;
        }
        String idStr = String.valueOf(id);
        String nombre = mapa(resource).get(idStr);
        if (nombre != null && !nombre.isBlank()) {
            return nombre;
        }
        return prefijo + " #" + id;
    }

    private static Map<String, String> mapa(ApiResource resource) {
        return CACHE.computeIfAbsent(resource, CatalogLabels::cargarMapa);
    }

    private static Map<String, String> cargarMapa(ApiResource resource) {
        Map<String, String> map = new HashMap<>();
        for (Models.CatalogoItem item : ApiService.catalogo(resource)) {
            if (item.id() == null || item.id().isBlank()) {
                continue;
            }
            String id = item.id().trim();
            String nombre = item.nombre();
            map.put(id, nombre == null || nombre.isBlank() ? id : nombre.trim());
        }
        return Collections.unmodifiableMap(map);
    }
}
