package com.lossantos.mechanic.util;

import com.lossantos.mechanic.config.AppTheme;
import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Gestor centralizado de temas visuales (patron Singleton).
 *
 * <p>Mantiene el tema activo, aplica las hojas de estilo a las escenas
 * registradas y permite alternar entre tema nocturno y diurno en caliente.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ThemeManager {

    /** Unica instancia del gestor de temas. */
    private static final ThemeManager INSTANCE = new ThemeManager();

    /** Hoja de estilos base, comun a todos los temas. */
    private static final String BASE_CSS = "/styles/base.css";

    /** Escenas registradas a las que se aplican los estilos. */
    private final List<Scene> scenes = new ArrayList<>();

    /** Tema actualmente activo. */
    private AppTheme currentTheme = AppTheme.NIGHT;

    private ThemeManager() {
        // Constructor privado: patron Singleton
    }

    /**
     * @return la instancia unica del gestor de temas
     */
    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    /**
     * Registra una escena para que reciba los estilos del tema actual y de
     * los futuros cambios de tema.
     *
     * @param scene escena a registrar
     */
    public void register(Scene scene) {
        if (scene != null && !scenes.contains(scene)) {
            scenes.add(scene);
            applyTo(scene);
        }
    }

    /**
     * Cambia el tema activo y vuelve a aplicar los estilos a todas las
     * escenas registradas.
     *
     * @param theme nuevo tema a activar
     */
    public void setTheme(AppTheme theme) {
        this.currentTheme = theme;
        scenes.forEach(this::applyTo);
    }

    /**
     * Alterna entre el tema nocturno y el diurno.
     */
    public void toggleTheme() {
        setTheme(currentTheme == AppTheme.NIGHT
                ? AppTheme.DAY
                : AppTheme.NIGHT);
    }

    /**
     * @return el tema actualmente activo
     */
    public AppTheme getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Aplica la hoja base y la del tema actual a una escena concreta.
     *
     * @param scene escena destino
     */
    private void applyTo(Scene scene) {
        scene.getStylesheets().clear();
        addStylesheet(scene, BASE_CSS);
        addStylesheet(scene, currentTheme.stylesheet());
    }

    /**
     * Agrega una hoja de estilos a la escena de forma segura.
     *
     * @param scene escena destino
     * @param path  ruta del recurso CSS
     */
    private void addStylesheet(Scene scene, String path) {
        try {
            String url = Objects.requireNonNull(
                    getClass().getResource(path)).toExternalForm();
            scene.getStylesheets().add(url);
        } catch (Exception ex) {
            System.err.println("[ThemeManager] No se encontro el CSS: " + path);
        }
    }
}
