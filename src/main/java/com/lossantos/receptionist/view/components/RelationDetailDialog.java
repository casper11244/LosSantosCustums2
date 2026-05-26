package com.lossantos.receptionist.view.components;

import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.RelationService;
import com.lossantos.receptionist.service.RelationService.Relacion360;
import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.util.Icons;
import com.lossantos.receptionist.util.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.List;
import java.util.function.Function;

/**
 * Panel modal de <b>detalle 360&deg;</b>.
 *
 * <p>Muestra, a partir de una entidad, todo lo que esta vinculado con ella:
 * cliente, vehiculos, citas, servicios, pagos, facturas, historial y
 * mecanicos. Cada bloque es una tarjeta con su propia tabla; arriba se
 * muestran tarjetas resumen (KPI) con los totales.</p>
 *
 * <p>El panel solo <b>presenta</b> datos: la resolucion de relaciones la hace
 * {@link RelationService}. Asi la vista no conoce como se cruzan los IDs.</p>
 *
 * <p>Uso tipico desde una vista:</p>
 * <pre>
 *   RelationDetailDialog.show(RelationService.detalleCliente(cliente));
 * </pre>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class RelationDetailDialog {

    private RelationDetailDialog() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Construye y muestra el panel de detalle para un paquete de relaciones.
     *
     * @param rel paquete de relaciones ya resuelto por {@link RelationService}
     */
    public static void show(Relacion360 rel) {
        Stage stage = new Stage();

        // ---- Encabezado ----
        VBox header = buildHeader(rel);

        // ---- Cuerpo: KPIs + secciones ----
        VBox body = new VBox(16);
        body.setPadding(new Insets(20, 24, 24, 24));
        body.getStyleClass().add("dialog-body");
        body.getChildren().add(buildResumen(rel));

        if (rel.cliente() != null) {
            body.getChildren().add(buildClienteCard(rel.cliente()));
        }

        // Secciones de tablas. Cada una solo se agrega si tiene datos,
        // para no llenar el panel de tablas vacias.
        agregarSeccionVehiculos(body, rel.vehiculos());
        agregarSeccionCitas(body, rel.citas());
        agregarSeccionServicios(body, rel.servicios());
        agregarSeccionPagos(body, rel.pagos());
        agregarSeccionFacturas(body, rel.facturas());
        agregarSeccionHistorial(body, rel.historial());
        agregarSeccionMecanicos(body, rel.mecanicos());

        if (body.getChildren().size() <= 1) {
            body.getChildren().add(buildVacio());
        }

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPannable(true);
        scroll.getStyleClass().add("dialog-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        double screenH = Screen.getPrimary().getVisualBounds().getHeight();
        double screenW = Screen.getPrimary().getVisualBounds().getWidth();
        scroll.setPrefViewportHeight(Math.min(screenH * 0.66, 620));
        scroll.setMaxHeight(screenH * 0.78);

        // ---- Pie con boton cerrar ----
        Button cerrar = PageFactory.iconButton(
                Icons.logout(), "Cerrar", "btn-primary");
        cerrar.setOnAction(e -> stage.close());
        HBox actions = new HBox(12, PageFactory.spacer(), cerrar);
        actions.getStyleClass().add("dialog-actions");
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(12, 24, 20, 24));

        // ---- Raiz ----
        VBox root = new VBox(header, separator(), scroll, separator(), actions);
        root.getStyleClass().add("dialog-root");
        double width = Math.min(screenW * 0.80, 880);
        root.setPrefWidth(width);
        root.setMaxHeight(screenH * 0.92);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        ThemeManager.getInstance().register(scene);

        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(scene);
        stage.setTitle("Detalle 360 - " + rel.titulo());
        stage.show();
        Animations.fadeIn(root, 220);
    }

    // ════════════════════════════════════════════════════════════════
    // ENCABEZADO
    // ════════════════════════════════════════════════════════════════

    /**
     * Construye el encabezado con icono de origen, titulo y subtitulo.
     *
     * @param rel paquete de relaciones
     * @return contenedor del encabezado
     */
    private static VBox buildHeader(Relacion360 rel) {
        SVGPath icon = iconoDeOrigen(rel.origen());
        icon.getStyleClass().add("stat-icon");
        StackPane iconWrap = new StackPane(icon);
        iconWrap.getStyleClass().add("stat-icon-wrap");

        Text titulo = new Text(rel.titulo());
        titulo.getStyleClass().add("dialog-title");
        Text subtitulo = new Text(rel.subtitulo());
        subtitulo.getStyleClass().add("page-subtitle");

        VBox textos = new VBox(2, titulo, subtitulo);
        HBox fila = new HBox(14, iconWrap, textos);
        fila.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(fila);
        header.getStyleClass().add("dialog-header");
        header.setPadding(new Insets(20, 24, 14, 24));
        return header;
    }

    // ════════════════════════════════════════════════════════════════
    // RESUMEN DE KPIs
    // ════════════════════════════════════════════════════════════════

    /**
     * Construye la fila de tarjetas resumen con conteos y montos.
     *
     * @param rel paquete de relaciones
     * @return contenedor con las tarjetas KPI
     */
    private static FlowPane buildResumen(Relacion360 rel) {
        FlowPane grid = new FlowPane(12, 12);
        grid.getChildren().addAll(
                kpi("Vehiculos", String.valueOf(rel.vehiculos().size()),
                        Icons.cars(), "accent-blue"),
                kpi("Citas", String.valueOf(rel.citas().size()),
                        Icons.calendar(), "accent-purple"),
                kpi("Servicios", String.valueOf(rel.servicios().size()),
                        Icons.wrench(), "accent-amber"),
                kpi("Pagos", String.valueOf(rel.pagos().size()),
                        Icons.payment(), "accent-green"),
                kpi("Facturas", String.valueOf(rel.facturas().size()),
                        Icons.invoice(), "accent-blue"),
                kpi("Total pagado", "$ " + money(rel.totalPagado()),
                        Icons.payment(), "accent-green"),
                kpi("Saldo pendiente", "$ " + money(rel.saldoPendiente()),
                        Icons.alert(),
                        rel.saldoPendiente() > 0 ? "accent-amber" : "accent-green"));
        return grid;
    }

    /**
     * Construye una tarjeta KPI compacta.
     *
     * @param titulo etiqueta inferior
     * @param valor  valor destacado
     * @param icon   icono
     * @param accent clase de acento ({@code accent-blue}, etc.)
     * @return tarjeta KPI
     */
    private static VBox kpi(String titulo, String valor,
                            SVGPath icon, String accent) {
        icon.getStyleClass().add("stat-icon");
        StackPane iconWrap = new StackPane(icon);
        iconWrap.getStyleClass().add("stat-icon-wrap");

        Text valueText = new Text(valor);
        valueText.getStyleClass().add("stat-value");
        Text titleText = new Text(titulo);
        titleText.getStyleClass().add("stat-title");

        VBox textos = new VBox(2, valueText, titleText);
        HBox fila = new HBox(12, iconWrap, textos);
        fila.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(fila);
        card.getStyleClass().addAll("stat-card", accent);
        card.setMinWidth(190);
        card.setPrefWidth(190);
        return card;
    }

    // ════════════════════════════════════════════════════════════════
    // TARJETA DEL CLIENTE
    // ════════════════════════════════════════════════════════════════

    /**
     * Construye una tarjeta con los datos del cliente raiz.
     *
     * @param cliente cliente a mostrar
     * @return tarjeta con los datos del cliente
     */
    private static VBox buildClienteCard(Models.Cliente cliente) {
        FlowPane datos = new FlowPane(28, 8);
        datos.getChildren().addAll(
                dato("Nombre", cliente.nombreCompleto()),
                dato("RFC", cliente.rfc()),
                dato("Telefono", cliente.telefono()),
                dato("Correo", cliente.correo()),
                dato("Direccion", cliente.direccion()));
        return seccion("Cliente", Icons.user(), datos);
    }

    /**
     * Construye un bloque "etiqueta + valor" para la tarjeta de cliente.
     *
     * @param etiqueta nombre del campo
     * @param valor    valor del campo
     * @return bloque vertical etiqueta/valor
     */
    private static VBox dato(String etiqueta, String valor) {
        Label lbl = new Label(etiqueta.toUpperCase());
        lbl.getStyleClass().add("form-label");
        Text val = new Text((valor == null || valor.isBlank()) ? "-" : valor);
        val.getStyleClass().add("stat-title");
        return new VBox(3, lbl, val);
    }

    // ════════════════════════════════════════════════════════════════
    // SECCIONES DE TABLAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Agrega la seccion de vehiculos si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items vehiculos a mostrar
     */
    private static void agregarSeccionVehiculos(
            VBox body, List<Models.Vehiculo> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Vehiculo> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", v -> String.valueOf(v.idVehiculo())),
                col("Propietario", Models.Vehiculo::clienteNombre),
                col("Vehiculo", Models.Vehiculo::descripcion),
                col("Placas", Models.Vehiculo::placas),
                col("Color", Models.Vehiculo::color),
                col("Kilometraje", v -> String.format("%,d km", v.kilometraje())));
        body.getChildren().add(seccion(
                "Vehiculos (" + items.size() + ")", Icons.cars(), t));
    }

    /**
     * Agrega la seccion de citas si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items citas a mostrar
     */
    private static void agregarSeccionCitas(
            VBox body, List<Models.Cita> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Cita> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", c -> String.valueOf(c.idCita())),
                col("Vehiculo", Models.Cita::vehiculoDescripcion),
                col("Cliente", Models.Cita::clienteNombre),
                col("Fecha y hora", Models.Cita::fechaHora),
                col("Estado", Models.Cita::estadoCita),
                col("Motivo cancelacion", c -> c.motivoCancelacion() == null
                        ? "-" : c.motivoCancelacion()));
        body.getChildren().add(seccion(
                "Citas (" + items.size() + ")", Icons.calendar(), t));
    }

    /**
     * Agrega la seccion de servicios si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items servicios a mostrar
     */
    private static void agregarSeccionServicios(
            VBox body, List<Models.Servicio> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Servicio> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", s -> String.valueOf(s.idServicio())),
                col("Vehiculo", Models.Servicio::vehiculoDescripcion),
                col("Cliente", Models.Servicio::clienteNombre),
                col("Tipo", Models.Servicio::tipoServicio),
                col("Estado", Models.Servicio::estadoServicio),
                col("Total", s -> "$ " + money(s.total())),
                col("Fecha", Models.Servicio::fechaRegistro));
        body.getChildren().add(seccion(
                "Servicios (" + items.size() + ")", Icons.wrench(), t));
    }

    /**
     * Agrega la seccion de pagos si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items pagos a mostrar
     */
    private static void agregarSeccionPagos(
            VBox body, List<Models.Pago> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Pago> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", p -> String.valueOf(p.idPago())),
                col("Servicio", p -> "Servicio #" + p.idServicio()),
                col("Cliente", Models.Pago::clienteNombre),
                col("Tipo", Models.Pago::tipoPago),
                col("Metodo", Models.Pago::metodo),
                col("Estado", Models.Pago::estadoPago),
                col("Monto", p -> "$ " + money(p.monto())),
                col("Referencia", Models.Pago::referencia));
        body.getChildren().add(seccion(
                "Pagos (" + items.size() + ")", Icons.payment(), t));
    }

    /**
     * Agrega la seccion de facturas si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items facturas a mostrar
     */
    private static void agregarSeccionFacturas(
            VBox body, List<Models.Facturacion> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Facturacion> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", f -> String.valueOf(f.idFacturacion())),
                col("Pago", f -> "Pago #" + f.idPago()),
                col("Cliente", Models.Facturacion::clienteNombre),
                col("RFC", Models.Facturacion::rfcCliente),
                col("Monto", f -> "$ " + money(f.monto())),
                col("Fecha", Models.Facturacion::fecha),
                col("Taller", Models.Facturacion::taller));
        body.getChildren().add(seccion(
                "Facturacion (" + items.size() + ")", Icons.invoice(), t));
    }

    /**
     * Agrega la seccion de historial si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items registros de historial a mostrar
     */
    private static void agregarSeccionHistorial(
            VBox body, List<Models.HistorialVehiculo> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.HistorialVehiculo> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", h -> String.valueOf(h.idHistorial())),
                col("Vehiculo", Models.HistorialVehiculo::vehiculoDescripcion),
                col("Cliente", Models.HistorialVehiculo::clienteNombre),
                col("Servicio", Models.HistorialVehiculo::tipoServicio),
                col("Estado", Models.HistorialVehiculo::estadoServicio),
                col("Fecha", Models.HistorialVehiculo::fechaServicio),
                col("Observaciones", Models.HistorialVehiculo::observaciones));
        body.getChildren().add(seccion(
                "Historial de servicio (" + items.size() + ")",
                Icons.history(), t));
    }

    /**
     * Agrega la seccion de mecanicos disponibles si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items mecanicos a mostrar
     */
    private static void agregarSeccionMecanicos(
            VBox body, List<Models.Mecanico> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Mecanico> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", m -> String.valueOf(m.idMecanico())),
                col("Nombre", Models.Mecanico::nombreCompleto),
                col("Especialidad", Models.Mecanico::especialidad),
                col("Certificaciones", Models.Mecanico::certificaciones),
                col("Disponibilidad", Models.Mecanico::disponibilidadTexto));
        body.getChildren().add(seccion(
                "Mecanicos disponibles (" + items.size() + ")",
                Icons.mechanic(), t));
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES DE CONSTRUCCION
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una tarjeta de seccion con titulo, icono y contenido.
     *
     * @param titulo    titulo de la seccion
     * @param icon      icono de la seccion
     * @param contenido nodo de contenido (tabla, datos, etc.)
     * @return tarjeta de seccion
     */
    private static VBox seccion(String titulo, SVGPath icon,
                                Region contenido) {
        icon.getStyleClass().add("stat-icon");
        StackPane iconWrap = new StackPane(icon);
        iconWrap.getStyleClass().add("stat-icon-wrap");
        iconWrap.setMinSize(34, 34);
        iconWrap.setMaxSize(34, 34);
        iconWrap.setScaleX(0.74);
        iconWrap.setScaleY(0.74);

        Text tituloText = new Text(titulo);
        tituloText.getStyleClass().add("section-title");

        HBox cabecera = new HBox(8, iconWrap, tituloText);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12, cabecera, contenido);
        card.getStyleClass().add("table-card");
        card.setPadding(new Insets(14, 16, 14, 16));
        return card;
    }

    /**
     * Crea una tabla compacta de altura limitada para usarse en una seccion.
     *
     * @param data datos de la tabla
     * @param <T>  tipo de fila
     * @return tabla configurada
     */
    private static <T> TableView<T> tablaCompacta(List<T> data) {
        TableView<T> table = PageFactory.tableOf(data);
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // Alto acotado: cabecera (44) + filas visibles (44 c/u, max 6).
        int filas = Math.min(Math.max(data.size(), 1), 6);
        table.setPrefHeight(44 + filas * 44 + 6);
        table.setMinHeight(44 + 44 + 6);
        return table;
    }

    /**
     * Crea una columna de texto (atajo de {@link PageFactory#col}).
     *
     * @param header    titulo de la columna
     * @param extractor funcion que obtiene el texto de la fila
     * @param <T>       tipo de fila
     * @return columna configurada
     */
    private static <T> TableColumn<T, String> col(
            String header, Function<T, String> extractor) {
        return PageFactory.col(header, extractor);
    }

    /**
     * Construye el bloque que se muestra cuando no hay nada relacionado.
     *
     * @return tarjeta de estado vacio
     */
    private static VBox buildVacio() {
        Text msg = new Text("No se encontraron registros vinculados.");
        msg.getStyleClass().add("page-subtitle");
        VBox box = new VBox(msg);
        box.getStyleClass().add("table-card");
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(32));
        return box;
    }

    /**
     * Selecciona el icono adecuado segun el tipo de entidad de origen.
     *
     * @param origen tipo de entidad
     * @return icono correspondiente
     */
    private static SVGPath iconoDeOrigen(RelationService.Origen origen) {
        return switch (origen) {
            case CLIENTE  -> Icons.user();
            case VEHICULO -> Icons.cars();
            case CITA     -> Icons.calendar();
            case SERVICIO -> Icons.wrench();
            case PAGO     -> Icons.payment();
            case FACTURA  -> Icons.invoice();
        };
    }

    /**
     * Crea una linea separadora horizontal con estilo de dialogo.
     *
     * @return region separadora
     */
    private static Region separator() {
        Region line = new Region();
        line.getStyleClass().add("dialog-separator");
        line.setMinHeight(1);
        line.setPrefHeight(1);
        return line;
    }

    /**
     * Formatea un valor numerico como cantidad de dinero.
     *
     * @param amount cantidad a formatear
     * @return cadena con dos decimales y separador de miles
     */
    private static String money(double amount) {
        return String.format("%,.2f", amount);
    }
}
