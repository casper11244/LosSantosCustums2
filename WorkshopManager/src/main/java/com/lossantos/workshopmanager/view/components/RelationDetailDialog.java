package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.CatalogLabels;
import com.lossantos.workshopmanager.service.MecanicoLabels;
import com.lossantos.workshopmanager.service.NameResolver;
import com.lossantos.workshopmanager.service.RelationService;
import com.lossantos.workshopmanager.service.RelationService.Relacion360;
import com.lossantos.workshopmanager.util.Icons;
import com.lossantos.workshopmanager.util.ThemeManager;
import com.lossantos.workshopmanager.util.WindowSizing;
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
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.function.Function;

/**
 * Panel modal de <b>detalle 360&deg;</b> de WorkshopManager.
 *
 * <p>Muestra, a partir de una entidad cualquiera del taller, todo lo que
 * esta vinculado con ella: taller, cliente, empleado, mecanico, proveedor,
 * vehiculos, citas, servicios, pagos, facturas, repuestos, empleados y
 * mecanicos. Cada bloque es una tarjeta con su tabla; arriba hay tarjetas
 * resumen (KPI) con conteos y montos.</p>
 *
 * <p>El panel solo <b>presenta</b> datos: la resolucion de relaciones la
 * hace {@link RelationService}.</p>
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
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Detalle 360 - " + rel.titulo());
        WindowSizing.applyDetailDialog(stage);

        // ---- Encabezado ----
        VBox header = buildHeader(rel);

        // ---- Cuerpo: KPIs + tarjetas de entidad + secciones ----
        VBox body = new VBox(16);
        body.getChildren().add(buildResumen(rel));

        FlowPane fichas = new FlowPane(14, 14);
        if (rel.taller() != null) {
            fichas.getChildren().add(fichaTaller(rel.taller()));
        }
        if (rel.cliente() != null) {
            fichas.getChildren().add(fichaCliente(rel.cliente()));
        }
        if (rel.empleado() != null) {
            fichas.getChildren().add(fichaEmpleado(rel.empleado()));
        }
        if (rel.mecanico() != null) {
            fichas.getChildren().add(fichaMecanico(rel.mecanico()));
        }
        if (rel.proveedor() != null) {
            fichas.getChildren().add(fichaProveedor(rel.proveedor()));
        }
        if (!fichas.getChildren().isEmpty()) {
            body.getChildren().add(fichas);
        }

        agregarSeccionVehiculos(body, rel.vehiculos());
        agregarSeccionCitas(body, rel.citas());
        agregarSeccionServicios(body, rel.servicios());
        agregarSeccionPagos(body, rel.pagos());
        agregarSeccionFacturas(body, rel.facturas());
        agregarSeccionRepuestos(body, rel.repuestos());
        agregarSeccionEmpleados(body, rel.empleados());
        agregarSeccionMecanicos(body, rel.mecanicos());

        if (body.getChildren().size() <= 1) {
            body.getChildren().add(buildVacio());
        }

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("form-scroll");
        scroll.setPannable(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        // ---- Pie ----
        Button cerrar = new Button("Cerrar");
        cerrar.getStyleClass().addAll("btn", "btn-primary");
        cerrar.setDefaultButton(true);
        cerrar.setOnAction(e -> stage.close());
        HBox actions = new HBox(cerrar);
        actions.setAlignment(Pos.CENTER_RIGHT);

        // ---- Raiz ----
        VBox root = new VBox(18, header, scroll, actions);
        root.getStyleClass().add("form-dialog");
        root.setPadding(new Insets(26));

        Scene scene = new Scene(root);
        ThemeManager.getInstance().register(scene);
        stage.setScene(scene);
        stage.showAndWait();
        ThemeManager.getInstance().unregister(scene);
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
        titulo.getStyleClass().add("form-title");
        Text subtitulo = new Text(rel.subtitulo());
        subtitulo.getStyleClass().add("page-subtitle");

        VBox textos = new VBox(2, titulo, subtitulo);
        HBox fila = new HBox(14, iconWrap, textos);
        fila.setAlignment(Pos.CENTER_LEFT);

        return new VBox(fila);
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
                        Icons.invoice(),
                        rel.saldoPendiente() > 0 ? "accent-amber" : "accent-green"));
        return grid;
    }

    /**
     * Construye una tarjeta KPI compacta.
     *
     * @param titulo etiqueta inferior
     * @param valor  valor destacado
     * @param icon   icono
     * @param accent clase de acento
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
        card.setMinWidth(195);
        card.setPrefWidth(195);
        return card;
    }

    // ════════════════════════════════════════════════════════════════
    // FICHAS DE ENTIDAD (datos sueltos en tarjeta)
    // ════════════════════════════════════════════════════════════════

    /**
     * Construye la ficha de datos del taller.
     *
     * @param t taller
     * @return tarjeta de seccion
     */
    private static VBox fichaTaller(Models.Taller t) {
        FlowPane datos = new FlowPane(26, 8);
        datos.getChildren().addAll(
                dato("Nombre", t.nombre()),
                dato("RFC", t.rfc()),
                dato("Regimen fiscal", t.regimenFiscal()),
                dato("Direccion", t.direccion()));
        return seccion("Taller", Icons.shop(), datos);
    }

    /**
     * Construye la ficha de datos del cliente.
     *
     * @param c cliente
     * @return tarjeta de seccion
     */
    private static VBox fichaCliente(Models.Cliente c) {
        FlowPane datos = new FlowPane(26, 8);
        datos.getChildren().addAll(
                dato("Nombre", c.nombreCompleto()),
                dato("RFC", c.rfc()),
                dato("Telefono", c.telefono()),
                dato("Correo", c.correo()));
        return seccion("Cliente", Icons.clients(), datos);
    }

    /**
     * Construye la ficha de datos del empleado.
     *
     * @param e empleado
     * @return tarjeta de seccion
     */
    private static VBox fichaEmpleado(Models.Empleado e) {
        FlowPane datos = new FlowPane(26, 8);
        datos.getChildren().addAll(
                dato("Nombre", e.nombreCompleto()),
                dato("Puesto", e.puesto()),
                dato("Rol", e.rol()),
                dato("RFC", e.rfc()),
                dato("Telefono", e.telefono()),
                dato("Contratacion", e.fechaContratacion()));
        return seccion("Empleado", Icons.employees(), datos);
    }

    /**
     * Construye la ficha de datos del mecanico.
     *
     * @param m mecanico
     * @return tarjeta de seccion
     */
    private static VBox fichaMecanico(Models.Mecanico m) {
        FlowPane datos = new FlowPane(26, 8);
        datos.getChildren().addAll(
                dato("Empleado", MecanicoLabels.nombreLegible(m)),
                dato("Especialidad", m.especialidad()),
                dato("Certificaciones", m.certificaciones()),
                dato("Disponible", m.disponibleSafe() ? "Si" : "No"));
        return seccion("Mecanico", Icons.mechanic(), datos);
    }

    /**
     * Construye la ficha de datos del proveedor.
     *
     * @param p proveedor
     * @return tarjeta de seccion
     */
    private static VBox fichaProveedor(Models.Proveedor p) {
        FlowPane datos = new FlowPane(26, 8);
        datos.getChildren().addAll(
                dato("Empresa", p.nombre()),
                dato("Contacto", p.contacto()),
                dato("Telefono", p.telefono()),
                dato("Correo", p.correo()));
        return seccion("Proveedor", Icons.supplier(), datos);
    }

    /**
     * Construye un bloque "etiqueta + valor".
     *
     * @param etiqueta nombre del campo
     * @param valor    valor del campo
     * @return bloque vertical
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
                col("Cliente", v -> NameResolver.cliente(v.idCliente())),
                col("Vehiculo", v -> NameResolver.versionDescripcion(v.idVersion())),
                col("Placas", Models.Vehiculo::placas),
                col("Anio", v -> String.valueOf(v.anio())),
                col("Color", Models.Vehiculo::color),
                col("Kilometraje", v -> v.kilometraje() + " km"));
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
                col("Vehiculo", c -> NameResolver.vehiculo(c.idVehiculo())),
                col("Fecha / Hora", Models.Cita::fechaHora),
                col("Estado", c -> NameResolver.estadoCita(c.idEstadoCita())),
                col("Taller", c -> NameResolver.taller(c.idTaller())),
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
                col("Cita", s -> "#" + s.idCita()),
                col("Tipo", s -> CatalogLabels.tipoServicio(s.idTipoServicio())),
                col("Mecanico", Models.Servicio::nombreMecanico),
                col("Estado", s -> CatalogLabels.estadoServicio(s.idEstadoServicio())),
                col("Precio", s -> "$ " + money(s.precioAplicado())),
                col("Registro", Models.Servicio::fechaRegistro),
                col("Entrega", s -> s.fechaEntrega() == null
                        ? "-" : s.fechaEntrega()));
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
                col("Servicio", p -> "#" + p.idServicio()),
                col("Tipo", p -> textoOResolver(
                        p.tipoPago(), p.idTipoPago(), NameResolver::tipoPago)),
                col("Estado", p -> textoOResolver(
                        p.estadoPago(), p.idEstadoPago(), NameResolver::estadoPago)),
                col("Metodo", p -> textoOResolver(
                        p.metodo(), p.idMetodo(), NameResolver::metodoPago)),
                col("Monto", p -> "$ " + money(p.monto())),
                col("Fecha", Models.Pago::fecha),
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
                col("Pago", f -> "#" + f.idPago()),
                col("Monto", f -> "$ " + money(f.montoPago())),
                col("Fecha", Models.Facturacion::fechaPago),
                col("Cliente", Models.Facturacion::clienteNombre),
                col("RFC Cliente", Models.Facturacion::rfcCliente),
                col("Taller", Models.Facturacion::tallerNombre),
                col("Regimen", Models.Facturacion::regimenFiscal));
        body.getChildren().add(seccion(
                "Facturacion (" + items.size() + ")", Icons.invoice(), t));
    }

    /**
     * Agrega la seccion de repuestos si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items repuestos a mostrar
     */
    private static void agregarSeccionRepuestos(
            VBox body, List<Models.Repuesto> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Repuesto> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", r -> String.valueOf(r.idRepuesto())),
                col("Nombre", Models.Repuesto::nombre),
                col("Marca", Models.Repuesto::marca),
                col("Precio", r -> "$ " + money(r.precioUnitario())),
                col("Stock", r -> String.valueOf(r.stock())),
                col("Min", r -> String.valueOf(r.minStock())),
                col("Codigo", Models.Repuesto::codigoFabricante),
                col("Proveedor", r -> textoOResolver(
                        r.proveedor(), r.idProveedor(), NameResolver::proveedor)));
        body.getChildren().add(seccion(
                "Repuestos (" + items.size() + ")", Icons.inventory(), t));
    }

    /**
     * Agrega la seccion de empleados si la lista no esta vacia.
     *
     * @param body  contenedor del panel
     * @param items empleados a mostrar
     */
    private static void agregarSeccionEmpleados(
            VBox body, List<Models.Empleado> items) {
        if (items.isEmpty()) {
            return;
        }
        TableView<Models.Empleado> t = tablaCompacta(items);
        t.getColumns().setAll(
                col("ID", e -> String.valueOf(e.idEmpleado())),
                col("Nombre", Models.Empleado::nombreCompleto),
                col("RFC", Models.Empleado::rfc),
                col("Telefono", Models.Empleado::telefono),
                col("Rol", Models.Empleado::rol),
                col("Puesto", Models.Empleado::puesto));
        body.getChildren().add(seccion(
                "Empleados (" + items.size() + ")", Icons.employees(), t));
    }

    /**
     * Agrega la seccion de mecanicos si la lista no esta vacia.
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
                col("Empleado", MecanicoLabels::nombreLegible),
                col("Especialidad", Models.Mecanico::especialidad),
                col("Certificaciones", Models.Mecanico::certificaciones),
                col("Disponible", m -> m.disponibleSafe() ? "Si" : "No"));
        body.getChildren().add(seccion(
                "Mecanicos (" + items.size() + ")", Icons.mechanic(), t));
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES DE CONSTRUCCION
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una tarjeta de seccion con titulo, icono y contenido.
     *
     * @param titulo    titulo de la seccion
     * @param icon      icono de la seccion
     * @param contenido nodo de contenido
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
        int filas = Math.min(Math.max(data.size(), 1), 8);
        table.setPrefHeight(42 + filas * 42 + 6);
        table.setMinHeight(42 + 42 + 6);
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
            case CLIENTE   -> Icons.clients();
            case VEHICULO  -> Icons.cars();
            case CITA      -> Icons.calendar();
            case SERVICIO  -> Icons.wrench();
            case PAGO      -> Icons.payment();
            case FACTURA   -> Icons.invoice();
            case EMPLEADO  -> Icons.employees();
            case MECANICO  -> Icons.mechanic();
            case PROVEEDOR -> Icons.supplier();
            case REPUESTO  -> Icons.inventory();
            case TALLER    -> Icons.shop();
        };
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

    /**
     * Devuelve un texto legible para una columna de relacion: usa el texto
     * directo si la API lo incluyo, o lo resuelve por id en caso contrario.
     *
     * @param textoDirecto texto que pudo venir en la respuesta (o null)
     * @param id           llave foranea de respaldo
     * @param resolver     funcion de {@link NameResolver} para ese id
     * @return el texto directo si es valido, o el resuelto por id
     */
    private static String textoOResolver(String textoDirecto, Integer id,
                                         Function<Integer, String> resolver) {
        if (textoDirecto != null && !textoDirecto.isBlank()) {
            return textoDirecto.trim();
        }
        return resolver.apply(id);
    }
}
