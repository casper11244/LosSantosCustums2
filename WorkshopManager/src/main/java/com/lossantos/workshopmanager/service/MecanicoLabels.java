package com.lossantos.workshopmanager.service;

import com.lossantos.workshopmanager.model.Models;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Nombre legible de mecanicos para desplegables y tablas.
 * Si el GET no trae el nombre, se resuelve por el empleado vinculado.
 */
public final class MecanicoLabels {

    private static volatile Map<Integer, String> empleadosPorId;

    private MecanicoLabels() { }

    public static void invalidate() {
        empleadosPorId = null;
    }

    public static String nombreLegible(Models.Mecanico m) {
        String directo = textoDirecto(m);
        if (directo != null) {
            return directo;
        }
        String porEmpleado = empleados().get(m.idEmpleado());
        if (porEmpleado != null && !porEmpleado.isBlank()) {
            return porEmpleado;
        }
        return "Mecanico #" + m.idMecanico();
    }

    private static String textoDirecto(Models.Mecanico m) {
        String nombre = m.nombreCompleto();
        if (nombre != null && !nombre.isBlank()) {
            return nombre.trim();
        }
        nombre = m.empleadoNombre();
        if (nombre != null && !nombre.isBlank()) {
            return nombre.trim();
        }
        Models.MecanicoEmpleadoRef empleado = m.empleado();
        if (empleado != null && empleado.nombreCompleto() != null
                && !empleado.nombreCompleto().isBlank()) {
            return empleado.nombreCompleto().trim();
        }
        return null;
    }

    private static Map<Integer, String> empleados() {
        Map<Integer, String> cached = empleadosPorId;
        if (cached != null) {
            return cached;
        }
        Map<Integer, String> map = new HashMap<>();
        for (Models.Empleado e : ApiService.empleados()) {
            String nombre = e.nombreCompleto().trim();
            if (!nombre.isBlank()) {
                map.put(e.idEmpleado(), nombre);
            }
        }
        empleadosPorId = Collections.unmodifiableMap(map);
        return empleadosPorId;
    }
}
