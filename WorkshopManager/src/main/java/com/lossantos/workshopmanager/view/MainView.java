package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.view.components.Sidebar;
import com.lossantos.workshopmanager.view.components.TopBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;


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

    private final BorderPane root = new BorderPane();
    private final StackPane contentArea = new StackPane();
    private final TopBar topBar = new TopBar();
    private final Sidebar sidebar = new Sidebar();

    private Runnable onLogout = () -> { };

    public MainView() {
        build();
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    public Region getRoot() {
        return root;
    }

    private void build() {
        root.getStyleClass().add("main-root");

        contentArea.getStyleClass().add("content-area");

        BorderPane rightSide = new BorderPane();
        rightSide.setTop(topBar);
        rightSide.setCenter(contentArea);

        root.setLeft(sidebar);
        root.setCenter(rightSide);

        // navegacion
        sidebar.setOnNavigate(this::navigate);
        sidebar.setOnLogout(() -> onLogout.run());

        // vista inicial
        navigate("dashboard");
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
