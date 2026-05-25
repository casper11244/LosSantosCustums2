package com.lossantos.workshopmanager.service;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;

/**
 * Resuelve nombres legibles de catalogos a partir de sus ids.
 * Usado cuando el GET ya no incluye el texto (solo la FK).
 */
public final class CatalogLabels {

    private CatalogLabels() { }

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
        for (Models.CatalogoItem item : ApiService.catalogo(resource)) {
            if (item.id() != null && idStr.equals(item.id().trim())) {
                if (item.nombre() != null && !item.nombre().isBlank()) {
                    return item.nombre().trim();
                }
                break;
            }
        }
        return prefijo + " #" + id;
    }
}
