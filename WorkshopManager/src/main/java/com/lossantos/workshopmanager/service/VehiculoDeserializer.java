package com.lossantos.workshopmanager.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.workshopmanager.model.Models;

import java.io.IOException;

/**
 * Deserializador personalizado para Vehiculo que maneja múltiples variaciones
 * de nombres de campos desde la API (ej: id_vehiculo, idVehiculo, vehiculoId, etc.)
 */
public class VehiculoDeserializer extends JsonDeserializer<Models.Vehiculo> {

    @Override
    public Models.Vehiculo deserialize(JsonParser parser, DeserializationContext ctx)
            throws IOException {

        JsonNode node = parser.getCodec().readTree(parser);

        // Obtener idVehiculo con múltiples nombres posibles
        int idVehiculo = getIntValue(node, "id_vehiculo", "idVehiculo", "vehiculoId", "id");

        // Obtener idCliente con múltiples nombres posibles
        int idCliente = getIntValue(node, "id_cliente", "idCliente", "clienteId", "cliente_id");

        // Obtener strings
        String clienteNombre = getStringValue(node, "cliente_nombre", "clienteNombre", "nombre_cliente", "nombreCliente");
        Integer idVersion = getIntegerValue(node, "id_version", "idVersion", "versionId", "version_id");
        String marca = getStringValue(node, "marca", "marca_vehiculo");
        String modelo = getStringValue(node, "modelo", "modelo_vehiculo");
        String placas = getStringValue(node, "placas", "placa", "numero_placa");
        String color = getStringValue(node, "color", "color_vehiculo");

        // Obtener números
        int anio = getIntValue(node, "anio", "año", "year", "anio_fabricacion");
        int kilometraje = getIntValue(node, "kilometraje", "kmn", "kilometraje_actual");

        return new Models.Vehiculo(
                idVehiculo,
                idCliente,
                clienteNombre,
                idVersion,
                marca,
                modelo,
                placas,
                anio,
                color,
                kilometraje
        );
    }

    /**
     * Intenta obtener un int de cualquiera de los nombres de campo alternativos
     */
    private int getIntValue(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            if (node.has(fieldName) && !node.get(fieldName).isNull()) {
                return node.get(fieldName).asInt(0);
            }
        }
        return 0;
    }

    /**
     * Intenta obtener un Integer de cualquiera de los nombres de campo alternativos
     */
    private Integer getIntegerValue(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            if (node.has(fieldName) && !node.get(fieldName).isNull()) {
                return node.get(fieldName).asInt();
            }
        }
        return null;
    }

    /**
     * Intenta obtener un String de cualquiera de los nombres de campo alternativos
     */
    private String getStringValue(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            if (node.has(fieldName) && !node.get(fieldName).isNull()) {
                String value = node.get(fieldName).asText();
                if (!value.isBlank()) {
                    return value;
                }
            }
        }
        return "";
    }
}

