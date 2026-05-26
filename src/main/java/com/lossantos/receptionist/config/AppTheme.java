package com.lossantos.receptionist.config;

/**
 * Catalogo de temas visuales disponibles en la interfaz del Mecanico.
 *
 * <p>Cada tema apunta a un archivo CSS dentro de {@code /styles/themes/}.
 * La tematica es Los Santos Customs: morados, plateados, verdes y rojos
 * sobre negros profundos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public enum AppTheme {

    /** Oscuro clasico con morado neon. Tema predeterminado. */
    NOCTURNO        ("Nocturno",          "theme-nocturno.css", "Oscuro clasico, morado neon"),

    /** Claro y limpio para uso diurno. */
    BLANCO          ("Blanco",            "theme-blanco.css",   "Claro y limpio para el dia"),

    /** Morado profundo de alto contraste. */
    MIDNIGHT_PURPLE ("Midnight Purple",   "theme-midnight.css", "Morado profundo intenso"),

    /** Gris cromado metalico. */
    CHROME_GRAY     ("Chrome Gray",       "theme-chrome.css",   "Gris cromado metalico"),

    /** Naranjas y ambar del atardecer. */
    SUNSET_LS       ("Sunset Los Santos", "theme-sunset.css",   "Naranjas y ambar del atardecer"),

    /** Verde dinero estilo GTA. */
    EMERALD         ("Emerald Cash",      "theme-emerald.css",  "Verde dinero estilo GTA"),

    /** Rojo agresivo de alto contraste. */
    BLOOD_RED       ("Blood Red",         "theme-bloodred.css", "Rojo agresivo de alto contraste");

    /** Nombre legible del tema (para mostrar en la UI). */
    private final String displayName;

    /** Nombre del archivo CSS del tema. */
    private final String cssFile;

    /** Descripcion corta del tema. */
    private final String description;

    AppTheme(String displayName, String cssFile, String description) {
        this.displayName = displayName;
        this.cssFile = cssFile;
        this.description = description;
    }

    /** @return nombre legible del tema */
    public String getDisplayName() {
        return displayName;
    }

    /** @return nombre del archivo CSS asociado */
    public String getCssFile() {
        return cssFile;
    }

    /** @return descripcion corta del tema */
    public String getDescription() {
        return description;
    }

    /** @return ruta completa del recurso CSS dentro del classpath */
    public String getResourcePath() {
        return "/com/lossantos/receptionist/styles/themes/" + cssFile;
    }

    /** @return {@code true} si el tema es oscuro */
    public boolean isDark() {
        return this != BLANCO && this != CHROME_GRAY;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
