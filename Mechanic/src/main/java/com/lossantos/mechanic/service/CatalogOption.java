package com.lossantos.mechanic.service;

/**
 * Opcion de un desplegable de catalogo: un par {@code id + etiqueta legible}.
 *
 * <p>Los formularios CRUD muestran la {@code label} al usuario pero envian el
 * {@code id} numerico a la API. Por ejemplo, el desplegable de tipo de
 * servicio muestra "Cambio de Aceite" y guarda {@code idTipoServicio = 2}.</p>
 *
 * @param id    identificador numerico del registro de catalogo
 * @param label texto legible que se muestra en el desplegable
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public record CatalogOption(int id, String label) {

    /**
     * @return la etiqueta legible (lo que ve el usuario en el combo)
     */
    @Override
    public String toString() {
        return label;
    }
}
