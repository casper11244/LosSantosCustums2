package com.lossantos.workshopmanager.service;

import com.lossantos.workshopmanager.model.Models;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio de <b>relaciones 360&deg;</b> de WorkshopManager.
 *
 * <p>La API SantosCustoms expone cada recurso por separado
 * ({@code /api/clientes}, {@code /api/vehiculo}, {@code /api/cita}, ...).
 * Esta clase reconstruye el grafo de relaciones del taller cruzando esos
 * recursos por sus identificadores, de modo que desde una sola entidad se
 * pueda llegar a todo lo que esta vinculado con ella.</p>
 *
 * <pre>
 *   Taller ──&lt; Cliente / Empleado / Repuesto / Proveedor / Cita / Servicio
 *
 *   Cliente ──&lt; Vehiculo ──&lt; Cita ──&lt; Servicio ──&lt; Pago ──&lt; Facturacion
 *
 *   Empleado ──── Mecanico ──&lt; Servicio
 *   Proveedor ──&lt; Repuesto
 * </pre>
 *
 * <p>A diferencia de proyectos donde solo hay nombres legibles, el modelo de
 * WorkshopManager expone <b>llaves foraneas explicitas</b> ({@code idCita},
 * {@code idVehiculo}, {@code idServicio}, {@code idPago}, {@code idMecanico},
 * {@code idTaller}, {@code idProveedor}, {@code idCliente},
 * {@code idEmpleado}). El enlace es por tanto el id entero, robusto y
 * directo. Solo donde una FK no esta disponible se recurre como puente a un
 * texto legible normalizado.</p>
 *
 * <p>Los datos provienen siempre de {@link ApiService} (que ya hace las
 * peticiones GET reales). Cuando el usuario pulsa "Ver detalle" la vista
 * llama a un metodo {@code detalleXxx(...)} de esta clase y recibe un
 * {@link Relacion360} inmutable, listo para pintarse.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class RelationService {

    private RelationService() {
        // Clase de utilidad, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // HOOK PARA ENDPOINT DEDICADO (conexion futura con la API)
    // ════════════════════════════════════════════════════════════════

    /**
     * Bandera que decide la estrategia de resolucion de relaciones.
     *
     * <p>Con valor {@code false} (estado actual) el detalle 360&deg; se
     * construye <b>cruzando en memoria</b> los recursos que ya devuelve
     * {@link ApiService}. No hace falta ningun endpoint extra y funciona
     * contra la API real de hoy.</p>
     *
     * <p>El dia que el backend publique endpoints de detalle dedicados —por
     * ejemplo {@code GET /api/clientes/{id}/detalle} con las entidades hijas
     * ya anidadas— basta poner esta bandera en {@code true} e implementar el
     * cuerpo de los metodos {@code detalleXxxDesdeApi(...)}. Las vistas
     * (botones "Ver detalle") <b>no necesitan ningun cambio</b>.</p>
     *
     * <p>Si la bandera esta activa pero el endpoint falla o aun no existe,
     * la resolucion cae automaticamente al cruce en memoria, de modo que la
     * interfaz nunca se queda sin datos.</p>
     */
    public static final boolean USAR_ENDPOINT_DEDICADO = false;

    /**
     * Plantillas de los endpoints de detalle por recurso. El comodin
     * {@code {id}} se sustituye por el identificador de la entidad. Ajustar
     * estas rutas a las que finalmente exponga el backend.
     */
    private static final String ENDPOINT_CLIENTE   = "clientes/{id}/detalle";
    private static final String ENDPOINT_VEHICULO  = "vehiculo/{id}/detalle";
    private static final String ENDPOINT_CITA      = "cita/{id}/detalle";
    private static final String ENDPOINT_SERVICIO  = "servicio/{id}/detalle";
    private static final String ENDPOINT_PAGO      = "pago/{id}/detalle";
    private static final String ENDPOINT_FACTURA   = "facturacion/{id}/detalle";
    private static final String ENDPOINT_EMPLEADO  = "empleado/{id}/detalle";
    private static final String ENDPOINT_MECANICO  = "mecanico/{id}/detalle";
    private static final String ENDPOINT_PROVEEDOR = "proveedor/{id}/detalle";
    private static final String ENDPOINT_REPUESTO  = "repuesto/{id}/detalle";
    private static final String ENDPOINT_TALLER    = "taller/{id}/detalle";

    /**
     * Punto de extension para un endpoint dedicado generico.
     *
     * <p>Hoy devuelve {@code null} a proposito: indica "no resuelto por API,
     * usa el cruce en memoria". Cuando el backend tenga el endpoint, este
     * metodo debe hacer el {@code GET} a {@code plantilla} (sustituyendo
     * {@code {id}}) y mapear la respuesta JSON anidada a un
     * {@link Relacion360}.</p>
     *
     * @param plantilla plantilla de ruta del recurso
     * @param id        identificador de la entidad
     * @return el detalle resuelto por la API, o {@code null} si aun no se
     *         implementa o el endpoint no respondio
     */
    private static Relacion360 detalleDesdeApi(String plantilla, int id) {
        // TODO: implementar el GET cuando los endpoints de detalle existan.
        //   String ruta = plantilla.replace("{id}", String.valueOf(id));
        //   DetalleDto dto = ApiService.fetchListFrom(ruta, ...);
        //   return mapearDtoARelacion(dto);
        return null;
    }

    /**
     * Aplica la regla "API primero, memoria de respaldo".
     *
     * @param desdeApi  resultado del intento por API (puede ser {@code null})
     * @param enMemoria resultado garantizado del cruce en memoria
     * @return el detalle por API si existe; si no, el de memoria
     */
    private static Relacion360 resolver(Relacion360 desdeApi,
                                        Relacion360 enMemoria) {
        return desdeApi != null ? desdeApi : enMemoria;
    }

    // ════════════════════════════════════════════════════════════════
    // RESULTADO: paquete inmutable con todo lo relacionado
    // ════════════════════════════════════════════════════════════════

    /**
     * Tipo de entidad desde la que se solicita el detalle.
     */
    public enum Origen {
        CLIENTE, VEHICULO, CITA, SERVICIO, PAGO, FACTURA,
        EMPLEADO, MECANICO, PROVEEDOR, REPUESTO, TALLER
    }

    /**
     * Paquete con todas las entidades vinculadas a un punto de partida.
     *
     * <p>Cualquier lista puede venir vacia (nunca {@code null}).</p>
     *
     * @param titulo      encabezado del detalle
     * @param subtitulo   linea secundaria descriptiva
     * @param origen      tipo de entidad desde la que se navego
     * @param taller      taller asociado (puede ser null)
     * @param cliente     cliente asociado (puede ser null)
     * @param empleado    empleado asociado (puede ser null)
     * @param mecanico    mecanico asociado (puede ser null)
     * @param proveedor   proveedor asociado (puede ser null)
     * @param vehiculos   vehiculos vinculados
     * @param citas       citas vinculadas
     * @param servicios   servicios vinculados
     * @param pagos       pagos vinculados
     * @param facturas    facturas vinculadas
     * @param repuestos   repuestos vinculados
     * @param empleados   empleados vinculados
     * @param mecanicos   mecanicos vinculados
     */
    public record Relacion360(
            String titulo,
            String subtitulo,
            Origen origen,
            Models.Taller taller,
            Models.Cliente cliente,
            Models.Empleado empleado,
            Models.Mecanico mecanico,
            Models.Proveedor proveedor,
            List<Models.Vehiculo> vehiculos,
            List<Models.Cita> citas,
            List<Models.Servicio> servicios,
            List<Models.Pago> pagos,
            List<Models.Facturacion> facturas,
            List<Models.Repuesto> repuestos,
            List<Models.Empleado> empleados,
            List<Models.Mecanico> mecanicos
    ) {
        /** @return suma de los montos de todos los pagos vinculados */
        public double totalPagado() {
            return pagos.stream().mapToDouble(Models.Pago::monto).sum();
        }

        /** @return suma de los precios de todos los servicios vinculados */
        public double totalServicios() {
            return servicios.stream()
                    .mapToDouble(Models.Servicio::precioAplicado).sum();
        }

        /** @return saldo pendiente (servicios - pagos), nunca negativo */
        public double saldoPendiente() {
            return Math.max(0, totalServicios() - totalPagado());
        }
    }

    /**
     * Constructor interno de un {@link Relacion360} con todos los campos en
     * cero/vacio, para que cada metodo solo rellene lo que aplica.
     */
    private static final class Builder {
        private String titulo = "";
        private String subtitulo = "";
        private Origen origen;
        private Models.Taller taller;
        private Models.Cliente cliente;
        private Models.Empleado empleado;
        private Models.Mecanico mecanico;
        private Models.Proveedor proveedor;
        private List<Models.Vehiculo> vehiculos = List.of();
        private List<Models.Cita> citas = List.of();
        private List<Models.Servicio> servicios = List.of();
        private List<Models.Pago> pagos = List.of();
        private List<Models.Facturacion> facturas = List.of();
        private List<Models.Repuesto> repuestos = List.of();
        private List<Models.Empleado> empleados = List.of();
        private List<Models.Mecanico> mecanicos = List.of();

        private Relacion360 build() {
            return new Relacion360(titulo, subtitulo, origen, taller, cliente,
                    empleado, mecanico, proveedor, vehiculos, citas, servicios,
                    pagos, facturas, repuestos, empleados, mecanicos);
        }
    }

    // ════════════════════════════════════════════════════════════════
    // PUNTOS DE ENTRADA PUBLICOS (dispatchers)
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con un cliente.
     *
     * @param cliente cliente raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleCliente(Models.Cliente cliente) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_CLIENTE, cliente.idCliente()) : null;
        return resolver(api, detalleClienteEnMemoria(cliente));
    }

    /**
     * Resuelve todo lo relacionado con un vehiculo.
     *
     * @param vehiculo vehiculo raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleVehiculo(Models.Vehiculo vehiculo) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_VEHICULO, vehiculo.idVehiculo()) : null;
        return resolver(api, detalleVehiculoEnMemoria(vehiculo));
    }

    /**
     * Resuelve todo lo relacionado con una cita.
     *
     * @param cita cita raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleCita(Models.Cita cita) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_CITA, cita.idCita()) : null;
        return resolver(api, detalleCitaEnMemoria(cita));
    }

    /**
     * Resuelve todo lo relacionado con un servicio.
     *
     * @param servicio servicio raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleServicio(Models.Servicio servicio) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_SERVICIO, servicio.idServicio()) : null;
        return resolver(api, detalleServicioEnMemoria(servicio));
    }

    /**
     * Resuelve todo lo relacionado con un pago.
     *
     * @param pago pago raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detallePago(Models.Pago pago) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_PAGO, pago.idPago()) : null;
        return resolver(api, detallePagoEnMemoria(pago));
    }

    /**
     * Resuelve todo lo relacionado con una factura.
     *
     * @param factura factura raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleFactura(Models.Facturacion factura) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_FACTURA, factura.idFacturacion()) : null;
        return resolver(api, detalleFacturaEnMemoria(factura));
    }

    /**
     * Resuelve todo lo relacionado con un empleado.
     *
     * @param empleado empleado raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleEmpleado(Models.Empleado empleado) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_EMPLEADO, empleado.idEmpleado()) : null;
        return resolver(api, detalleEmpleadoEnMemoria(empleado));
    }

    /**
     * Resuelve todo lo relacionado con un mecanico.
     *
     * @param mecanico mecanico raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleMecanico(Models.Mecanico mecanico) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_MECANICO, mecanico.idMecanico()) : null;
        return resolver(api, detalleMecanicoEnMemoria(mecanico));
    }

    /**
     * Resuelve todo lo relacionado con un proveedor.
     *
     * @param proveedor proveedor raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleProveedor(Models.Proveedor proveedor) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_PROVEEDOR, proveedor.idProveedor()) : null;
        return resolver(api, detalleProveedorEnMemoria(proveedor));
    }

    /**
     * Resuelve todo lo relacionado con un repuesto.
     *
     * @param repuesto repuesto raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleRepuesto(Models.Repuesto repuesto) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_REPUESTO, repuesto.idRepuesto()) : null;
        return resolver(api, detalleRepuestoEnMemoria(repuesto));
    }

    /**
     * Resuelve todo lo relacionado con un taller.
     *
     * @param taller taller raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleTaller(Models.Taller taller) {
        Relacion360 api = USAR_ENDPOINT_DEDICADO
                ? detalleDesdeApi(ENDPOINT_TALLER, taller.idTaller()) : null;
        return resolver(api, detalleTallerEnMemoria(taller));
    }

    // ════════════════════════════════════════════════════════════════
    // CLIENTE  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un cliente: sus vehiculos, las
     * citas de esos vehiculos, los servicios de esas citas, los pagos de
     * esos servicios y las facturas de esos pagos.
     *
     * @param cliente cliente raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleClienteEnMemoria(Models.Cliente cliente) {
        Builder b = new Builder();
        b.origen = Origen.CLIENTE;
        b.cliente = cliente;
        b.titulo = cliente.nombreCompleto();
        b.subtitulo = "Cliente #" + cliente.idCliente()
                + "  ·  RFC " + textoOguion(cliente.rfc())
                + "  ·  Tel " + textoOguion(cliente.telefono());

        // Vehiculos del cliente: por idCliente, respaldo por nombre.
        List<Models.Vehiculo> vehiculos = new ArrayList<>();
        for (Models.Vehiculo v : ApiService.vehiculos()) {
            if (v.idCliente() == cliente.idCliente()
                    || coincide(v.clienteNombre(), cliente.nombreCompleto())) {
                vehiculos.add(v);
            }
        }
        Set<Integer> idsVeh = idsVehiculo(vehiculos);

        // Citas: por idVehiculo.
        List<Models.Cita> citas = citasDeVehiculos(idsVeh);
        Set<Integer> idsCita = idsCita(citas);

        // Servicios: por idCita.
        List<Models.Servicio> servicios = serviciosDeCitas(idsCita);
        Set<Integer> idsServ = idsServicio(servicios);

        // Pagos: por idServicio.
        List<Models.Pago> pagos = pagosDeServicios(idsServ);
        Set<Integer> idsPago = idsPago(pagos);

        // Facturas: por idPago, respaldo por idCliente.
        List<Models.Facturacion> facturas = new ArrayList<>();
        for (Models.Facturacion f : ApiService.facturaciones()) {
            if (idsPago.contains(f.idPago())
                    || igualId(f.idCliente(), cliente.idCliente())) {
                facturas.add(f);
            }
        }

        b.vehiculos = vehiculos;
        b.citas = citas;
        b.servicios = servicios;
        b.pagos = pagos;
        b.facturas = facturas;
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULO  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un vehiculo.
     *
     * @param vehiculo vehiculo raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleVehiculoEnMemoria(Models.Vehiculo vehiculo) {
        Builder b = new Builder();
        b.origen = Origen.VEHICULO;
        b.titulo = descripcionVehiculo(vehiculo);
        b.subtitulo = "Vehiculo #" + vehiculo.idVehiculo()
                + "  ·  Placas " + textoOguion(vehiculo.placas())
                + "  ·  Propietario " + NameResolver.cliente(vehiculo.idCliente());
        b.cliente = buscarCliente(vehiculo.idCliente(), vehiculo.clienteNombre());

        Set<Integer> idsVeh = Set.of(vehiculo.idVehiculo());
        List<Models.Cita> citas = citasDeVehiculos(idsVeh);
        Set<Integer> idsCita = idsCita(citas);
        List<Models.Servicio> servicios = serviciosDeCitas(idsCita);
        Set<Integer> idsServ = idsServicio(servicios);
        List<Models.Pago> pagos = pagosDeServicios(idsServ);
        List<Models.Facturacion> facturas = facturasDePagos(idsPago(pagos));

        b.vehiculos = List.of(vehiculo);
        b.citas = citas;
        b.servicios = servicios;
        b.pagos = pagos;
        b.facturas = facturas;
        b.mecanicos = mecanicosDeServicios(servicios);
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // CITA  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a una cita.
     *
     * @param cita cita raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleCitaEnMemoria(Models.Cita cita) {
        Builder b = new Builder();
        b.origen = Origen.CITA;
        b.titulo = "Cita #" + cita.idCita();
        b.subtitulo = NameResolver.vehiculo(cita.idVehiculo())
                + "  ·  " + textoOguion(cita.fechaHora())
                + "  ·  Estado " + NameResolver.estadoCita(cita.idEstadoCita());

        Models.Vehiculo vehiculo = buscarVehiculo(cita.idVehiculo());
        if (vehiculo != null) {
            b.vehiculos = List.of(vehiculo);
            b.cliente = buscarCliente(vehiculo.idCliente(),
                    vehiculo.clienteNombre());
        }
        b.taller = buscarTaller(cita.idTaller());

        List<Models.Servicio> servicios = serviciosDeCitas(Set.of(cita.idCita()));
        List<Models.Pago> pagos = pagosDeServicios(idsServicio(servicios));
        List<Models.Facturacion> facturas = facturasDePagos(idsPago(pagos));

        b.citas = List.of(cita);
        b.servicios = servicios;
        b.pagos = pagos;
        b.facturas = facturas;
        b.mecanicos = mecanicosDeServicios(servicios);
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // SERVICIO  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un servicio: su cita, el vehiculo
     * y cliente de esa cita, el mecanico asignado, los pagos y las facturas.
     *
     * @param servicio servicio raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleServicioEnMemoria(Models.Servicio servicio) {
        Builder b = new Builder();
        b.origen = Origen.SERVICIO;
        b.titulo = "Servicio #" + servicio.idServicio();
        b.subtitulo = textoOguion(CatalogLabels.tipoServicio(servicio.idTipoServicio()))
                + "  ·  Estado " + textoOguion(CatalogLabels.estadoServicio(servicio.idEstadoServicio()))
                + "  ·  $ " + money(servicio.precioAplicado());

        Models.Cita cita = buscarCita(servicio.idCita());
        if (cita != null) {
            b.citas = List.of(cita);
            Models.Vehiculo vehiculo = buscarVehiculo(cita.idVehiculo());
            if (vehiculo != null) {
                b.vehiculos = List.of(vehiculo);
                b.cliente = buscarCliente(vehiculo.idCliente(),
                        vehiculo.clienteNombre());
            }
            b.taller = buscarTaller(cita.idTaller());
        }

        if (servicio.idMecanico() != null) {
            b.mecanico = buscarMecanico(servicio.idMecanico());
            if (b.mecanico != null) {
                b.empleado = buscarEmpleado(b.mecanico.idEmpleado());
            }
        }

        List<Models.Pago> pagos = pagosDeServicios(Set.of(servicio.idServicio()));
        List<Models.Facturacion> facturas = facturasDePagos(idsPago(pagos));

        b.servicios = List.of(servicio);
        b.pagos = pagos;
        b.facturas = facturas;
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // PAGO  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un pago.
     *
     * @param pago pago raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detallePagoEnMemoria(Models.Pago pago) {
        Builder b = new Builder();
        b.origen = Origen.PAGO;
        b.titulo = "Pago #" + pago.idPago();
        b.subtitulo = tipoPagoLegible(pago)
                + "  ·  " + metodoPagoLegible(pago)
                + "  ·  $ " + money(pago.monto())
                + "  ·  Servicio #" + pago.idServicio();

        Models.Servicio servicio = buscarServicio(pago.idServicio());
        if (servicio != null) {
            b.servicios = List.of(servicio);
            Models.Cita cita = buscarCita(servicio.idCita());
            if (cita != null) {
                b.citas = List.of(cita);
                Models.Vehiculo vehiculo = buscarVehiculo(cita.idVehiculo());
                if (vehiculo != null) {
                    b.vehiculos = List.of(vehiculo);
                    b.cliente = buscarCliente(vehiculo.idCliente(),
                            vehiculo.clienteNombre());
                }
                b.taller = buscarTaller(cita.idTaller());
            }
            if (servicio.idMecanico() != null) {
                b.mecanico = buscarMecanico(servicio.idMecanico());
            }
        }

        b.pagos = List.of(pago);
        b.facturas = facturasDePagos(Set.of(pago.idPago()));
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // FACTURA  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a una factura.
     *
     * @param factura factura raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleFacturaEnMemoria(Models.Facturacion factura) {
        Builder b = new Builder();
        b.origen = Origen.FACTURA;
        b.titulo = "Factura #" + factura.idFacturacion();
        b.subtitulo = "Pago #" + factura.idPago()
                + "  ·  Cliente " + textoOguion(factura.clienteNombre())
                + "  ·  $ " + money(factura.montoPago());

        Models.Pago pago = buscarPago(factura.idPago());
        if (pago != null) {
            b.pagos = List.of(pago);
            Models.Servicio servicio = buscarServicio(pago.idServicio());
            if (servicio != null) {
                b.servicios = List.of(servicio);
                Models.Cita cita = buscarCita(servicio.idCita());
                if (cita != null) {
                    b.citas = List.of(cita);
                    Models.Vehiculo vehiculo = buscarVehiculo(cita.idVehiculo());
                    if (vehiculo != null) {
                        b.vehiculos = List.of(vehiculo);
                        b.cliente = buscarCliente(vehiculo.idCliente(),
                                vehiculo.clienteNombre());
                    }
                }
            }
        }
        if (b.cliente == null && factura.idCliente() != null) {
            b.cliente = buscarCliente(factura.idCliente(),
                    factura.clienteNombre());
        }
        b.taller = factura.idTaller() != null
                ? buscarTaller(factura.idTaller()) : null;

        b.facturas = List.of(factura);
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // EMPLEADO  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un empleado: su taller, su ficha
     * de mecanico (si la tiene) y los servicios que ha atendido.
     *
     * @param empleado empleado raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleEmpleadoEnMemoria(Models.Empleado empleado) {
        Builder b = new Builder();
        b.origen = Origen.EMPLEADO;
        b.empleado = empleado;
        b.titulo = empleado.nombreCompleto();
        b.subtitulo = "Empleado #" + empleado.idEmpleado()
                + "  ·  " + textoOguion(empleado.puesto())
                + "  ·  Rol " + textoOguion(empleado.rol());
        b.taller = empleado.idTaller() != null
                ? buscarTaller(empleado.idTaller()) : null;

        // Ficha de mecanico de este empleado, si existe.
        Models.Mecanico mecanico = null;
        for (Models.Mecanico m : ApiService.mecanicos()) {
            if (m.idEmpleado() == empleado.idEmpleado()) {
                mecanico = m;
                break;
            }
        }
        b.mecanico = mecanico;

        // Servicios atendidos por ese mecanico.
        if (mecanico != null) {
            List<Models.Servicio> servicios = new ArrayList<>();
            for (Models.Servicio s : ApiService.servicios()) {
                if (igualId(s.idMecanico(), mecanico.idMecanico())) {
                    servicios.add(s);
                }
            }
            b.servicios = servicios;
            b.mecanicos = List.of(mecanico);
        }
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // MECANICO  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un mecanico: su empleado, su
     * taller, los servicios que atiende y las citas de esos servicios.
     *
     * @param mecanico mecanico raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleMecanicoEnMemoria(Models.Mecanico mecanico) {
        Builder b = new Builder();
        b.origen = Origen.MECANICO;
        b.mecanico = mecanico;
        b.titulo = MecanicoLabels.nombreLegible(mecanico);
        b.subtitulo = "Mecanico #" + mecanico.idMecanico()
                + "  ·  " + textoOguion(mecanico.especialidad())
                + "  ·  " + (mecanico.disponibleSafe()
                        ? "Disponible" : "No disponible");

        b.empleado = buscarEmpleado(mecanico.idEmpleado());
        if (b.empleado != null && b.empleado.idTaller() != null) {
            b.taller = buscarTaller(b.empleado.idTaller());
        }

        List<Models.Servicio> servicios = new ArrayList<>();
        for (Models.Servicio s : ApiService.servicios()) {
            if (igualId(s.idMecanico(), mecanico.idMecanico())) {
                servicios.add(s);
            }
        }
        List<Models.Cita> citas = citasDeServicios(servicios);

        b.servicios = servicios;
        b.citas = citas;
        b.pagos = pagosDeServicios(idsServicio(servicios));
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // PROVEEDOR  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un proveedor: su taller y los
     * repuestos que suministra.
     *
     * @param proveedor proveedor raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleProveedorEnMemoria(Models.Proveedor proveedor) {
        Builder b = new Builder();
        b.origen = Origen.PROVEEDOR;
        b.proveedor = proveedor;
        b.titulo = textoOguion(proveedor.nombre());
        b.subtitulo = "Proveedor #" + proveedor.idProveedor()
                + "  ·  Contacto " + textoOguion(proveedor.contacto())
                + "  ·  Tel " + textoOguion(proveedor.telefono());
        b.taller = proveedor.idTaller() != null
                ? buscarTaller(proveedor.idTaller()) : null;

        List<Models.Repuesto> repuestos = new ArrayList<>();
        for (Models.Repuesto r : ApiService.repuestos()) {
            if (igualId(r.idProveedor(), proveedor.idProveedor())
                    || coincide(r.proveedor(), proveedor.nombre())) {
                repuestos.add(r);
            }
        }
        b.repuestos = repuestos;
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTO  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un repuesto: su proveedor y su
     * taller.
     *
     * @param repuesto repuesto raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleRepuestoEnMemoria(Models.Repuesto repuesto) {
        Builder b = new Builder();
        b.origen = Origen.REPUESTO;
        b.titulo = textoOguion(repuesto.nombre());
        b.subtitulo = "Repuesto #" + repuesto.idRepuesto()
                + "  ·  Marca " + textoOguion(repuesto.marca())
                + "  ·  Stock " + repuesto.stock()
                + (repuesto.bajoStock() ? " (bajo)" : "");

        if (repuesto.idProveedor() != null) {
            b.proveedor = buscarProveedor(repuesto.idProveedor());
        }
        b.taller = repuesto.idTaller() != null
                ? buscarTaller(repuesto.idTaller()) : null;

        b.repuestos = List.of(repuesto);
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // TALLER  (en memoria)
    // ════════════════════════════════════════════════════════════════

    /**
     * Cruza en memoria todo lo vinculado a un taller: sus empleados,
     * mecanicos, repuestos, citas y servicios.
     *
     * @param taller taller raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleTallerEnMemoria(Models.Taller taller) {
        Builder b = new Builder();
        b.origen = Origen.TALLER;
        b.taller = taller;
        b.titulo = textoOguion(taller.nombre());
        b.subtitulo = "Taller #" + taller.idTaller()
                + "  ·  RFC " + textoOguion(taller.rfc())
                + "  ·  " + textoOguion(taller.regimenFiscal());

        List<Models.Empleado> empleados = new ArrayList<>();
        for (Models.Empleado e : ApiService.empleados()) {
            if (igualId(e.idTaller(), taller.idTaller())) {
                empleados.add(e);
            }
        }
        Set<Integer> idsEmpleado = new LinkedHashSet<>();
        for (Models.Empleado e : empleados) {
            idsEmpleado.add(e.idEmpleado());
        }

        List<Models.Mecanico> mecanicos = new ArrayList<>();
        for (Models.Mecanico m : ApiService.mecanicos()) {
            if (idsEmpleado.contains(m.idEmpleado())) {
                mecanicos.add(m);
            }
        }

        List<Models.Repuesto> repuestos = new ArrayList<>();
        for (Models.Repuesto r : ApiService.repuestos()) {
            if (igualId(r.idTaller(), taller.idTaller())) {
                repuestos.add(r);
            }
        }

        List<Models.Cita> citas = new ArrayList<>();
        for (Models.Cita c : ApiService.citas()) {
            if (c.idTaller() == taller.idTaller()) {
                citas.add(c);
            }
        }

        List<Models.Servicio> servicios = new ArrayList<>();
        for (Models.Servicio s : ApiService.servicios()) {
            if (igualId(s.idTaller(), taller.idTaller())) {
                servicios.add(s);
            }
        }

        b.empleados = empleados;
        b.mecanicos = mecanicos;
        b.repuestos = repuestos;
        b.citas = citas;
        b.servicios = servicios;
        return b.build();
    }

    // ════════════════════════════════════════════════════════════════
    // CRUCES REUTILIZABLES POR ID
    // ════════════════════════════════════════════════════════════════

    /**
     * Obtiene las citas cuyo {@code idVehiculo} esta en el conjunto dado.
     *
     * @param idsVehiculo ids de vehiculo buscados
     * @return citas vinculadas
     */
    private static List<Models.Cita> citasDeVehiculos(Set<Integer> idsVehiculo) {
        List<Models.Cita> res = new ArrayList<>();
        for (Models.Cita c : ApiService.citas()) {
            if (idsVehiculo.contains(c.idVehiculo())) {
                res.add(c);
            }
        }
        return res;
    }

    /**
     * Obtiene los servicios cuyo {@code idCita} esta en el conjunto dado.
     *
     * @param idsCita ids de cita buscados
     * @return servicios vinculados
     */
    private static List<Models.Servicio> serviciosDeCitas(Set<Integer> idsCita) {
        List<Models.Servicio> res = new ArrayList<>();
        for (Models.Servicio s : ApiService.servicios()) {
            if (idsCita.contains(s.idCita())) {
                res.add(s);
            }
        }
        return res;
    }

    /**
     * Obtiene los pagos cuyo {@code idServicio} esta en el conjunto dado.
     *
     * @param idsServicio ids de servicio buscados
     * @return pagos vinculados
     */
    private static List<Models.Pago> pagosDeServicios(Set<Integer> idsServicio) {
        List<Models.Pago> res = new ArrayList<>();
        for (Models.Pago p : ApiService.pagos()) {
            if (idsServicio.contains(p.idServicio())) {
                res.add(p);
            }
        }
        return res;
    }

    /**
     * Obtiene las facturas cuyo {@code idPago} esta en el conjunto dado.
     *
     * @param idsPago ids de pago buscados
     * @return facturas vinculadas
     */
    private static List<Models.Facturacion> facturasDePagos(Set<Integer> idsPago) {
        List<Models.Facturacion> res = new ArrayList<>();
        for (Models.Facturacion f : ApiService.facturaciones()) {
            if (idsPago.contains(f.idPago())) {
                res.add(f);
            }
        }
        return res;
    }

    /**
     * Obtiene las citas asociadas a una lista de servicios (por {@code idCita}).
     *
     * @param servicios servicios de referencia
     * @return citas vinculadas, sin repetir
     */
    private static List<Models.Cita> citasDeServicios(
            List<Models.Servicio> servicios) {
        Set<Integer> idsCita = new LinkedHashSet<>();
        for (Models.Servicio s : servicios) {
            idsCita.add(s.idCita());
        }
        return citasPorId(idsCita);
    }

    /**
     * Obtiene las citas cuyo id esta en el conjunto dado.
     *
     * @param idsCita ids de cita buscados
     * @return citas correspondientes
     */
    private static List<Models.Cita> citasPorId(Set<Integer> idsCita) {
        List<Models.Cita> res = new ArrayList<>();
        for (Models.Cita c : ApiService.citas()) {
            if (idsCita.contains(c.idCita())) {
                res.add(c);
            }
        }
        return res;
    }

    /**
     * Obtiene los mecanicos asignados a una lista de servicios.
     *
     * @param servicios servicios de referencia
     * @return mecanicos vinculados, sin repetir
     */
    private static List<Models.Mecanico> mecanicosDeServicios(
            List<Models.Servicio> servicios) {
        Set<Integer> idsMec = new LinkedHashSet<>();
        for (Models.Servicio s : servicios) {
            if (s.idMecanico() != null) {
                idsMec.add(s.idMecanico());
            }
        }
        List<Models.Mecanico> res = new ArrayList<>();
        for (Models.Mecanico m : ApiService.mecanicos()) {
            if (idsMec.contains(m.idMecanico())) {
                res.add(m);
            }
        }
        return res;
    }

    // ---- extractores de conjuntos de ids ----

    /**
     * @param vehiculos lista de vehiculos
     * @return conjunto de sus identificadores
     */
    private static Set<Integer> idsVehiculo(List<Models.Vehiculo> vehiculos) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Models.Vehiculo v : vehiculos) {
            ids.add(v.idVehiculo());
        }
        return ids;
    }

    /**
     * @param citas lista de citas
     * @return conjunto de sus identificadores
     */
    private static Set<Integer> idsCita(List<Models.Cita> citas) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Models.Cita c : citas) {
            ids.add(c.idCita());
        }
        return ids;
    }

    /**
     * @param servicios lista de servicios
     * @return conjunto de sus identificadores
     */
    private static Set<Integer> idsServicio(List<Models.Servicio> servicios) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Models.Servicio s : servicios) {
            ids.add(s.idServicio());
        }
        return ids;
    }

    /**
     * @param pagos lista de pagos
     * @return conjunto de sus identificadores
     */
    private static Set<Integer> idsPago(List<Models.Pago> pagos) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Models.Pago p : pagos) {
            ids.add(p.idPago());
        }
        return ids;
    }

    // ════════════════════════════════════════════════════════════════
    // BUSQUEDAS POR ID
    // ════════════════════════════════════════════════════════════════

    /**
     * Busca un cliente por id; si no aparece, lo intenta por nombre.
     *
     * @param idCliente id buscado
     * @param nombre    nombre legible de respaldo
     * @return el cliente, o {@code null} si no se encuentra
     */
    private static Models.Cliente buscarCliente(int idCliente, String nombre) {
        for (Models.Cliente c : ApiService.clientes()) {
            if (c.idCliente() == idCliente && idCliente > 0) {
                return c;
            }
        }
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        for (Models.Cliente c : ApiService.clientes()) {
            if (coincide(c.nombreCompleto(), nombre)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Busca un vehiculo por id.
     *
     * @param idVehiculo id buscado
     * @return el vehiculo, o {@code null} si no se encuentra
     */
    private static Models.Vehiculo buscarVehiculo(int idVehiculo) {
        for (Models.Vehiculo v : ApiService.vehiculos()) {
            if (v.idVehiculo() == idVehiculo) {
                return v;
            }
        }
        return null;
    }

    /**
     * Busca una cita por id.
     *
     * @param idCita id buscado
     * @return la cita, o {@code null} si no se encuentra
     */
    private static Models.Cita buscarCita(int idCita) {
        for (Models.Cita c : ApiService.citas()) {
            if (c.idCita() == idCita) {
                return c;
            }
        }
        return null;
    }

    /**
     * Busca un servicio por id.
     *
     * @param idServicio id buscado
     * @return el servicio, o {@code null} si no se encuentra
     */
    private static Models.Servicio buscarServicio(int idServicio) {
        for (Models.Servicio s : ApiService.servicios()) {
            if (s.idServicio() == idServicio) {
                return s;
            }
        }
        return null;
    }

    /**
     * Busca un pago por id.
     *
     * @param idPago id buscado
     * @return el pago, o {@code null} si no se encuentra
     */
    private static Models.Pago buscarPago(int idPago) {
        for (Models.Pago p : ApiService.pagos()) {
            if (p.idPago() == idPago) {
                return p;
            }
        }
        return null;
    }

    /**
     * Busca un empleado por id.
     *
     * @param idEmpleado id buscado
     * @return el empleado, o {@code null} si no se encuentra
     */
    private static Models.Empleado buscarEmpleado(int idEmpleado) {
        for (Models.Empleado e : ApiService.empleados()) {
            if (e.idEmpleado() == idEmpleado) {
                return e;
            }
        }
        return null;
    }

    /**
     * Busca un mecanico por id.
     *
     * @param idMecanico id buscado
     * @return el mecanico, o {@code null} si no se encuentra
     */
    private static Models.Mecanico buscarMecanico(int idMecanico) {
        for (Models.Mecanico m : ApiService.mecanicos()) {
            if (m.idMecanico() == idMecanico) {
                return m;
            }
        }
        return null;
    }

    /**
     * Busca un proveedor por id.
     *
     * @param idProveedor id buscado
     * @return el proveedor, o {@code null} si no se encuentra
     */
    private static Models.Proveedor buscarProveedor(int idProveedor) {
        for (Models.Proveedor p : ApiService.proveedores()) {
            if (p.idProveedor() == idProveedor) {
                return p;
            }
        }
        return null;
    }

    /**
     * Busca un taller por id.
     *
     * @param idTaller id buscado
     * @return el taller, o {@code null} si no se encuentra
     */
    private static Models.Taller buscarTaller(int idTaller) {
        for (Models.Taller t : ApiService.talleres()) {
            if (t.idTaller() == idTaller) {
                return t;
            }
        }
        return null;
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES
    // ════════════════════════════════════════════════════════════════

    /**
     * Devuelve una descripcion corta de un vehiculo.
     *
     * @param v vehiculo
     * @return texto "Marca Modelo Anio"
     */
    private static String descripcionVehiculo(Models.Vehiculo v) {
        return NameResolver.vehiculo(v);
    }

    /**
     * Compara dos enteros tolerando {@code null} en el primero.
     *
     * @param valor    entero que puede ser null (FK opcional)
     * @param objetivo entero objetivo
     * @return {@code true} si valor no es null y coincide con objetivo
     */
    private static boolean igualId(Integer valor, int objetivo) {
        return valor != null && valor == objetivo;
    }

    /**
     * Compara dos textos de forma tolerante a mayusculas y espacios.
     *
     * @param a primer texto
     * @param b segundo texto
     * @return {@code true} si ambos no estan vacios y coinciden
     */
    private static boolean coincide(String a, String b) {
        if (a == null || b == null || a.isBlank() || b.isBlank()) {
            return false;
        }
        return norm(a).equals(norm(b));
    }

    /**
     * Normaliza un texto: sin espacios sobrantes ni mayusculas.
     *
     * @param value texto de entrada
     * @return texto normalizado, nunca null
     */
    private static String norm(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    /**
     * Devuelve el texto, o un guion si esta vacio o es null.
     *
     * @param value texto de entrada
     * @return el texto o {@code "-"}
     */
    private static String textoOguion(String value) {
        return (value == null || value.isBlank()) ? "-" : value.trim();
    }

    /**
     * Formatea un valor numerico como dinero.
     *
     * @param amount cantidad
     * @return cadena con dos decimales y separador de miles
     */
    private static String money(double amount) {
        return String.format("%,.2f", amount);
    }

    /**
     * Texto legible del tipo de pago: usa el texto que pudo venir en la
     * respuesta o lo resuelve por id mediante {@link NameResolver}.
     *
     * @param pago pago de referencia
     * @return nombre del tipo de pago
     */
    private static String tipoPagoLegible(Models.Pago pago) {
        if (pago.tipoPago() != null && !pago.tipoPago().isBlank()) {
            return pago.tipoPago().trim();
        }
        return NameResolver.tipoPago(pago.idTipoPago());
    }

    /**
     * Texto legible del metodo de pago: usa el texto que pudo venir en la
     * respuesta o lo resuelve por id mediante {@link NameResolver}.
     *
     * @param pago pago de referencia
     * @return nombre del metodo de pago
     */
    private static String metodoPagoLegible(Models.Pago pago) {
        if (pago.metodo() != null && !pago.metodo().isBlank()) {
            return pago.metodo().trim();
        }
        return NameResolver.metodoPago(pago.idMetodo());
    }
}
