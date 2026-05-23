package com.lossantos.login.config;

import java.util.Base64;
import java.util.prefs.Preferences;

/**
 * Configuracion persistente de la interfaz de Login - Los Santos Customs.
 *
 * Reune en un solo lugar:
 *   - la conexion a la API (IP:PUERTO, esquema, prefijo, credenciales),
 *   - las preferencias visuales del login (paleta de acento, glow,
 *     velocidad del borde, blur, fondo animado...).
 *
 * Todo se persiste con java.util.prefs.Preferences, asi que las elecciones
 * del usuario sobreviven entre ejecuciones (no requiere base de datos).
 *
 * La IP del servidor NO es fija: el usuario la captura en el panel de
 * Ajustes. Por eso nunca se asume "localhost".
 */
public final class LoginConfig {

    private static final LoginConfig INSTANCE = new LoginConfig();

    private static final Preferences PREFS =
            Preferences.userRoot().node("com/lossantos/login");

    // ---- Claves de conexion ----
    private static final String KEY_HOST   = "api.host";
    private static final String KEY_SCHEME = "api.scheme";
    private static final String KEY_PREFIX = "api.prefix";
    private static final String KEY_USER   = "api.basic.user";
    private static final String KEY_PASS   = "api.basic.pass";

    // ---- Claves visuales ----
    private static final String KEY_PALETTE      = "ui.palette";
    private static final String KEY_GLOW         = "ui.glow";
    private static final String KEY_SPEED        = "ui.speed";
    private static final String KEY_BLUR         = "ui.blur";
    private static final String KEY_BG_PARTICLES = "ui.bg.particles";
    private static final String KEY_BG_GRID      = "ui.bg.grid";
    private static final String KEY_BORDER_ANIM  = "ui.border.anim";
    private static final String KEY_REMEMBER     = "ui.remember.email";
    private static final String KEY_LAST_EMAIL   = "ui.last.email";

    // ---- Valores por defecto ----
    private static final String  DEF_HOST   = "192.168.191.15:8080";
    private static final String  DEF_SCHEME = "http";
    private static final String  DEF_PREFIX = "/api";
    private static final String  DEF_USER   = "admin";
    private static final String  DEF_PASS   = "tese2026";

    private static final String  DEF_PALETTE      = "DEEP_PURPLE";
    private static final int     DEF_GLOW         = 45;
    private static final int     DEF_SPEED        = 38;
    private static final int     DEF_BLUR         = 55;
    private static final boolean DEF_BG_PARTICLES = true;
    private static final boolean DEF_BG_GRID      = false;
    private static final boolean DEF_BORDER_ANIM  = true;
    private static final boolean DEF_REMEMBER     = false;

    private LoginConfig() { }

    public static LoginConfig getInstance() {
        return INSTANCE;
    }

    // =====================================================================
    //  CONEXION A LA API
    // =====================================================================

    /** Devuelve solo IP:PUERTO, ej. "192.168.191.15:8080". */
    public String getHost() {
        return PREFS.get(KEY_HOST, DEF_HOST);
    }

    public void setHost(String host) {
        PREFS.put(KEY_HOST, host == null ? DEF_HOST : host.trim());
    }

    public String getScheme() {
        return PREFS.get(KEY_SCHEME, DEF_SCHEME);
    }

    public void setScheme(String scheme) {
        PREFS.put(KEY_SCHEME, scheme == null ? DEF_SCHEME : scheme.trim());
    }

    public String getApiPrefix() {
        return PREFS.get(KEY_PREFIX, DEF_PREFIX);
    }

    public void setApiPrefix(String prefix) {
        PREFS.put(KEY_PREFIX, prefix == null ? DEF_PREFIX : prefix.trim());
    }

    /** URL base completa, ej. "http://192.168.191.15:8080". */
    public String getBaseUrl() {
        return getScheme() + "://" + getHost();
    }

    /** URL completa del endpoint de login. */
    public String getLoginEndpoint() {
        return getBaseUrl() + getApiPrefix() + "/autenticacion/login";
    }

    /**
     * URL del portal web de clientes (simulado). Usa el mismo host configurado
     * en Ajustes para que coincida con el entorno de la API.
     */
    public String getClientePortalUrl() {
        return getBaseUrl() + "/cliente/login";
    }

    public String getBasicUser() {
        return PREFS.get(KEY_USER, DEF_USER);
    }

    public void setBasicUser(String user) {
        PREFS.put(KEY_USER, user == null ? "" : user.trim());
    }

    public String getBasicPassword() {
        return PREFS.get(KEY_PASS, DEF_PASS);
    }

    public void setBasicPassword(String pass) {
        PREFS.put(KEY_PASS, pass == null ? "" : pass);
    }

    /** Cabecera lista para usar: "Basic base64(user:pass)". */
    public String getBasicAuthHeader() {
        String raw = getBasicUser() + ":" + getBasicPassword();
        return "Basic " + Base64.getEncoder()
                .encodeToString(raw.getBytes());
    }

    // =====================================================================
    //  PALETA DE ACENTO
    // =====================================================================
    public AccentPalette getPalette() {
        try {
            return AccentPalette.valueOf(PREFS.get(KEY_PALETTE, DEF_PALETTE));
        } catch (IllegalArgumentException ex) {
            return AccentPalette.DEEP_PURPLE;
        }
    }

    public void setPalette(AccentPalette palette) {
        PREFS.put(KEY_PALETTE, palette == null ? DEF_PALETTE : palette.name());
    }

    // =====================================================================
    //  INTENSIDAD DEL GLOW (0..100)
    // =====================================================================
    public int getGlowIntensity() {
        return clamp(PREFS.getInt(KEY_GLOW, DEF_GLOW));
    }

    public void setGlowIntensity(int value) {
        PREFS.putInt(KEY_GLOW, clamp(value));
    }

    // =====================================================================
    //  VELOCIDAD DE LA ANIMACION DEL BORDE (0..100)
    // =====================================================================
    public int getAnimationSpeed() {
        return clamp(PREFS.getInt(KEY_SPEED, DEF_SPEED));
    }

    public void setAnimationSpeed(int value) {
        PREFS.putInt(KEY_SPEED, clamp(value));
    }

    /** Traduce la velocidad 0..100 a segundos por vuelta del borde conico. */
    public double getRotationSeconds() {
        double t = getAnimationSpeed() / 100.0;
        return 14.0 - (t * 12.0);   // 14 s (lento) .. 2 s (rapido)
    }

    // =====================================================================
    //  BLUR DEL CRISTAL (0..100)
    // =====================================================================
    public int getGlassBlur() {
        return clamp(PREFS.getInt(KEY_BLUR, DEF_BLUR));
    }

    public void setGlassBlur(int value) {
        PREFS.putInt(KEY_BLUR, clamp(value));
    }

    /** Radio de desenfoque gaussiano real (0..28 px). */
    public double getBlurRadius() {
        return getGlassBlur() / 100.0 * 28.0;
    }

    // =====================================================================
    //  FONDO ANIMADO
    // =====================================================================
    public boolean isParticlesEnabled() {
        return PREFS.getBoolean(KEY_BG_PARTICLES, DEF_BG_PARTICLES);
    }

    public void setParticlesEnabled(boolean enabled) {
        PREFS.putBoolean(KEY_BG_PARTICLES, enabled);
    }

    public boolean isGridEnabled() {
        return PREFS.getBoolean(KEY_BG_GRID, DEF_BG_GRID);
    }

    public void setGridEnabled(boolean enabled) {
        PREFS.putBoolean(KEY_BG_GRID, enabled);
    }

    public boolean isBorderAnimEnabled() {
        return PREFS.getBoolean(KEY_BORDER_ANIM, DEF_BORDER_ANIM);
    }

    public void setBorderAnimEnabled(boolean enabled) {
        PREFS.putBoolean(KEY_BORDER_ANIM, enabled);
    }

    // =====================================================================
    //  RECORDAR CORREO
    // =====================================================================
    public boolean isRememberEmail() {
        return PREFS.getBoolean(KEY_REMEMBER, DEF_REMEMBER);
    }

    public void setRememberEmail(boolean remember) {
        PREFS.putBoolean(KEY_REMEMBER, remember);
    }

    public String getLastEmail() {
        return PREFS.get(KEY_LAST_EMAIL, "");
    }

    public void setLastEmail(String email) {
        PREFS.put(KEY_LAST_EMAIL, email == null ? "" : email.trim());
    }

    // =====================================================================
    //  UTILIDADES
    // =====================================================================

    /** Restablece SOLO los efectos visuales (no la conexion). */
    public void resetVisualDefaults() {
        PREFS.put(KEY_PALETTE, DEF_PALETTE);
        PREFS.putInt(KEY_GLOW, DEF_GLOW);
        PREFS.putInt(KEY_SPEED, DEF_SPEED);
        PREFS.putInt(KEY_BLUR, DEF_BLUR);
        PREFS.putBoolean(KEY_BG_PARTICLES, DEF_BG_PARTICLES);
        PREFS.putBoolean(KEY_BG_GRID, DEF_BG_GRID);
        PREFS.putBoolean(KEY_BORDER_ANIM, DEF_BORDER_ANIM);
    }

    /** Restablece la conexion a los valores por defecto. */
    public void resetConnectionDefaults() {
        setHost(DEF_HOST);
        setScheme(DEF_SCHEME);
        setApiPrefix(DEF_PREFIX);
        setBasicUser(DEF_USER);
        setBasicPassword(DEF_PASS);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }
}
