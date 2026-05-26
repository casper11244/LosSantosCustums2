package com.lossantos.login.service;

/**
 * Roles devueltos por la API en {@code idRol} tras
 * {@code POST /api/autenticacion/login}.
 */
public enum UserRole {

    MECANICO,
    /** Jefe de taller / administracion (WorkshopManager). */
    ADMIN,
    RECEPCIONISTA,
    ALMACEN,
    CLIENTE,
    DESCONOCIDO;

    public static UserRole fromIdRol(String idRol) {
        if (idRol == null || idRol.isBlank()) {
            return DESCONOCIDO;
        }
        return switch (idRol.toLowerCase().trim()) {
            case "mecanico" -> MECANICO;
            case "admin", "administrador", "gerente", "jefe" -> ADMIN;
            case "recepcionista", "empleado" -> RECEPCIONISTA;
            case "almacen", "almacenista" -> ALMACEN;
            case "cliente" -> CLIENTE;
            default -> DESCONOCIDO;
        };
    }

    /** Nombre de la interfaz que se abre para el usuario. */
    public String interfazLegible() {
        return switch (this) {
            case MECANICO      -> "Mecanico";
            case ADMIN         -> "Jefe de Taller";
            case RECEPCIONISTA -> "Recepcionista";
            case ALMACEN       -> "Almacen";
            case CLIENTE       -> "Portal de Cliente";
            case DESCONOCIDO   -> "Personal";
        };
    }

    /** Carpeta del modulo Maven hermano de {@code log}. */
    public String projectFolder() {
        return switch (this) {
            case MECANICO      -> "Mechanic";
            case ADMIN         -> "WorkshopManager";
            case RECEPCIONISTA -> "Receptionist";
            case ALMACEN       -> "Warehouse";
            case CLIENTE, DESCONOCIDO -> "";
        };
    }

    public boolean abreAppEscritorio() {
        return this == MECANICO || this == ADMIN || this == RECEPCIONISTA || this == ALMACEN;
    }
}
