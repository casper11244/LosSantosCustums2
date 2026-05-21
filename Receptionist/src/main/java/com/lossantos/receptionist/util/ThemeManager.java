package com.lossantos.receptionist.util;

import com.lossantos.receptionist.config.ApiConfig;
import com.lossantos.receptionist.config.AppTheme;
import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Gestor centralizado de temas visuales (patron Singleton).
 *
 * <p>Mantiene una lista de escenas registradas y, cuando el usuario cambia
 * de tema en el apartado de Ajustes, vuelve a aplicar las hojas de estilo a
 * todas ellas. El tema elegido se persiste mediante {@link ApiConfig}.</p>
 *
 * <p>Tambien notifica a los listeners suscritos, util para refrescar colores
 * o iconos que se calculan en codigo.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class ThemeManager {

    /** Instancia unica del gestor de temas. */
    private static final ThemeManager INSTANCE = new ThemeManager();

    /** Hoja de estilos base, comun a todos los temas. */
    private static final String BASE_CSS =
            "/com/lossantos/receptionist/styles/base.css";

    /** Escenas registradas a las que se aplican los estilos. */
    private final List<Scene> scenes = new ArrayList<>();

    /** Listeners que reaccionan a los cambios de tema. */
    private final List<Consumer<AppTheme>> listeners = new ArrayList<>();

    /** Tema actualmente activo. */
    private AppTheme current;

    private ThemeManager() {
        // Carga el tema persistido (Nocturno por defecto)
        this.current = ApiConfig.getInstance().getTheme();
    }

    /** @return la instancia unica del gestor de temas */
    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    /** @return el tema actualmente activo */
    public AppTheme getCurrentTheme() {
        return current;
    }

    /**
     * Registra una escena para que reciba los estilos del tema actual y los
     * futuros cambios de tema.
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
     * Da de baja una escena del gestor de temas.
     *
     * @param scene escena a remover
     */
    public void unregister(Scene scene) {
        scenes.remove(scene);
    }

    /**
     * Agrega un listener que se ejecuta cada vez que cambia el tema.
     *
     * @param listener accion a ejecutar con el nuevo tema
     */
    public void addListener(Consumer<AppTheme> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Cambia el tema activo, lo persiste y refresca todas las escenas
     * registradas, notificando ademas a los listeners.
     *
     * @param theme nuevo tema a activar
     */
    public void setTheme(AppTheme theme) {
        this.current = theme;
        ApiConfig.getInstance().setTheme(theme);
        scenes.forEach(this::applyTo);
        listeners.forEach(l -> l.accept(theme));
    }

    /**
     * Aplica la hoja base y la del tema actual a una escena concreta.
     *
     * @param scene escena destino
     */
    private void applyTo(Scene scene) {
        scene.getStylesheets().clear();
        addStylesheet(scene, BASE_CSS);
        addStylesheet(scene, current.getResourcePath());
    }

    /**
     * Agrega una hoja de estilos a la escena de forma segura.
     *
     * @param scene escena destino
     * @param path  ruta del recurso CSS dentro del classpath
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
