package com.lossantos.mechanic.view;

import com.lossantos.mechanic.util.Animations;
import com.lossantos.mechanic.view.components.MechanicSidebar;
import com.lossantos.mechanic.view.components.Notifier;
import com.lossantos.mechanic.view.components.TopBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

/**
 * Contenedor principal de la interfaz del Mecanico.
 *
 * <p>Organiza la pantalla en tres zonas: el menu lateral
 * ({@link MechanicSidebar}) a la izquierda, la barra superior
 * ({@link TopBar}) arriba y el area de contenido en el centro, que cambia
 * segun la navegacion.</p>
 *
 * <p>Las vistas ya construidas se guardan en cache para no reconstruirlas
 * cada vez que el mecanico cambia de seccion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class MechanicMainView {

    /** Contenedor raiz de la interfaz. */
    private final BorderPane root = new BorderPane();

    /** Area central donde se muestra la vista activa. */
    private final StackPane contentArea = new StackPane();

    /** Barra superior con titulo y datos del mecanico. */
    private final TopBar topBar = new TopBar();

    /** Menu lateral de navegacion. */
    private final MechanicSidebar sidebar = new MechanicSidebar();

    /** Cache de vistas ya construidas, indexadas por id de seccion. */
    private final Map<String, Region> cache = new HashMap<>();

    /**
     * Construye el contenedor principal.
     */
    public MechanicMainView() {
        build();
    }

    /**
     * @return el nodo raiz de la interfaz, listo para una {@code Scene}
     */
    public Region getRoot() {
        return root;
    }

    /**
     * Ensambla la estructura de la interfaz y configura la navegacion.
     */
    private void build() {
        root.getStyleClass().add("main-root");
        contentArea.getStyleClass().add("content-area");

        BorderPane rightSide = new BorderPane();
        rightSide.setTop(topBar);
        rightSide.setCenter(contentArea);

        root.setLeft(sidebar);
        root.setCenter(rightSide);

        sidebar.setOnNavigate(this::navigate);
        sidebar.setOnLogout(this::handleLogout);

        // Vista inicial: el panel de resumen
        navigate("dashboard");
    }

    /**
     * Navega a una seccion: obtiene su vista (de cache o nueva), actualiza
     * el titulo de la barra y aplica la transicion visual.
     *
     * @param viewId identificador de la seccion destino
     */
    private void navigate(String viewId) {
        var supplier = MechanicViewRegistry.get(viewId);
        if (supplier == null) {
            return;
        }

        Region view = cache.computeIfAbsent(viewId, id -> supplier.get());
        topBar.setSectionTitle(titleFor(viewId));

        if (contentArea.getChildren().isEmpty()) {
            contentArea.getChildren().add(view);
            Animations.fadeIn(view, 320);
        } else {
            Region outgoing = (Region) contentArea.getChildren().get(0);
            Animations.crossFade(outgoing, view,
                    () -> contentArea.getChildren().setAll(view));
        }
    }

    /**
     * Gestiona el cierre de sesion del mecanico.
     */
    private void handleLogout() {
        Notifier.info("Cerrar sesion",
                "Funcion disponible cuando la API de autenticacion "
                + "este conectada.");
    }

    /**
     * Devuelve el titulo legible de una seccion.
     *
     * @param viewId identificador de la seccion
     * @return titulo a mostrar en la barra superior
     */
    private String titleFor(String viewId) {
        return switch (viewId) {
            case "dashboard"       -> "Panel de Resumen";
            case "servicios"       -> "Mis Servicios";
            case "vehiculos"       -> "Vehiculos";
            case "citas"           -> "Citas";
            case "manoObra"        -> "Mano de Obra";
            case "repuestosUsados" -> "Repuestos Usados";
            case "inventario"      -> "Inventario de Repuestos";
            case "perfil"          -> "Mi Perfil";
            case "ajustes"         -> "Ajustes";
            default                -> "Panel";
        };
    }
}
