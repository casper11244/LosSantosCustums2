package com.lossantos.mechanic.view.components;

import com.lossantos.mechanic.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Menu lateral (sidebar) de la interfaz del Mecanico.
 *
 * <p>Contiene el logo de Los Santos Customs y los accesos a las secciones a
 * las que el rol Mecanico tiene acceso:</p>
 *
 * <ul>
 *   <li>Panel — resumen de la carga de trabajo.</li>
 *   <li>Mis Servicios — trabajos asignados.</li>
 *   <li>Vehiculos — consulta de los carros a reparar.</li>
 *   <li>Citas — consulta de citas agendadas.</li>
 *   <li>Mano de Obra — detalle de servicio registrado.</li>
 *   <li>Repuestos Usados — refacciones aplicadas.</li>
 *   <li>Inventario — consulta de stock de repuestos.</li>
 *   <li>Mi Perfil — datos del mecanico.</li>
 * </ul>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class MechanicSidebar extends VBox {

    /** Callback invocado al navegar a una seccion. */
    private Consumer<String> onNavigate = id -> { };

    /** Callback invocado al cerrar sesion. */
    private Runnable onLogout = () -> { };

    /** Items del menu, para gestionar el resaltado del item activo. */
    private final List<HBox> menuItems = new ArrayList<>();

    /**
     * Construye el menu lateral.
     */
    public MechanicSidebar() {
        build();
    }

    /**
     * Define el manejador de navegacion entre secciones.
     *
     * @param handler accion que recibe el id de la seccion destino
     */
    public void setOnNavigate(Consumer<String> handler) {
        this.onNavigate = handler;
    }

    /**
     * Define el manejador de cierre de sesion.
     *
     * @param handler accion a ejecutar al cerrar sesion
     */
    public void setOnLogout(Runnable handler) {
        this.onLogout = handler;
    }

    /**
     * Ensambla el contenido del menu lateral.
     */
    private void build() {
        getStyleClass().add("sidebar");
        setPadding(new Insets(20, 14, 20, 14));
        setSpacing(6);

        // --- Logo de Los Santos Customs ---
        VBox logoBox = new VBox();
        logoBox.setAlignment(Pos.CENTER);
        logoBox.setPadding(new Insets(4, 4, 18, 4));
        try {
            Image logo = new Image(getClass()
                    .getResourceAsStream("/images/logo.png"));
            ImageView logoView = new ImageView(logo);
            logoView.setFitWidth(180);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(true);
            logoBox.getChildren().add(logoView);
        } catch (Exception ex) {
            Label fallback = new Label("LOS SANTOS CUSTOMS");
            fallback.getStyleClass().add("sidebar-logo-text");
            logoBox.getChildren().add(fallback);
        }

        // --- Etiqueta de rol ---
        Label roleTag = new Label("PANEL DE MECANICO");
        roleTag.getStyleClass().add("sidebar-role-tag");
        roleTag.setMaxWidth(Double.MAX_VALUE);
        roleTag.setAlignment(Pos.CENTER);

        // --- Menu de navegacion ---
        VBox menu = new VBox(4);
        menu.getStyleClass().add("sidebar-menu");
        VBox.setVgrow(menu, Priority.ALWAYS);

        addMenuItem(menu, Icons.dashboard(), "Panel",           "dashboard");
        addMenuItem(menu, Icons.wrench(),    "Mis Servicios",   "servicios");
        addMenuItem(menu, Icons.car(),       "Vehiculos",       "vehiculos");
        addMenuItem(menu, Icons.calendar(),  "Citas",           "citas");
        addMenuItem(menu, Icons.checklist(), "Mano de Obra",    "manoObra");
        addMenuItem(menu, Icons.gear(),      "Repuestos Usados","repuestosUsados");
        addMenuItem(menu, Icons.inventory(), "Inventario",      "inventario");
        addMenuItem(menu, Icons.user(),      "Mi Perfil",       "perfil");

        // --- Boton de cierre de sesion ---
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox logoutItem = new HBox(12);
        logoutItem.getStyleClass().addAll("sidebar-item", "sidebar-logout");
        logoutItem.setAlignment(Pos.CENTER_LEFT);
        logoutItem.setPadding(new Insets(12, 14, 12, 14));
        SVGPath logoutIcon = Icons.logout();
        logoutIcon.getStyleClass().add("sidebar-icon");
        Label logoutLabel = new Label("Cerrar sesion");
        logoutLabel.getStyleClass().add("sidebar-label");
        logoutItem.getChildren().addAll(logoutIcon, logoutLabel);
        logoutItem.setOnMouseClicked(e -> onLogout.run());

        getChildren().addAll(logoBox, roleTag, menu, spacer, logoutItem);

        // Resalta la primera seccion por defecto
        if (!menuItems.isEmpty()) {
            setActive(menuItems.get(0));
        }
    }

    /**
     * Agrega un item de navegacion al menu.
     *
     * @param menu contenedor del menu
     * @param icon icono SVG del item
     * @param text texto visible del item
     * @param id   identificador de la seccion destino
     */
    private void addMenuItem(VBox menu, SVGPath icon,
                             String text, String id) {
        HBox item = new HBox(12);
        item.getStyleClass().add("sidebar-item");
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 14, 12, 14));

        icon.getStyleClass().add("sidebar-icon");
        Label label = new Label(text);
        label.getStyleClass().add("sidebar-label");

        item.getChildren().addAll(icon, label);
        item.setOnMouseClicked(e -> {
            setActive(item);
            onNavigate.accept(id);
        });

        menuItems.add(item);
        menu.getChildren().add(item);
    }

    /**
     * Marca un item como activo y desmarca los demas.
     *
     * @param active item que pasa a estar activo
     */
    private void setActive(HBox active) {
        for (HBox item : menuItems) {
            item.getStyleClass().remove("sidebar-item-active");
        }
        active.getStyleClass().add("sidebar-item-active");
    }
}
