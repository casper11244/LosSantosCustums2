package com.lossantos.workshopmanager.config;

import java.util.Base64;
import java.util.prefs.Preferences;

/**
 * Configuracion central de conexion a la API SantosCustoms.
 *
 * El usuario solo necesita capturar la IP:PUERTO (ej. 192.168.191.15:8080).
 * El software construye automaticamente el resto de la URL:
 *     http://{host}/api/{recurso}
 *
 * Tambien permite sobreescribir manualmente el endpoint de cada recurso por si
 * la API profesional cambia rutas en el futuro.
 *
 * Todo se persiste con java.util.prefs.Preferences (no requiere base de datos).
 *
 * NOTA: En esta entrega es PURA INTERFAZ. La configuracion se guarda y se lee,
 * pero NO se realiza ninguna llamada HTTP real.
 */
public final class ApiConfig {

    private static final ApiConfig INSTANCE = new ApiConfig();

    private static final Preferences PREFS =
            Preferences.userRoot().node("com/lossantos/workshopmanager");

    // ---- Claves de persistencia ----
    private static final String KEY_HOST     = "api.host";
    private static final String KEY_SCHEME   = "api.scheme";
    private static final String KEY_USER     = "api.basic.user";
    private static final String KEY_PASS     = "api.basic.pass";
    private static final String KEY_THEME      = "ui.theme";
    private static final String KEY_PREFIX     = "api.prefix";
    private static final String KEY_EMPLEADO   = "session.empleadoId";

    // ---- Valores por defecto solicitados ----
    private static final String DEFAULT_HOST   = "192.168.191.15:8080";
    private static final String DEFAULT_SCHEME = "http";
    private static final String DEFAULT_USER   = "admin";
    private static final String DEFAULT_PASS   = "tese2026";
    private static final String DEFAULT_PREFIX = "/api";

    private ApiConfig() { }

    public static ApiConfig getInstance() {
        return INSTANCE;
    }

    // =====================================================================
    //  HOST / ESQUEMA
    // =====================================================================

    /** Devuelve solo IP:PUERTO, ej. "192.168.191.15:8080". */
    public String getHost() {
        return PREFS.get(KEY_HOST, DEFAULT_HOST);
    }

    public void setHost(String host) {
        PREFS.put(KEY_HOST, host == null ? DEFAULT_HOST : host.trim());
    }

    public String getScheme() {
        return PREFS.get(KEY_SCHEME, DEFAULT_SCHEME);
    }

    public void setScheme(String scheme) {
        PREFS.put(KEY_SCHEME, scheme == null ? DEFAULT_SCHEME : scheme.trim());
    }

    public String getApiPrefix() {
        return PREFS.get(KEY_PREFIX, DEFAULT_PREFIX);
    }

    public void setApiPrefix(String prefix) {
        PREFS.put(KEY_PREFIX, prefix == null ? DEFAULT_PREFIX : prefix.trim());
    }

    /** URL base completa, ej. "http://192.168.191.15:8080". */
    public String getBaseUrl() {
        return getScheme() + "://" + getHost();
    }

    /**
     * Construye la URL de un recurso de la API.
     * Si existe un override manual para ese recurso lo usa, si no lo arma solo.
     *
     * @param resource clave del recurso (ej. "clientes", "vehiculos")
     */
    public String resolveEndpoint(String resource) {
        String override = PREFS.get("api.endpoint." + resource, "");
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        return getBaseUrl() + getApiPrefix() + "/" + resource;
    }

    /** Guarda un endpoint manual para un recurso especifico. */
    public void setEndpointOverride(String resource, String fullUrl) {
        if (fullUrl == null || fullUrl.isBlank()) {
            PREFS.remove("api.endpoint." + resource);
        } else {
            PREFS.put("api.endpoint." + resource, fullUrl.trim());
        }
    }

    public String getEndpointOverride(String resource) {
        return PREFS.get("api.endpoint." + resource, "");
    }

    // =====================================================================
    //  AUTENTICACION BASIC
    // =====================================================================

    public String getBasicUser() {
        return PREFS.get(KEY_USER, DEFAULT_USER);
    }

    public void setBasicUser(String user) {
        PREFS.put(KEY_USER, user == null ? "" : user.trim());
    }

    public String getBasicPassword() {
        return PREFS.get(KEY_PASS, DEFAULT_PASS);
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
    //  TEMA
    // =====================================================================

    public AppTheme getTheme() {
        try {
            return AppTheme.valueOf(PREFS.get(KEY_THEME, AppTheme.NOCTURNO.name()));
        } catch (IllegalArgumentException ex) {
            return AppTheme.NOCTURNO;
        }
    }

    public void setTheme(AppTheme theme) {
        PREFS.put(KEY_THEME, theme.name());
    }

    // =====================================================================
    //  JEFE DE TALLER (perfil en sidebar)
    // =====================================================================

    /**
     * ID del empleado del jefe de taller. {@code -1} = detectar automaticamente
     * por rol/puesto en GET /api/empleado.
     */
    public int getEmpleadoId() {
        return PREFS.getInt(KEY_EMPLEADO, -1);
    }

    public void setEmpleadoId(int empleadoId) {
        PREFS.putInt(KEY_EMPLEADO, empleadoId);
    }

    // =====================================================================
    //  UTILIDADES
    // =====================================================================

    /** Restablece la configuracion a los valores por defecto. */
    public void resetToDefaults() {
        setHost(DEFAULT_HOST);
        setScheme(DEFAULT_SCHEME);
        setApiPrefix(DEFAULT_PREFIX);
        setBasicUser(DEFAULT_USER);
        setBasicPassword(DEFAULT_PASS);
        setTheme(AppTheme.NOCTURNO);
        for (ApiResource r : ApiResource.values()) {
            setEndpointOverride(r.getKey(), null);
        }
    }
}
