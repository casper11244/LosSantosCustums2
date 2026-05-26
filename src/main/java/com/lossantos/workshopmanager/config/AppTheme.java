package com.lossantos.workshopmanager.config;

/**
 * Catalogo de temas visuales disponibles en WorkshopManager.
 * Cada tema apunta a un archivo CSS dentro de /styles/themes/.
 *
 * Tematica Los Santos Customs: morados, plateados y negros profundos.
 */
public enum AppTheme {

    NOCTURNO       ("Nocturno",        "theme-nocturno.css",   "Oscuro clasico, morado neon"),
    BLANCO         ("Blanco",          "theme-blanco.css",     "Claro y limpio para el dia"),
    MIDNIGHT_PURPLE("Midnight Purple", "theme-midnight.css",   "Morado profundo intenso"),
    CHROME_GRAY    ("Chrome Gray",     "theme-chrome.css",     "Gris cromado metalico"),
    SUNSET_LS      ("Sunset Los Santos","theme-sunset.css",    "Naranjas y ambar del atardecer"),
    EMERALD        ("Emerald Cash",    "theme-emerald.css",    "Verde dinero estilo GTA"),
    BLOOD_RED      ("Blood Red",       "theme-bloodred.css",   "Rojo agresivo de alto contraste");

    private final String displayName;
    private final String cssFile;
    private final String description;

    AppTheme(String displayName, String cssFile, String description) {
        this.displayName = displayName;
        this.cssFile = cssFile;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCssFile() {
        return cssFile;
    }

    public String getDescription() {
        return description;
    }

    /** Ruta completa del recurso CSS dentro del classpath. */
    public String getResourcePath() {
        return "/com/lossantos/workshopmanager/styles/themes/" + cssFile;
    }

    public boolean isDark() {
        return this != BLANCO && this != CHROME_GRAY;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
