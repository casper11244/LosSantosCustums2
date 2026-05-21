package com.lossantos.mechanic.config;

/**
 * Temas visuales disponibles para la aplicacion del mecanico.
 *
 * <p>El tema {@link #NIGHT} es el predeterminado (fondo oscuro, colores
 * vibrantes), siguiendo el estilo de la guia de arquitectura.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public enum AppTheme {

    /** Tema nocturno: fondo oscuro, texto claro. Predeterminado. */
    NIGHT("Nocturno", "/styles/theme-night.css"),

    /** Tema diurno: fondo claro, texto oscuro. */
    DAY("Diurno", "/styles/theme-day.css");

    /** Nombre legible del tema. */
    private final String displayName;

    /** Ruta del archivo CSS del tema. */
    private final String stylesheet;

    AppTheme(String displayName, String stylesheet) {
        this.displayName = displayName;
        this.stylesheet = stylesheet;
    }

    /**
     * @return nombre legible del tema (para mostrar en la UI)
     */
    public String displayName() {
        return displayName;
    }

    /**
     * @return ruta del recurso CSS asociado al tema
     */
    public String stylesheet() {
        return stylesheet;
    }
}
