package com.lossantos.receptionist.view;

import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.view.components.Notifier;
import com.lossantos.receptionist.view.components.ReceptionistSidebar;
import com.lossantos.receptionist.view.components.TopBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

/**
 * Contenedor principal de la interfaz del Recepcionista.
 *
 * <p>Organiza la pantalla en tres zonas: el menu lateral
 * ({@link ReceptionistSidebar}) a la izquierda, la barra superior
 * ({@link TopBar}) arriba y el area de contenido en el centro, que cambia
 * segun la navegacion.</p>
 *
 * <p>Las vistas ya construidas se guardan en cache para no reconstruirlas
 * cada vez que el recepcionista cambia de seccion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class ReceptionistMainView {

    /** Contenedor raiz de la interfaz. */
    private final BorderPane root = new BorderPane();

    /** Area central donde se muestra la vista activa. */
    private final StackPane contentArea = new StackPane();

    /** Barra superior con titulo y datos del servidor. */
    private final TopBar topBar = new TopBar();

    /** Menu lateral de navegacion. */
    private final ReceptionistSidebar sidebar = new ReceptionistSidebar();

    /** Cache de vistas ya construidas, indexadas por id de seccion. */
    private final Map<String, Region> cache = new HashMap<>();

    /**
     * Construye el contenedor principal.
     */
    public ReceptionistMainView() {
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
        var supplier = ReceptionistViewRegistry.get(viewId);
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
     * Gestiona el cierre de sesion del recepcionista.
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
            case "dashboard"   -> "Panel de Resumen";
            case "clientes"    -> "Clientes";
            case "vehiculos"   -> "Vehiculos";
            case "citas"       -> "Citas";
            case "servicios"   -> "Servicios";
            case "pagos"       -> "Pagos";
            case "facturacion" -> "Facturacion";
            case "mecanicos"   -> "Mecanicos";
            case "inventario"  -> "Inventario";
            case "talleres"    -> "Talleres";
            case "historial"   -> "Historial de Vehiculo";
            case "perfil"      -> "Mi Perfil";
            case "ajustes"     -> "Ajustes";
            default            -> "Panel";
        };
    }
}
