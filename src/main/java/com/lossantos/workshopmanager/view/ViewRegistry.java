package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.service.CatalogLabels;
import com.lossantos.workshopmanager.service.MecanicoLabels;
import com.lossantos.workshopmanager.service.NameResolver;
import com.lossantos.workshopmanager.service.RelationService;
import com.lossantos.workshopmanager.service.RelationService.Relacion360;
import com.lossantos.workshopmanager.view.components.PageFactory;
import com.lossantos.workshopmanager.view.components.RelationDetailDialog;
import com.lossantos.workshopmanager.view.forms.CatalogoFormBuilder;
import com.lossantos.workshopmanager.view.forms.CitaFormBuilder;
import com.lossantos.workshopmanager.view.forms.ClienteFormBuilder;
import com.lossantos.workshopmanager.view.forms.EmpleadoFormBuilder;
import com.lossantos.workshopmanager.view.forms.MecanicoFormBuilder;
import com.lossantos.workshopmanager.view.forms.PagoFormBuilder;
import com.lossantos.workshopmanager.view.forms.ProveedorFormBuilder;
import com.lossantos.workshopmanager.view.forms.RepuestoFormBuilder;
import com.lossantos.workshopmanager.view.forms.ServicioFormBuilder;
import com.lossantos.workshopmanager.view.forms.TallerFormBuilder;
import com.lossantos.workshopmanager.view.forms.VehiculoFormBuilder;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registro central de vistas de WorkshopManager.
 *
 * Construye cada modulo CRUD de forma declarativa usando PageFactory.
 * El jefe de taller tiene acceso TOTAL: TODAS las vistas permiten crear,
 * editar y eliminar registros conectados a la API SantosCustoms.
 */
public final class ViewRegistry {

    private ViewRegistry() { }

    /** Devuelve un proveedor de la vista solicitada por su id, o null. */
    public static Supplier<Region> get(String viewId) {
        return switch (viewId) {
            case "dashboard"        -> DashboardView::build;
            case "clientes"         -> ViewRegistry::clientesView;
            case "vehiculos"        -> ViewRegistry::vehiculosView;
            case "citas"            -> ViewRegistry::citasView;
            case "servicios"        -> ViewRegistry::serviciosView;
            case "repuestos"        -> ViewRegistry::repuestosView;
            case "proveedores"      -> ViewRegistry::proveedoresView;
            case "pagos"            -> ViewRegistry::pagosView;
            case "facturacion"      -> ViewRegistry::facturacionView;
            case "empleados"        -> ViewRegistry::empleadosView;
            case "mecanicos"        -> ViewRegistry::mecanicosView;
            case "talleres"         -> ViewRegistry::talleresView;
            case "tipo-servicio"    -> ViewRegistry::tipoServicioView;
            case "marcas"           -> ViewRegistry::marcasView;
            case "categorias"       -> ViewRegistry::categoriasView;
            case "estado-cita"      -> ViewRegistry::estadoCitaView;
            case "estado-servicio"  -> ViewRegistry::estadoServicioView;
            case "estado-pago"      -> ViewRegistry::estadoPagoView;
            case "tipo-pago"        -> ViewRegistry::tipoPagoView;
            case "metodo"           -> ViewRegistry::metodoView;
            case "ajustes"          -> SettingsView::build;
            case "perfil"           -> ProfileView::build;
            default                 -> null;
        };
    }

    // =====================================================================
    //  CLIENTES
    // =====================================================================
    private static Region clientesView() {
        TableView<Models.Cliente> tv = PageFactory.tableOf(ApiService.clientes());
        tv.getColumns().setAll(
                PageFactory.col("ID", c -> String.valueOf(c.idCliente())),
                PageFactory.col("Nombre completo", Models.Cliente::nombreCompleto),
                PageFactory.col("RFC", Models.Cliente::rfc),
                PageFactory.col("Telefono", Models.Cliente::telefono),
                PageFactory.col("Correo", Models.Cliente::correo)
        );
        return PageFactory.tablePageWithActions("Clientes",
                "Gestion de clientes del taller", tv, ApiService::clientes,
                ClienteFormBuilder::showNewClienteDialog,
                ClienteFormBuilder::showEditClienteDialog,
                ClienteFormBuilder::deleteCliente,
                detalle(RelationService::detalleCliente));
    }

    // =====================================================================
    //  VEHICULOS
    // =====================================================================
    private static Region vehiculosView() {
        TableView<Models.Vehiculo> tv = PageFactory.tableOf(ApiService.vehiculos());
        tv.getColumns().setAll(
                PageFactory.col("ID", v -> String.valueOf(v.idVehiculo())),
                PageFactory.col("Cliente", v -> NameResolver.cliente(v.idCliente())),
                PageFactory.col("Vehiculo", v -> NameResolver.versionDescripcion(v.idVersion())),
                PageFactory.col("Placas", Models.Vehiculo::placas),
                PageFactory.col("Anio", v -> String.valueOf(v.anio())),
                PageFactory.col("Color", Models.Vehiculo::color),
                PageFactory.col("Kilometraje", v -> v.kilometraje() + " km")
        );
        return PageFactory.tablePageWithActions("Vehiculos",
                "Vehiculos registrados de los clientes", tv, ApiService::vehiculos,
                VehiculoFormBuilder::showNewVehiculoDialog,
                VehiculoFormBuilder::showEditVehiculoDialog,
                VehiculoFormBuilder::deleteVehiculo,
                detalle(RelationService::detalleVehiculo));
    }

    // =====================================================================
    //  CITAS
    // =====================================================================
    private static Region citasView() {
        TableView<Models.Cita> tv = PageFactory.tableOf(ApiService.citas());
        tv.getColumns().setAll(
                PageFactory.col("ID", c -> String.valueOf(c.idCita())),
                PageFactory.col("Vehiculo", c -> NameResolver.vehiculo(c.idVehiculo())),
                PageFactory.col("Fecha / Hora", Models.Cita::fechaHora),
                PageFactory.col("Estado", c -> NameResolver.estadoCita(c.idEstadoCita())),
                PageFactory.col("Taller", c -> NameResolver.taller(c.idTaller())),
                PageFactory.col("Motivo cancelacion",
                        c -> c.motivoCancelacion() == null ? "-" : c.motivoCancelacion())
        );
        return PageFactory.tablePageWithActions("Citas",
                "Agenda de citas del taller", tv, ApiService::citas,
                CitaFormBuilder::showNewCitaDialog,
                CitaFormBuilder::showEditCitaDialog,
                CitaFormBuilder::deleteCita,
                detalle(RelationService::detalleCita));
    }

    // =====================================================================
    //  SERVICIOS
    // =====================================================================
    private static Region serviciosView() {
        CatalogLabels.preloadServicioCatalogos();
        TableView<Models.Servicio> tv = PageFactory.tableOf(ApiService.servicios());
        tv.getColumns().setAll(
                PageFactory.col("ID", s -> String.valueOf(s.idServicio())),
                PageFactory.col("Tipo", s -> CatalogLabels.tipoServicio(s.idTipoServicio())),
                PageFactory.col("Mecanico", Models.Servicio::nombreMecanico),
                PageFactory.col("Estado", s -> CatalogLabels.estadoServicio(s.idEstadoServicio())),
                PageFactory.col("Precio", s -> String.format("$%,.2f", s.precioAplicado())),
                PageFactory.col("Registro", Models.Servicio::fechaRegistro),
                PageFactory.col("Entrega", s -> s.fechaEntrega() == null ? "-" : s.fechaEntrega())
        );
        return PageFactory.tablePageWithActions("Servicios",
                "Ordenes de servicio y trabajos del taller", tv, ApiService::servicios,
                ServicioFormBuilder::showNewServicioDialog,
                ServicioFormBuilder::showEditServicioDialog,
                ServicioFormBuilder::deleteServicio,
                detalle(RelationService::detalleServicio));
    }

    // =====================================================================
    //  REPUESTOS
    // =====================================================================
    private static Region repuestosView() {
        TableView<Models.Repuesto> tv = PageFactory.tableOf(ApiService.repuestos());
        tv.getColumns().setAll(
                PageFactory.col("ID", r -> String.valueOf(r.idRepuesto())),
                PageFactory.col("Nombre", Models.Repuesto::nombre),
                PageFactory.col("Marca", Models.Repuesto::marca),
                PageFactory.col("Precio", r -> String.format("$%,.2f", r.precioUnitario())),
                PageFactory.col("Stock", r -> String.valueOf(r.stock())),
                PageFactory.col("Min", r -> String.valueOf(r.minStock())),
                PageFactory.col("Codigo", Models.Repuesto::codigoFabricante),
                PageFactory.col("Proveedor", r -> textoOResolver(
                        r.proveedor(), r.idProveedor(), NameResolver::proveedor))
        );
        return PageFactory.tablePageWithActions("Inventario / Repuestos",
                "Catalogo de repuestos y existencias", tv, ApiService::repuestos,
                RepuestoFormBuilder::showNewRepuestoDialog,
                RepuestoFormBuilder::showEditRepuestoDialog,
                RepuestoFormBuilder::deleteRepuesto,
                detalle(RelationService::detalleRepuesto));
    }

    // =====================================================================
    //  PROVEEDORES
    // =====================================================================
    private static Region proveedoresView() {
        TableView<Models.Proveedor> tv = PageFactory.tableOf(ApiService.proveedores());
        tv.getColumns().setAll(
                PageFactory.col("ID", p -> String.valueOf(p.idProveedor())),
                PageFactory.col("Empresa", Models.Proveedor::nombre),
                PageFactory.col("Contacto", Models.Proveedor::contacto),
                PageFactory.col("Telefono", Models.Proveedor::telefono),
                PageFactory.col("Correo", Models.Proveedor::correo)
        );
        return PageFactory.tablePageWithActions("Proveedores",
                "Proveedores de refacciones y materiales", tv, ApiService::proveedores,
                ProveedorFormBuilder::showNewProveedorDialog,
                ProveedorFormBuilder::showEditProveedorDialog,
                ProveedorFormBuilder::deleteProveedor,
                detalle(RelationService::detalleProveedor));
    }

    // =====================================================================
    //  PAGOS
    // =====================================================================
    private static Region pagosView() {
        TableView<Models.Pago> tv = PageFactory.tableOf(ApiService.pagos());
        tv.getColumns().setAll(
                PageFactory.col("ID", p -> String.valueOf(p.idPago())),
                PageFactory.col("Servicio", p -> "#" + p.idServicio()),
                PageFactory.col("Tipo", p -> textoOResolver(
                        p.tipoPago(), p.idTipoPago(), NameResolver::tipoPago)),
                PageFactory.col("Estado", p -> textoOResolver(
                        p.estadoPago(), p.idEstadoPago(), NameResolver::estadoPago)),
                PageFactory.col("Metodo", p -> textoOResolver(
                        p.metodo(), p.idMetodo(), NameResolver::metodoPago)),
                PageFactory.col("Monto", p -> String.format("$%,.2f", p.monto())),
                PageFactory.col("Referencia", Models.Pago::referencia)
        );
        return PageFactory.tablePageWithActions("Pagos",
                "Registro de pagos y abonos", tv, ApiService::pagos,
                PagoFormBuilder::showNewPagoDialog,
                PagoFormBuilder::showEditPagoDialog,
                PagoFormBuilder::deletePago,
                detalle(RelationService::detallePago));
    }

    // =====================================================================
    //  FACTURACION  (vista de detalle: solo lectura)
    // =====================================================================
    private static Region facturacionView() {
        TableView<Models.Facturacion> tv = PageFactory.tableOf(ApiService.facturaciones());
        tv.getColumns().setAll(
                PageFactory.col("ID", f -> String.valueOf(f.idFacturacion())),
                PageFactory.col("Pago", f -> "#" + f.idPago()),
                PageFactory.col("Monto", f -> String.format("$%,.2f", f.montoPago())),
                PageFactory.col("Fecha", Models.Facturacion::fechaPago),
                PageFactory.col("Cliente", Models.Facturacion::clienteNombre),
                PageFactory.col("RFC Cliente", Models.Facturacion::rfcCliente),
                PageFactory.col("Taller", Models.Facturacion::tallerNombre),
                PageFactory.col("Regimen", Models.Facturacion::regimenFiscal)
        );
        return PageFactory.tablePageWithDetail("Facturacion",
                "Facturas emitidas con datos fiscales", tv, ApiService::facturaciones,
                detalle(RelationService::detalleFactura));
    }

    // =====================================================================
    //  EMPLEADOS
    // =====================================================================
    private static Region empleadosView() {
        TableView<Models.Empleado> tv = PageFactory.tableOf(ApiService.empleados());
        tv.getColumns().setAll(
                PageFactory.col("ID", e -> String.valueOf(e.idEmpleado())),
                PageFactory.col("Nombre", Models.Empleado::nombreCompleto),
                PageFactory.col("RFC", Models.Empleado::rfc),
                PageFactory.col("Telefono", Models.Empleado::telefono),
                PageFactory.col("Contratacion", Models.Empleado::fechaContratacion),
                PageFactory.col("Salario", e -> String.format("$%,.2f", e.salarioMensual())),
                PageFactory.col("Rol", Models.Empleado::rol),
                PageFactory.col("Puesto", Models.Empleado::puesto)
        );
        return PageFactory.tablePageWithActions("Empleados",
                "Plantilla de personal del taller", tv, ApiService::empleados,
                EmpleadoFormBuilder::showNewEmpleadoDialog,
                EmpleadoFormBuilder::showEditEmpleadoDialog,
                EmpleadoFormBuilder::deleteEmpleado,
                detalle(RelationService::detalleEmpleado));
    }

    // =====================================================================
    //  MECANICOS
    // =====================================================================
    private static Region mecanicosView() {
        TableView<Models.Mecanico> tv = PageFactory.tableOf(ApiService.mecanicos());
        tv.getColumns().setAll(
                PageFactory.col("ID", m -> String.valueOf(m.idMecanico())),
                PageFactory.col("Empleado", MecanicoLabels::nombreLegible),
                PageFactory.col("Especialidad", Models.Mecanico::especialidad),
                PageFactory.col("Certificaciones", Models.Mecanico::certificaciones),
                PageFactory.col("Disponible", m -> m.disponibleSafe() ? "Si" : "No")
        );
        return PageFactory.tablePageWithActions("Mecanicos",
                "Mecanicos y sus especialidades", tv, ApiService::mecanicos,
                MecanicoFormBuilder::showNewMecanicoDialog,
                MecanicoFormBuilder::showEditMecanicoDialog,
                MecanicoFormBuilder::deleteMecanico,
                detalle(RelationService::detalleMecanico));
    }

    // =====================================================================
    //  TALLERES
    // =====================================================================
    private static Region talleresView() {
        TableView<Models.Taller> tv = PageFactory.tableOf(ApiService.talleres());
        tv.getColumns().setAll(
                PageFactory.col("ID", t -> String.valueOf(t.idTaller())),
                PageFactory.col("Nombre", Models.Taller::nombre),
                PageFactory.col("RFC", Models.Taller::rfc),
                PageFactory.col("Regimen fiscal", Models.Taller::regimenFiscal),
                PageFactory.col("Direccion", Models.Taller::direccion)
        );
        return PageFactory.tablePageWithActions("Talleres / Sucursales",
                "Sucursales registradas de Los Santos Customs", tv, ApiService::talleres,
                TallerFormBuilder::showNewTallerDialog,
                TallerFormBuilder::showEditTallerDialog,
                TallerFormBuilder::deleteTaller,
                detalle(RelationService::detalleTaller));
    }

    // =====================================================================
    //  CATALOGOS  (todos con CRUD completo)
    // =====================================================================
    private static Region tipoServicioView() {
        return catalogoView(ApiResource.TIPO_SERVICIO, "Catalogo: Tipos de Servicio",
                "Tipos de servicio que ofrece el taller", "tipo de servicio", false);
    }

    private static Region marcasView() {
        return catalogoView(ApiResource.MARCA, "Catalogo: Marcas",
                "Marcas de vehiculos registradas", "marca", false);
    }

    private static Region categoriasView() {
        return catalogoView(ApiResource.CATEGORIA, "Catalogo: Categorias",
                "Categorias de vehiculos (Sedan, SUV, etc.)", "categoria", false);
    }

    private static Region estadoCitaView() {
        return catalogoView(ApiResource.ESTADO_CITA, "Catalogo: Estados de Cita",
                "Estados posibles de una cita", "estado de cita", false);
    }

    private static Region estadoServicioView() {
        return catalogoView(ApiResource.ESTADO_SERVICIO, "Catalogo: Estados de Servicio",
                "Estados posibles de una orden de servicio", "estado de servicio", true);
    }

    private static Region estadoPagoView() {
        return catalogoView(ApiResource.ESTADO_PAGO, "Catalogo: Estados de Pago",
                "Estados posibles de un pago", "estado de pago", false);
    }

    private static Region tipoPagoView() {
        return catalogoView(ApiResource.TIPO_PAGO, "Catalogo: Tipos de Pago",
                "Tipos de pago aceptados", "tipo de pago", false);
    }

    private static Region metodoView() {
        return catalogoView(ApiResource.METODO, "Catalogo: Metodos de Pago",
                "Metodos de pago disponibles", "metodo de pago", false);
    }

    /**
     * Construye una vista de catalogo generica con CRUD completo.
     */
    private static Region catalogoView(ApiResource resource, String titulo, String subtitulo,
                                       String singular, boolean conDescripcion) {
        Supplier<List<Models.CatalogoItem>> supplier = () -> ApiService.catalogo(resource);
        TableView<Models.CatalogoItem> tv = PageFactory.tableOf(supplier.get());
        tv.getColumns().setAll(
                PageFactory.col("ID", Models.CatalogoItem::id),
                PageFactory.col("Nombre", Models.CatalogoItem::nombre)
        );
        return PageFactory.tablePageWithActions(titulo, subtitulo, tv, supplier,
                () -> CatalogoFormBuilder.showNew(resource, singular, conDescripcion),
                item -> CatalogoFormBuilder.showEdit(resource, singular, conDescripcion, item),
                item -> CatalogoFormBuilder.delete(resource, singular, item));
    }

    // =====================================================================
    //  DETALLE 360  (boton "Ver detalle" por fila)
    // =====================================================================

    /**
     * Envuelve un resolver de relaciones en un {@link Consumer} listo para
     * pasarse como accion "Ver detalle" de una fila.
     *
     * <p>Al ejecutarse, cruza la entidad de la fila con el resto de recursos
     * de la API ({@link RelationService}) y muestra el resultado en un
     * {@link RelationDetailDialog}. Si la resolucion falla, el error se
     * registra sin romper la interfaz.</p>
     *
     * @param resolver funcion que resuelve las relaciones de la entidad
     * @param <T>      tipo de entidad de la fila
     * @return accion "Ver detalle" para esa entidad
     */
    private static <T> Consumer<T> detalle(Function<T, Relacion360> resolver) {
        return item -> {
            try {
                RelationDetailDialog.show(resolver.apply(item));
            } catch (RuntimeException ex) {
                System.err.println("ViewRegistry: detalle 360 fallo -> "
                        + ex.getMessage());
            }
        };
    }

    // =====================================================================
    //  RESOLUCION DE NOMBRES PARA COLUMNAS
    // =====================================================================

    /**
     * Devuelve un texto legible para una columna de relacion.
     *
     * <p>La API a veces incluye el nombre legible directamente
     * (campo de texto), pero en la mayoria de respuestas solo manda la
     * llave foranea. Esta utilidad usa el texto si vino; si no, hace el
     * {@code GET} extra correspondiente a traves de {@link NameResolver}.</p>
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
