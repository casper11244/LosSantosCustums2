package com.lossantos.workshopmanager.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.workshopmanager.model.Models;

import java.io.IOException;

/**
 * Deserializa entradas de catalogo cuando la API usa nombres distintos por recurso.
 * Ejemplo: /api/puesto devuelve {@code idPuesto} + {@code descripcion}, no {@code nombre}.
 */
public class CatalogoItemDeserializer extends JsonDeserializer<Models.CatalogoItem> {

    @Override
    public Models.CatalogoItem deserialize(JsonParser parser, DeserializationContext ctx)
            throws IOException {
        JsonNode node = parser.getCodec().readTree(parser);
        String id = firstId(node);
        String nombre = firstText(node,
                "nombre", "nombre_estado", "nombreEstado",
                "descripcion", "descripcion_estado", "descripcionEstado");
        return new Models.CatalogoItem(id, nombre);
    }

    private static String firstId(JsonNode node) {
        String id = firstText(node,
                "id", "id_marca", "idMarca", "id_categoria", "idCategoria",
                "id_tipo_servicio", "idTipoServicio", "id_estado", "idEstado",
                "id_estado_cita", "idEstadoCita", "id_estado_servicio", "idEstadoServicio",
                "id_estado_pago", "idEstadoPago", "id_tipo_pago", "idTipoPago",
                "id_metodo", "idMetodo", "id_rol", "idRol", "id_puesto", "idPuesto");
        return id == null ? "" : id;
    }

    private static String firstText(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            if (!node.has(fieldName) || node.get(fieldName).isNull()) {
                continue;
            }
            JsonNode value = node.get(fieldName);
            if (value.isNumber()) {
                return String.valueOf(value.asInt());
            }
            String text = value.asText();
            if (text != null && !text.isBlank()) {
                return text.trim();
            }
        }
        return null;
    }
}
