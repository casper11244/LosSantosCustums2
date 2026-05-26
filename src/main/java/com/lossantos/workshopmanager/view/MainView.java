package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.session.LoginRelauncher;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.view.components.LogoutOverlay;
import com.lossantos.workshopmanager.view.components.Sidebar;
import com.lossantos.workshopmanager.view.components.TopBar;
import javafx.animation.PauseTransition;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;


/**
 * Vista principal de WorkshopManager (panel del jefe de taller).
 *
 * Estructura:
 *   +----------------------------------------------+
 *   | Sidebar  |          TopBar                   |
 *   |  (logo)  +-----------------------------------+
 *   |  (menu)  |                                   |
 *   |  (...)   |        Area de contenido          |
 *   |  (logout)|        (enrutada por id)          |
 *   +----------------------------------------------+
 *
 * El contenido se cachea para no reconstruir vistas ya visitadas, y el
 * cambio entre vistas usa una animacion de crossfade.
 */
public class MainView {

    /** Capa raiz: permite mostrar overlays encima de toda la interfaz. */
    private final StackPane overlayHost = new StackPane();

    private final BorderPane root = new BorderPane();
    private final StackPane contentArea = new StackPane();
    private final TopBar topBar = new TopBar();
    private final Sidebar sidebar = new Sidebar();

    private Runnable onLogout = () -> { };

    /** Evita que el cierre de sesion se dispare dos veces. */
    private boolean cerrandoSesion = false;

    public MainView() {
        build();
    }

    /**
     * Define una accion adicional a ejecutar al cerrar sesion, despues de
     * que el login se haya relanzado correctamente (por ejemplo, salir de
     * la aplicacion). Es opcional: el relanzamiento del login y la pantalla
     * de espera ya los gestiona esta vista.
     *
     * @param onLogout accion final de cierre
     */
    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout != null ? onLogout : () -> { };
    }

    public Region getRoot() {
        return overlayHost;
    }

    private void build() {
        root.getStyleClass().add("main-root");

        contentArea.getStyleClass().add("content-area");

        BorderPane rightSide = new BorderPane();
        rightSide.setTop(topBar);
        rightSide.setCenter(contentArea);

        root.setLeft(sidebar);
        root.setCenter(rightSide);

        overlayHost.getChildren().add(root);

        // navegacion
        sidebar.setOnNavigate(this::navigate);
        sidebar.setOnLogout(this::handleLogout);

        // vista inicial
        navigate("dashboard");
    }

    /**
     * Gestiona el cierre de sesion del jefe de taller.
     *
     * <p>Muestra una pantalla de espera a pantalla completa, vuelve a abrir
     * la interfaz de Login como proceso nuevo y, una vez lanzada, ejecuta la
     * accion final de cierre. Asi el usuario nunca ve la pantalla vacia
     * durante el "traslado" entre ventanas.</p>
     */
    private void handleLogout() {
        if (cerrandoSesion) {
            return;
        }
        cerrandoSesion = true;

        // 1) Mostrar de inmediato la pantalla de espera
        LogoutOverlay overlay = new LogoutOverlay("Cerrando sesion...");
        overlayHost.getChildren().add(overlay);
        overlay.playIn();

        // 2) Dar un instante para que la animacion se vea, y relanzar
        PauseTransition espera = new PauseTransition(Duration.millis(620));
        espera.setOnFinished(ev -> {
            overlay.setStatus("Abriendo la pantalla de inicio de sesion...");
            LoginRelauncher.Result res = LoginRelauncher.relaunch();

            if (res.ok()) {
                PauseTransition cierre = new PauseTransition(
                        Duration.millis(480));
                cierre.setOnFinished(e -> onLogout.run());
                cierre.play();
            } else {
                overlayHost.getChildren().remove(overlay);
                cerrandoSesion = false;
                javafx.scene.control.Alert alerta =
                        new javafx.scene.control.Alert(
                                javafx.scene.control.Alert.AlertType.WARNING);
                alerta.setTitle("Cerrar sesion");
                alerta.setHeaderText(null);
                alerta.setContentText(res.message());
                alerta.showAndWait();
            }
        });
        espera.play();
    }

    /** Cambia la vista central segun el id solicitado. */
    private void navigate(String viewId) {
        var supplier = ViewRegistry.get(viewId);
        if (supplier == null) {
            return;
        }

        // Se reconstruye la vista en cada navegacion para que siempre
        // muestre datos frescos del API (no se cachea).
        Region view = supplier.get();

        topBar.setSectionTitle(titleFor(viewId));
        if ("perfil".equals(viewId)) {
            sidebar.refreshUserCard();
        }

        if (contentArea.getChildren().isEmpty()) {
            contentArea.getChildren().add(view);
            Animations.fadeIn(view, 350);
        } else {
            Region outgoing = (Region) contentArea.getChildren().get(0);
            Animations.crossFade(outgoing, view, () -> {
                contentArea.getChildren().setAll(view);
            });
        }
    }

    private String titleFor(String viewId) {
        return switch (viewId) {
            case "dashboard"        -> "Panel de Control";
            case "clientes"         -> "Clientes";
            case "vehiculos"        -> "Vehiculos";
            case "citas"            -> "Citas";
            case "servicios"        -> "Servicios";
            case "repuestos"        -> "Inventario / Repuestos";
            case "proveedores"      -> "Proveedores";
            case "pagos"            -> "Pagos";
            case "facturacion"      -> "Facturacion";
            case "empleados"        -> "Empleados";
            case "mecanicos"        -> "Mecanicos";
            case "talleres"         -> "Talleres";
            case "tipo-servicio"    -> "Tipos de Servicio";
            case "estado-servicio"  -> "Estados de Servicio";
            case "estado-cita"      -> "Estados de Cita";
            case "estado-pago"      -> "Estados de Pago";
            case "tipo-pago"        -> "Tipos de Pago";
            case "metodo"           -> "Metodos de Pago";
            case "marcas"           -> "Marcas";
            case "categorias"       -> "Categorias";
            case "ajustes"          -> "Ajustes";
            case "perfil"           -> "Mi Perfil";
            default                 -> "WorkshopManager";
        };
    }
}
