package com.lossantos.workshopmanager.config;
import javafx.scene.paint.Color;
public class AppTheme {
    public static final String DARK_PRIMARY = "#1a1a2e";
    public static final String DARK_SECONDARY = "#16213e";
    public static final String DARK_ACCENT = "#0f3460";
    public static final String DARK_TEXT = "#e0e0e0";
    public static final String DARK_BORDER = "#2d4059";
    public static final String SANTOS_PURPLE = "#7c3aed";
    public static final String SANTOS_GOLD = "#fbbf24";
    public static final String SUCCESS = "#10b981";
    public static final String WARNING = "#f59e0b";
    public static final String DANGER = "#ef4444";
    public static final String INFO = "#3b82f6";
    private static String currentTheme = "DARK";
    public static void loadTheme() {
        setTheme("DARK");
    }
    public static void setTheme(String theme) {
        currentTheme = theme;
    }
    public static String getCurrentTheme() {
        return currentTheme;
    }
    public static String getCurrentCSS() {
        return "";
    }
    public static void toggleTheme() {
        currentTheme = currentTheme.equals("DARK") ? "LIGHT" : "DARK";
    }
    public static Color getPrimaryColor() {
        return currentTheme.equals("DARK") ? Color.web(DARK_PRIMARY) : Color.web("#ffffff");
    }
    public static Color getTextColor() {
        return currentTheme.equals("DARK") ? Color.web(DARK_TEXT) : Color.web("#212121");
    }
}
