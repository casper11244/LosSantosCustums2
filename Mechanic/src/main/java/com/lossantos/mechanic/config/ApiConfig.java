package com.lossantos.mechanic.config;

import java.util.Base64;

/**
 * Configuracion centralizada de la API REST de SantosCustoms.
 *
 * <p>De momento la aplicacion <b>no se conecta</b> a esta API: trabaja con
 * datos simulados ({@code MockDataProvider}). Esta clase queda lista para
 * cuando se habilite la conexion real, sin tener que tocar el resto del
 * codigo.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ApiConfig {

    private ApiConfig() {
        // Clase de constantes, no instanciable
    }

    /** URL base del servidor REST. */
    public static final String BASE_URL = "http://localhost:8080";

    /** Usuario para autenticacion HTTP Basic. */
    private static final String API_USER = "admin";

    /** Contrasena para autenticacion HTTP Basic. */
    private static final String API_PASSWORD = "tese2026";

    /**
     * Bandera global para alternar entre datos simulados y la API real.
     * Mientras sea {@code true} la app NO realiza peticiones HTTP.
     */
    public static final boolean USE_MOCK_DATA = true;

    /** Tiempo de espera de conexion en segundos. */
    public static final int TIMEOUT_SECONDS = 15;

    /**
     * Genera el encabezado {@code Authorization} para HTTP Basic Auth.
     *
     * @return cadena lista para usar como valor del header Authorization
     */
    public static String basicAuthHeader() {
        String credentials = API_USER + ":" + API_PASSWORD;
        String encoded = Base64.getEncoder()
                .encodeToString(credentials.getBytes());
        return "Basic " + encoded;
    }
}
