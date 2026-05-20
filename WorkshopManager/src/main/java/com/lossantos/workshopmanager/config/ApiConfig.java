package com.lossantos.workshopmanager.config;
import java.util.prefs.Preferences;
import java.util.Base64;
public class ApiConfig {
    private static final Preferences PREFS = Preferences.userNodeForPackage(ApiConfig.class);
    private static final String PREF_API_HOST = "api_host";
    private static final String PREF_API_PORT = "api_port";
    private static final String PREF_USERNAME = "username";
    private static final String PREF_PASSWORD = "password";
    private static final String DEFAULT_HOST = "192.168.191.15";
    private static final String DEFAULT_PORT = "8080";
    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "tese2026";
    static {
        if (PREFS.get(PREF_API_HOST, null) == null) {
            PREFS.put(PREF_API_HOST, DEFAULT_HOST);
            PREFS.put(PREF_API_PORT, DEFAULT_PORT);
            PREFS.put(PREF_USERNAME, DEFAULT_USERNAME);
            PREFS.put(PREF_PASSWORD, DEFAULT_PASSWORD);
        }
    }
    public static String getHost() { return PREFS.get(PREF_API_HOST, DEFAULT_HOST); }
    public static String getPort() { return PREFS.get(PREF_API_PORT, DEFAULT_PORT); }
    public static String getUsername() { return PREFS.get(PREF_USERNAME, DEFAULT_USERNAME); }
    public static String getPassword() { return PREFS.get(PREF_PASSWORD, DEFAULT_PASSWORD); }
    public static void setHost(String host) { PREFS.put(PREF_API_HOST, host); }
    public static void setPort(String port) { PREFS.put(PREF_API_PORT, port); }
    public static void setUsername(String username) { PREFS.put(PREF_USERNAME, username); }
    public static void setPassword(String password) { PREFS.put(PREF_PASSWORD, password); }
    public static String getBaseUrl() {
        return "http://" + getHost() + ":" + getPort();
    }
    public static String getBasicAuthHeader() {
        String credentials = getUsername() + ":" + getPassword();
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }
}
