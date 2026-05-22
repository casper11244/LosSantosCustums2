package com.lossantos.workshopmanager.util;

import com.lossantos.workshopmanager.config.AppTheme;
import com.lossantos.workshopmanager.config.ApiConfig;
import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Gestor central de temas visuales.
 *
 * Mantiene una lista de escenas registradas y, cuando el usuario cambia de tema
 * en el apartado de Ajustes, vuelve a aplicar las hojas de estilo a todas ellas.
 *
 * Tambien notifica a los listeners (por ejemplo para refrescar iconos o colores
 * que se calculan en codigo).
 */
public final class ThemeManager {

    private static final ThemeManager INSTANCE = new ThemeManager();

    /** CSS base, comun a todos los temas. */
    private static final String BASE_CSS =
            "/com/lossantos/workshopmanager/styles/base.css";

    private final List<Scene> scenes = new ArrayList<>();
    private final List<Consumer<AppTheme>> listeners = new ArrayList<>();

    private AppTheme current;

    private ThemeManager() {
        this.current = ApiConfig.getInstance().getTheme();
    }

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    public AppTheme getCurrentTheme() {
        return current;
    }

    /** Registra una escena para que reciba cambios de tema. */
    public void register(Scene scene) {
        if (scene != null && !scenes.contains(scene)) {
            scenes.add(scene);
            applyTo(scene);
        }
    }

    public void unregister(Scene scene) {
        scenes.remove(scene);
    }

    /** Agrega un listener que se ejecuta cada vez que cambia el tema. */
    public void addListener(Consumer<AppTheme> listener) {
        listeners.add(listener);
    }

    /** Cambia el tema, lo persiste y refresca todas las escenas. */
    public void setTheme(AppTheme theme) {
        this.current = theme;
        ApiConfig.getInstance().setTheme(theme);
        scenes.forEach(this::applyTo);
        listeners.forEach(l -> l.accept(theme));
    }

    /** Aplica el CSS base + el del tema actual a una escena concreta. */
    private void applyTo(Scene scene) {
        scene.getStylesheets().clear();

        // Cargar CSS base - intentar con dos métodos de carga
        java.net.URL baseUrl = getClass().getResource(BASE_CSS);
        if (baseUrl == null) {
            baseUrl = Thread.currentThread().getContextClassLoader()
                    .getResource("com/lossantos/workshopmanager/styles/base.css");
        }
        if (baseUrl != null) {
            try {
                scene.getStylesheets().add(baseUrl.toExternalForm());
            } catch (Exception ex) {
                System.err.println("[ThemeManager] Error al cargar base.css: " + ex.getMessage());
            }
        } else {
            System.err.println("[ThemeManager] No se encontro base.css en el classpath");
        }

        // Cargar tema actual
        if (current != null) {
            String themeResource = current.getResourcePath();
            java.net.URL themeUrl = getClass().getResource(themeResource);
            if (themeUrl == null) {
                String normalizedPath = themeResource.startsWith("/")
                        ? themeResource.substring(1)
                        : themeResource;
                themeUrl = Thread.currentThread().getContextClassLoader().getResource(normalizedPath);
            }
            if (themeUrl != null) {
                try {
                    scene.getStylesheets().add(themeUrl.toExternalForm());
                } catch (Exception ex) {
                    System.err.println("[ThemeManager] Error al cargar tema " + current.getCssFile() + ": " + ex.getMessage());
                }
            } else {
                System.err.println("[ThemeManager] No se encontro el tema: " + current.getCssFile());
            }
        }
    }
}
