package com.lossantos.login.config;

/**
 * Catalogo de paletas de acento para el degradado animado del login.
 *
 * Cada paleta define los cuatro colores que recorren el borde conico
 * giratorio de la tarjeta de acceso (estilo "glow-card" de la referencia web).
 * El usuario puede elegir cualquiera desde el panel de Ajustes del login,
 * lo que da personalizacion visual sin tocar el resto de la aplicacion.
 *
 * Tematica Los Santos Customs / GTA VI: neon, atardeceres, cromo.
 */
public enum AccentPalette {

    VICE_NIGHT(
            "Vice Night",
            "Cyan, purpura y rosa neon - el look clasico GTA VI",
            "#22d3ee", "#8b5cf6", "#ec4899", "#f59e0b"),

    SUNSET_BLVD(
            "Sunset Boulevard",
            "Atardecer de Los Santos: ambar, coral y magenta",
            "#fbbf24", "#fb7185", "#e11d48", "#a855f7"),

    MIAMI_HEAT(
            "Miami Heat",
            "Rosa caliente, turquesa y lima tropical",
            "#f472b6", "#22d3ee", "#a3e635", "#f97316"),

    CHROME_STEEL(
            "Chrome Steel",
            "Plateados frios y azul electrico, acabado metalico",
            "#cbd5e1", "#60a5fa", "#818cf8", "#e2e8f0"),

    EMERALD_CASH(
            "Emerald Cash",
            "Verde dinero, dorado y esmeralda profunda",
            "#34d399", "#fde047", "#10b981", "#a7f3d0"),

    BLOOD_NEON(
            "Blood Neon",
            "Rojo agresivo con destellos naranjas",
            "#ef4444", "#f97316", "#fb7185", "#fbbf24"),

    DEEP_PURPLE(
            "Taller Nocturno",
            "Morado del sistema - combina con la interfaz del taller",
            "#8a5cf6", "#6d28d9", "#a855f7", "#c4b5fd"),

    AURORA(
            "Aurora",
            "Aurora boreal: verde, cyan, azul e indigo",
            "#4ade80", "#22d3ee", "#3b82f6", "#818cf8");

    private final String displayName;
    private final String description;
    private final String c1;
    private final String c2;
    private final String c3;
    private final String c4;

    AccentPalette(String displayName, String description,
                  String c1, String c2, String c3, String c4) {
        this.displayName = displayName;
        this.description = description;
        this.c1 = c1;
        this.c2 = c2;
        this.c3 = c3;
        this.c4 = c4;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }

    /** Color 1 del degradado (inicio). */
    public String c1() { return c1; }
    /** Color 2 del degradado. */
    public String c2() { return c2; }
    /** Color 3 del degradado. */
    public String c3() { return c3; }
    /** Color 4 del degradado (cierre, vuelve a c1 para un loop perfecto). */
    public String c4() { return c4; }

    /** Array ordenado de los 4 colores, util para construir gradientes. */
    public String[] colors() {
        return new String[]{ c1, c2, c3, c4 };
    }

    @Override
    public String toString() {
        return displayName;
    }
}
