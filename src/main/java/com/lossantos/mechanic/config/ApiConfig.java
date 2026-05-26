package com.lossantos.mechanic.config;

import java.util.Base64;
import java.util.prefs.Preferences;

/**
 * Configuracion central de conexion a la API REST de SantosCustoms para la
 * interfaz del Mecanico.
 *
 * <p>El usuario solo necesita capturar la IP:PUERTO (ej.
 * {@code 192.168.191.15:8080}). El software construye automaticamente el
 * resto de la URL: {@code http://{host}/api/{recurso}}.</p>
 *
 * <p>Tambien permite sobreescribir manualmente el endpoint de cada recurso
 * por si la API cambia rutas en el futuro. Todo se persiste con
 * {@link Preferences} (no requiere base de datos).</p>
 *
 * <p><b>NOTA:</b> en esta entrega la aplicacion es <b>pura interfaz</b>. La
 * configuracion se guarda y se lee, pero NO se realiza ninguna llamada HTTP
 * real: los datos provienen de {@code MockDataProvider}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class ApiConfig {

    /** Instancia unica (patron Singleton). */
    private static final ApiConfig INSTANCE = new ApiConfig();

    /** Nodo de preferencias donde se persiste la configuracion. */
    private static final Preferences PREFS =
            Preferences.userRoot().node("com/lossantos/mechanic");

    // ---- Claves de persistencia ----
    private static final String KEY_HOST   = "api.host";
    private static final String KEY_SCHEME = "api.scheme";
    private static final String KEY_USER   = "api.basic.user";
    private static final String KEY_PASS   = "api.basic.pass";
    private static final String KEY_THEME  = "ui.theme";
    private static final String KEY_PREFIX = "api.prefix";
    private static final String KEY_ANIM   = "ui.animations";
    private static final String KEY_MECANICO = "api.mecanico.id";
    private static final String KEY_TALLER = "api.taller.id";

    // ---- Valores por defecto ----
    private static final String DEFAULT_HOST   = "localhost:8080";
    private static final String DEFAULT_SCHEME = "http";
    private static final String DEFAULT_USER   = "admin";
    private static final String DEFAULT_PASS   = "tese2026";
    private static final String DEFAULT_PREFIX = "/api";

    /** Mecanico por defecto que ha iniciado sesion en la interfaz. */
    private static final int DEFAULT_MECANICO = 1;

    /** Taller por defecto al que pertenece el mecanico. */
    private static final int DEFAULT_TALLER = 1;

    /**
     * Bandera global para alternar entre datos simulados y la API real.
     * Mientras sea {@code true} la app NO realiza peticiones HTTP.
     */
    public static final boolean USE_MOCK_DATA = false;

    /** Tiempo de espera de conexion, en segundos. */
    public static final int TIMEOUT_SECONDS = 15;

    private ApiConfig() {
        // Constructor privado: patron Singleton
    }

    /** @return la instancia unica de configuracion */
    public static ApiConfig getInstance() {
        return INSTANCE;
    }

    // =====================================================================
    //  HOST / ESQUEMA / PREFIJO
    // =====================================================================

    /** @return solo IP:PUERTO, ej. {@code 192.168.191.15:8080} */
    public String getHost() {
        return PREFS.get(KEY_HOST, DEFAULT_HOST);
    }

    /** @param host nuevo host (IP:PUERTO) */
    public void setHost(String host) {
        PREFS.put(KEY_HOST, host == null ? DEFAULT_HOST : host.trim());
    }

    /** @return esquema de conexion (http o https) */
    public String getScheme() {
        return PREFS.get(KEY_SCHEME, DEFAULT_SCHEME);
    }

    /** @param scheme nuevo esquema */
    public void setScheme(String scheme) {
        PREFS.put(KEY_SCHEME, scheme == null ? DEFAULT_SCHEME : scheme.trim());
    }

    /** @return prefijo de la API, ej. {@code /api} */
    public String getApiPrefix() {
        return PREFS.get(KEY_PREFIX, DEFAULT_PREFIX);
    }

    /** @param prefix nuevo prefijo de la API */
    public void setApiPrefix(String prefix) {
        PREFS.put(KEY_PREFIX, prefix == null ? DEFAULT_PREFIX : prefix.trim());
    }

    /** @return URL base completa, ej. {@code http://192.168.191.15:8080} */
    public String getBaseUrl() {
        return getScheme() + "://" + getHost();
    }

    /**
     * Construye la URL de un recurso de la API. Si existe un override manual
     * para ese recurso lo usa; si no, la arma automaticamente.
     *
     * @param resource clave del recurso (ej. {@code servicio})
     * @return URL completa del recurso
     */
    public String resolveEndpoint(String resource) {
        String override = PREFS.get("api.endpoint." + resource, "");
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        return getBaseUrl() + getApiPrefix() + "/" + resource;
    }

    /**
     * Guarda un endpoint manual para un recurso especifico.
     *
     * @param resource clave del recurso
     * @param fullUrl  URL completa (o {@code null}/vacio para limpiar)
     */
    public void setEndpointOverride(String resource, String fullUrl) {
        if (fullUrl == null || fullUrl.isBlank()) {
            PREFS.remove("api.endpoint." + resource);
        } else {
            PREFS.put("api.endpoint." + resource, fullUrl.trim());
        }
    }

    /**
     * @param resource clave del recurso
     * @return el override manual del recurso, o cadena vacia si no hay
     */
    public String getEndpointOverride(String resource) {
        return PREFS.get("api.endpoint." + resource, "");
    }

    // =====================================================================
    //  AUTENTICACION BASIC
    // =====================================================================

    /** @return usuario de HTTP Basic Auth */
    public String getBasicUser() {
        return PREFS.get(KEY_USER, DEFAULT_USER);
    }

    /** @param user nuevo usuario */
    public void setBasicUser(String user) {
        PREFS.put(KEY_USER, user == null ? "" : user.trim());
    }

    /** @return contrasena de HTTP Basic Auth */
    public String getBasicPassword() {
        return PREFS.get(KEY_PASS, DEFAULT_PASS);
    }

    /** @param pass nueva contrasena */
    public void setBasicPassword(String pass) {
        PREFS.put(KEY_PASS, pass == null ? "" : pass);
    }

    /**
     * Genera el encabezado {@code Authorization} para HTTP Basic Auth.
     *
     * @return cadena {@code "Basic base64(user:pass)"}
     */
    public String getBasicAuthHeader() {
        String raw = getBasicUser() + ":" + getBasicPassword();
        return "Basic " + Base64.getEncoder()
                .encodeToString(raw.getBytes());
    }

    // =====================================================================
    //  MECANICO (sesion actual)
    // =====================================================================

    /**
     * Devuelve el identificador del mecanico que ha iniciado sesion.
     *
     * <p>Se usa para filtrar "Mis Servicios" (los servicios cuyo
     * {@code idMecanico} coincide) y para cargar el perfil correcto desde
     * {@code /api/mecanico}.</p>
     *
     * @return id del mecanico (1 por defecto)
     */
    public int getMecanicoId() {
        return PREFS.getInt(KEY_MECANICO, DEFAULT_MECANICO);
    }

    /**
     * Establece el identificador del mecanico de la sesion.
     *
     * @param mecanicoId nuevo id de mecanico
     */
    public void setMecanicoId(int mecanicoId) {
        PREFS.putInt(KEY_MECANICO, mecanicoId);
    }

    /**
     * Devuelve el identificador del taller al que pertenece el mecanico.
     *
     * <p>Se usa al registrar o editar un servicio: el campo {@code idTaller}
     * del cuerpo JSON se rellena con este valor.</p>
     *
     * @return id del taller (1 por defecto)
     */
    public int getTallerId() {
        return PREFS.getInt(KEY_TALLER, DEFAULT_TALLER);
    }

    /**
     * Establece el identificador del taller del mecanico.
     *
     * @param tallerId nuevo id de taller
     */
    public void setTallerId(int tallerId) {
        PREFS.putInt(KEY_TALLER, tallerId);
    }

    // =====================================================================
    //  TEMA Y ANIMACIONES
    // =====================================================================

    /** @return tema visual persistido (Nocturno por defecto) */
    public AppTheme getTheme() {
        try {
            return AppTheme.valueOf(PREFS.get(KEY_THEME, AppTheme.NOCTURNO.name()));
        } catch (IllegalArgumentException ex) {
            return AppTheme.NOCTURNO;
        }
    }

    /** @param theme nuevo tema a persistir */
    public void setTheme(AppTheme theme) {
        PREFS.put(KEY_THEME, theme.name());
    }

    /** @return {@code true} si las animaciones estan habilitadas */
    public boolean isAnimationsEnabled() {
        return PREFS.getBoolean(KEY_ANIM, true);
    }

    /** @param enabled habilita o deshabilita las animaciones */
    public void setAnimationsEnabled(boolean enabled) {
        PREFS.putBoolean(KEY_ANIM, enabled);
    }

    // =====================================================================
    //  UTILIDADES
    // =====================================================================

    /** Restablece toda la configuracion a los valores por defecto. */
    public void resetToDefaults() {
        setHost(DEFAULT_HOST);
        setScheme(DEFAULT_SCHEME);
        setApiPrefix(DEFAULT_PREFIX);
        setBasicUser(DEFAULT_USER);
        setBasicPassword(DEFAULT_PASS);
        setMecanicoId(DEFAULT_MECANICO);
        setTheme(AppTheme.NOCTURNO);
        setAnimationsEnabled(true);
        for (ApiResource r : ApiResource.values()) {
            setEndpointOverride(r.getKey(), null);
        }
    }
}
