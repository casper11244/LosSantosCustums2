package com.lossantos.receptionist.service;

import com.lossantos.receptionist.model.Models;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio de <b>relaciones 360&deg;</b> del rol Recepcionista.
 *
 * <p>La API SantosCustoms expone cada recurso por separado
 * ({@code /api/clientes}, {@code /api/vehiculos}, {@code /api/cita}, ...).
 * Esta clase reconstruye el grafo de relaciones cruzando esos recursos por
 * sus identificadores, de modo que desde una sola entidad se pueda llegar a
 * todo lo que esta vinculado con ella:</p>
 *
 * <pre>
 *   Cliente ──&lt; Vehiculo ──&lt; Cita
 *                 │
 *                 └──&lt; (vehiculoDescripcion) ──&lt; Servicio ──&lt; Pago ──&lt; Facturacion
 *
 *   Servicio ──&lt; HistorialVehiculo   (por descripcion de vehiculo)
 *   Cita     ──&lt; Mecanico            (heuristica de asignacion)
 * </pre>
 *
 * <p>Los datos se obtienen siempre de {@link ApiService}, que ya hace las
 * peticiones GET reales a la API (o usa los datos de respaldo). Asi, cuando
 * el recepcionista pulsa el boton "Ver detalle" la vista llama a un metodo
 * {@code detalleXxx(...)} de esta clase y recibe un {@link Relacion360}
 * inmutable, listo para pintarse.</p>
 *
 * <p><b>Estrategia de enlace.</b> El enlace primario es siempre el id entero
 * ({@code idCliente}, {@code idVehiculo}, {@code idServicio}, {@code idPago}).
 * Cuando el modelo no expone el id intermedio (por ejemplo {@code Servicio}
 * no trae {@code idVehiculo}) se usa como puente la descripcion legible del
 * vehiculo, que la API entrega de forma consistente. Este puente esta
 * encapsulado aqui: si la API empieza a exponer el id, basta cambiar este
 * archivo.</p>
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
     * <p>Con valor {@code false} (estado actual), el detalle 360&deg; se
     * construye <b>cruzando en memoria</b> los recursos que ya devuelve
     * {@link ApiService} ({@code /api/clientes}, {@code /api/vehiculos}, ...).
     * No hace falta ningun endpoint extra y funciona contra la API real de
     * hoy.</p>
     *
     * <p>El dia que el backend publique endpoints de detalle dedicados —por
     * ejemplo {@code GET /api/clientes/{id}/detalle} que ya devuelva el
     * cliente con sus vehiculos, citas, pagos y facturas anidados— basta con
     * poner esta bandera en {@code true} e implementar el cuerpo de
     * {@link #detalleClienteDesdeApi(int)} (y sus hermanos). Las vistas
     * (botones "Ver detalle") <b>no necesitan ningun cambio</b>: siguen
     * llamando a {@code detalleCliente(...)}, {@code detalleVehiculo(...)},
     * etc.</p>
     *
     * <p>Ademas, si la bandera esta en {@code true} pero el endpoint falla o
     * todavia no existe, la resolucion cae automaticamente al cruce en
     * memoria, de modo que la interfaz nunca se queda sin datos.</p>
     */
    public static final boolean USAR_ENDPOINT_DEDICADO = false;

    /**
     * Plantilla del endpoint de detalle por recurso. El comodin {@code {id}}
     * se sustituye por el identificador de la entidad. Solo se usa cuando
     * {@link #USAR_ENDPOINT_DEDICADO} es {@code true}.
     *
     * <p>Ajustar estas rutas a las que finalmente exponga el backend.</p>
     */
    private static final String ENDPOINT_CLIENTE  = "clientes/{id}/detalle";
    private static final String ENDPOINT_VEHICULO = "vehiculos/{id}/detalle";
    private static final String ENDPOINT_CITA     = "cita/{id}/detalle";
    private static final String ENDPOINT_SERVICIO = "servicio/{id}/detalle";
    private static final String ENDPOINT_PAGO     = "pago/{id}/detalle";
    private static final String ENDPOINT_FACTURA  = "facturacion/{id}/detalle";

    /**
     * Punto de extension para conectar el endpoint dedicado de cliente.
     *
     * <p>Hoy devuelve {@code null} a proposito: indica "no resuelto por API,
     * usa el cruce en memoria". Cuando el backend tenga el endpoint, este
     * metodo debe hacer el {@code GET} y mapear la respuesta JSON anidada a
     * un {@link Relacion360}. Esqueleto sugerido:</p>
     *
     * <pre>
     *   String ep = ENDPOINT_CLIENTE.replace("{id}", String.valueOf(idCliente));
     *   DetalleClienteDto dto = ApiService.getDetalle(ep, DetalleClienteDto.class);
     *   return mapearDtoARelacion(dto);
     * </pre>
     *
     * @param idCliente identificador del cliente
     * @return el detalle resuelto por la API, o {@code null} si aun no se
     *         implementa o el endpoint no respondio
     */
    private static Relacion360 detalleClienteDesdeApi(int idCliente) {
        // TODO: implementar el GET a ENDPOINT_CLIENTE cuando exista en la API.
        return null;
    }

    /**
     * Punto de extension para el endpoint dedicado de vehiculo.
     *
     * @param idVehiculo identificador del vehiculo
     * @return el detalle resuelto por la API, o {@code null} si no aplica
     */
    private static Relacion360 detalleVehiculoDesdeApi(int idVehiculo) {
        // TODO: implementar el GET a ENDPOINT_VEHICULO cuando exista.
        return null;
    }

    /**
     * Punto de extension para el endpoint dedicado de cita.
     *
     * @param idCita identificador de la cita
     * @return el detalle resuelto por la API, o {@code null} si no aplica
     */
    private static Relacion360 detalleCitaDesdeApi(int idCita) {
        // TODO: implementar el GET a ENDPOINT_CITA cuando exista.
        return null;
    }

    /**
     * Punto de extension para el endpoint dedicado de servicio.
     *
     * @param idServicio identificador del servicio
     * @return el detalle resuelto por la API, o {@code null} si no aplica
     */
    private static Relacion360 detalleServicioDesdeApi(int idServicio) {
        // TODO: implementar el GET a ENDPOINT_SERVICIO cuando exista.
        return null;
    }

    /**
     * Punto de extension para el endpoint dedicado de pago.
     *
     * @param idPago identificador del pago
     * @return el detalle resuelto por la API, o {@code null} si no aplica
     */
    private static Relacion360 detallePagoDesdeApi(int idPago) {
        // TODO: implementar el GET a ENDPOINT_PAGO cuando exista.
        return null;
    }

    /**
     * Punto de extension para el endpoint dedicado de factura.
     *
     * @param idFactura identificador de la factura
     * @return el detalle resuelto por la API, o {@code null} si no aplica
     */
    private static Relacion360 detalleFacturaDesdeApi(int idFactura) {
        // TODO: implementar el GET a ENDPOINT_FACTURA cuando exista.
        return null;
    }

    /**
     * Intenta resolver el detalle por endpoint dedicado y, si no se logra,
     * cae al cruce en memoria.
     *
     * <p>Centraliza la regla "API primero, memoria de respaldo" para que los
     * seis metodos publicos {@code detalleXxx(...)} no la repitan.</p>
     *
     * @param desdeApi   resultado del intento por API (puede ser {@code null})
     * @param enMemoria  resultado garantizado del cruce en memoria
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
     * Paquete con todas las entidades vinculadas a un punto de partida.
     *
     * <p>Cualquier lista puede venir vacia (nunca {@code null}). El campo
     * {@code titulo} y {@code subtitulo} describen el punto de partida para
     * mostrarse como encabezado del panel de detalle.</p>
     *
     * @param titulo       encabezado del detalle (ej. nombre del cliente)
     * @param subtitulo    linea secundaria (ej. RFC, placas, folio)
     * @param origen       tipo de entidad desde la que se navego
     * @param cliente      cliente raiz de la relacion (puede ser null)
     * @param vehiculos    vehiculos vinculados
     * @param citas        citas vinculadas
     * @param servicios    servicios vinculados
     * @param pagos        pagos vinculados
     * @param facturas     facturas vinculadas
     * @param historial    historial de servicio vinculado
     * @param mecanicos    mecanicos relacionados / disponibles
     */
    public record Relacion360(
            String titulo,
            String subtitulo,
            Origen origen,
            Models.Cliente cliente,
            List<Models.Vehiculo> vehiculos,
            List<Models.Cita> citas,
            List<Models.Servicio> servicios,
            List<Models.Pago> pagos,
            List<Models.Facturacion> facturas,
            List<Models.HistorialVehiculo> historial,
            List<Models.Mecanico> mecanicos
    ) {
        /** @return total facturado sumando todos los pagos vinculados */
        public double totalPagado() {
            return pagos.stream().mapToDouble(Models.Pago::monto).sum();
        }

        /** @return total de los servicios vinculados */
        public double totalServicios() {
            return servicios.stream().mapToDouble(Models.Servicio::total).sum();
        }

        /** @return saldo pendiente (servicios - pagos), nunca negativo */
        public double saldoPendiente() {
            return Math.max(0, totalServicios() - totalPagado());
        }
    }

    /** Tipo de entidad desde la que se solicita el detalle. */
    public enum Origen { CLIENTE, VEHICULO, CITA, SERVICIO, PAGO, FACTURA }

    // ════════════════════════════════════════════════════════════════
    // PUNTO DE ENTRADA POR CLIENTE
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con un cliente: sus vehiculos, las citas
     * de esos vehiculos, los servicios, los pagos, las facturas, el
     * historial y los mecanicos que han intervenido.
     *
     * <p>Si {@link #USAR_ENDPOINT_DEDICADO} esta activo intenta primero el
     * endpoint dedicado; en cualquier otro caso (o si este falla) usa el
     * cruce en memoria.</p>
     *
     * @param cliente cliente raiz
     * @return paquete de relaciones (listas nunca nulas)
     */
    public static Relacion360 detalleCliente(Models.Cliente cliente) {
        Relacion360 desdeApi = USAR_ENDPOINT_DEDICADO
                ? detalleClienteDesdeApi(cliente.idCliente())
                : null;
        return resolver(desdeApi, detalleClienteEnMemoria(cliente));
    }

    /**
     * Construye el detalle del cliente cruzando en memoria los recursos que
     * ya devuelve {@link ApiService}.
     *
     * @param cliente cliente raiz
     * @return paquete de relaciones (listas nunca nulas)
     */
    private static Relacion360 detalleClienteEnMemoria(Models.Cliente cliente) {
        List<Models.Vehiculo> todosVeh = ApiService.vehiculos();
        List<Models.Cita> todasCitas = ApiService.citas();
        List<Models.Servicio> todosServ = ApiService.servicios();
        List<Models.Pago> todosPagos = ApiService.pagos();
        List<Models.Facturacion> todasFact = ApiService.facturacion();
        List<Models.HistorialVehiculo> todoHist = ApiService.historialVehiculo();
        List<Models.Mecanico> todosMec = ApiService.mecanicos();

        // 1) Vehiculos del cliente: por idCliente, con respaldo por nombre.
        List<Models.Vehiculo> vehiculos = new ArrayList<>();
        for (Models.Vehiculo v : todosVeh) {
            if (v.idCliente() == cliente.idCliente()
                    || coincideNombre(v.clienteNombre(), cliente)) {
                vehiculos.add(v);
            }
        }

        // Conjunto de descripciones de vehiculo del cliente (puente).
        Set<String> descVeh = new LinkedHashSet<>();
        Set<Integer> idsVeh = new LinkedHashSet<>();
        for (Models.Vehiculo v : vehiculos) {
            descVeh.add(norm(v.descripcion()));
            idsVeh.add(v.idVehiculo());
        }

        // 2) Citas: por idVehiculo o por nombre de cliente.
        List<Models.Cita> citas = new ArrayList<>();
        for (Models.Cita c : todasCitas) {
            if (idsVeh.contains(c.idVehiculo())
                    || coincideNombre(c.clienteNombre(), cliente)) {
                citas.add(c);
            }
        }

        // 3) Servicios: por nombre de cliente o por descripcion de vehiculo.
        List<Models.Servicio> servicios = new ArrayList<>();
        Set<Integer> idsServ = new LinkedHashSet<>();
        for (Models.Servicio s : todosServ) {
            if (coincideNombre(s.clienteNombre(), cliente)
                    || descVeh.contains(norm(s.vehiculoDescripcion()))) {
                servicios.add(s);
                idsServ.add(s.idServicio());
            }
        }

        // 4) Pagos: por idServicio (de los servicios del cliente) o por nombre.
        List<Models.Pago> pagos = new ArrayList<>();
        Set<Integer> idsPago = new LinkedHashSet<>();
        for (Models.Pago p : todosPagos) {
            if (idsServ.contains(p.idServicio())
                    || coincideNombre(p.clienteNombre(), cliente)) {
                pagos.add(p);
                idsPago.add(p.idPago());
            }
        }

        // 5) Facturas: por idPago (de los pagos del cliente) o por nombre/RFC.
        List<Models.Facturacion> facturas = new ArrayList<>();
        for (Models.Facturacion f : todasFact) {
            if (idsPago.contains(f.idPago())
                    || coincideNombre(f.clienteNombre(), cliente)
                    || coincideRfc(f.rfcCliente(), cliente.rfc())) {
                facturas.add(f);
            }
        }

        // 6) Historial: por descripcion de vehiculo o por nombre de cliente.
        List<Models.HistorialVehiculo> historial = new ArrayList<>();
        for (Models.HistorialVehiculo h : todoHist) {
            if (descVeh.contains(norm(h.vehiculoDescripcion()))
                    || coincideNombre(h.clienteNombre(), cliente)) {
                historial.add(h);
            }
        }

        // 7) Mecanicos: no hay enlace directo recepcionista->mecanico, se
        //    ofrecen los disponibles como informacion de apoyo.
        List<Models.Mecanico> mecanicos = new ArrayList<>(todosMec);

        return new Relacion360(
                cliente.nombreCompleto(),
                "Cliente #" + cliente.idCliente() + "  ·  RFC " + textoOguion(cliente.rfc()),
                Origen.CLIENTE,
                cliente,
                vehiculos, citas, servicios, pagos, facturas, historial, mecanicos);
    }

    // ════════════════════════════════════════════════════════════════
    // PUNTO DE ENTRADA POR VEHICULO
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con un vehiculo: su cliente propietario,
     * sus citas, los servicios de ese vehiculo, los pagos y facturas
     * derivados y el historial.
     *
     * @param vehiculo vehiculo raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleVehiculo(Models.Vehiculo vehiculo) {
        Relacion360 desdeApi = USAR_ENDPOINT_DEDICADO
                ? detalleVehiculoDesdeApi(vehiculo.idVehiculo())
                : null;
        return resolver(desdeApi, detalleVehiculoEnMemoria(vehiculo));
    }

    /**
     * Construye el detalle del vehiculo cruzando en memoria los recursos de
     * {@link ApiService}.
     *
     * @param vehiculo vehiculo raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleVehiculoEnMemoria(Models.Vehiculo vehiculo) {
        Models.Cliente cliente = buscarCliente(vehiculo.idCliente(),
                vehiculo.clienteNombre());

        List<Models.Cita> todasCitas = ApiService.citas();
        List<Models.Servicio> todosServ = ApiService.servicios();
        List<Models.Pago> todosPagos = ApiService.pagos();
        List<Models.Facturacion> todasFact = ApiService.facturacion();
        List<Models.HistorialVehiculo> todoHist = ApiService.historialVehiculo();

        String desc = norm(vehiculo.descripcion());

        // Citas del vehiculo: por idVehiculo (enlace fuerte).
        List<Models.Cita> citas = new ArrayList<>();
        for (Models.Cita c : todasCitas) {
            if (c.idVehiculo() == vehiculo.idVehiculo()
                    || desc.equals(norm(c.vehiculoDescripcion()))) {
                citas.add(c);
            }
        }

        // Servicios del vehiculo: puente por descripcion.
        List<Models.Servicio> servicios = new ArrayList<>();
        Set<Integer> idsServ = new LinkedHashSet<>();
        for (Models.Servicio s : todosServ) {
            if (desc.equals(norm(s.vehiculoDescripcion()))) {
                servicios.add(s);
                idsServ.add(s.idServicio());
            }
        }

        // Pagos: por idServicio de los servicios del vehiculo.
        List<Models.Pago> pagos = new ArrayList<>();
        Set<Integer> idsPago = new LinkedHashSet<>();
        for (Models.Pago p : todosPagos) {
            if (idsServ.contains(p.idServicio())) {
                pagos.add(p);
                idsPago.add(p.idPago());
            }
        }

        // Facturas: por idPago.
        List<Models.Facturacion> facturas = new ArrayList<>();
        for (Models.Facturacion f : todasFact) {
            if (idsPago.contains(f.idPago())) {
                facturas.add(f);
            }
        }

        // Historial del vehiculo: puente por descripcion.
        List<Models.HistorialVehiculo> historial = new ArrayList<>();
        for (Models.HistorialVehiculo h : todoHist) {
            if (desc.equals(norm(h.vehiculoDescripcion()))) {
                historial.add(h);
            }
        }

        return new Relacion360(
                vehiculo.descripcion(),
                "Vehiculo #" + vehiculo.idVehiculo()
                        + "  ·  Placas " + textoOguion(vehiculo.placas())
                        + "  ·  Propietario " + textoOguion(vehiculo.clienteNombre()),
                Origen.VEHICULO,
                cliente,
                List.of(vehiculo), citas, servicios, pagos, facturas,
                historial, ApiService.mecanicos());
    }

    // ════════════════════════════════════════════════════════════════
    // PUNTO DE ENTRADA POR CITA
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con una cita: su vehiculo, su cliente,
     * los servicios derivados de ese vehiculo y los pagos / facturas.
     *
     * @param cita cita raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleCita(Models.Cita cita) {
        Relacion360 desdeApi = USAR_ENDPOINT_DEDICADO
                ? detalleCitaDesdeApi(cita.idCita())
                : null;
        return resolver(desdeApi, detalleCitaEnMemoria(cita));
    }

    /**
     * Construye el detalle de la cita cruzando en memoria los recursos de
     * {@link ApiService}.
     *
     * @param cita cita raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleCitaEnMemoria(Models.Cita cita) {
        Models.Vehiculo vehiculo = buscarVehiculo(cita.idVehiculo(),
                cita.vehiculoDescripcion());
        Models.Cliente cliente = vehiculo != null
                ? buscarCliente(vehiculo.idCliente(), vehiculo.clienteNombre())
                : buscarClientePorNombre(cita.clienteNombre());

        String desc = vehiculo != null
                ? norm(vehiculo.descripcion())
                : norm(cita.vehiculoDescripcion());

        List<Models.Servicio> servicios = new ArrayList<>();
        Set<Integer> idsServ = new LinkedHashSet<>();
        for (Models.Servicio s : ApiService.servicios()) {
            if (desc.equals(norm(s.vehiculoDescripcion()))) {
                servicios.add(s);
                idsServ.add(s.idServicio());
            }
        }

        List<Models.Pago> pagos = new ArrayList<>();
        Set<Integer> idsPago = new LinkedHashSet<>();
        for (Models.Pago p : ApiService.pagos()) {
            if (idsServ.contains(p.idServicio())) {
                pagos.add(p);
                idsPago.add(p.idPago());
            }
        }

        List<Models.Facturacion> facturas = new ArrayList<>();
        for (Models.Facturacion f : ApiService.facturacion()) {
            if (idsPago.contains(f.idPago())) {
                facturas.add(f);
            }
        }

        List<Models.HistorialVehiculo> historial = new ArrayList<>();
        for (Models.HistorialVehiculo h : ApiService.historialVehiculo()) {
            if (desc.equals(norm(h.vehiculoDescripcion()))) {
                historial.add(h);
            }
        }

        List<Models.Vehiculo> veh = vehiculo != null
                ? List.of(vehiculo) : List.of();

        return new Relacion360(
                "Cita #" + cita.idCita(),
                "Vehiculo " + textoOguion(cita.vehiculoDescripcion())
                        + "  ·  " + textoOguion(cita.fechaHora())
                        + "  ·  Estado " + textoOguion(cita.estadoCita()),
                Origen.CITA,
                cliente,
                veh, List.of(cita), servicios, pagos, facturas,
                historial, ApiService.mecanicos());
    }

    // ════════════════════════════════════════════════════════════════
    // PUNTO DE ENTRADA POR SERVICIO
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con un servicio: el vehiculo y cliente
     * que lo originaron, los pagos del servicio y las facturas de esos
     * pagos.
     *
     * @param servicio servicio raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleServicio(Models.Servicio servicio) {
        Relacion360 desdeApi = USAR_ENDPOINT_DEDICADO
                ? detalleServicioDesdeApi(servicio.idServicio())
                : null;
        return resolver(desdeApi, detalleServicioEnMemoria(servicio));
    }

    /**
     * Construye el detalle del servicio cruzando en memoria los recursos de
     * {@link ApiService}.
     *
     * @param servicio servicio raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleServicioEnMemoria(Models.Servicio servicio) {
        Models.Vehiculo vehiculo = buscarVehiculoPorDescripcion(
                servicio.vehiculoDescripcion());
        Models.Cliente cliente = vehiculo != null
                ? buscarCliente(vehiculo.idCliente(), vehiculo.clienteNombre())
                : buscarClientePorNombre(servicio.clienteNombre());

        List<Models.Pago> pagos = new ArrayList<>();
        Set<Integer> idsPago = new LinkedHashSet<>();
        for (Models.Pago p : ApiService.pagos()) {
            if (p.idServicio() == servicio.idServicio()) {
                pagos.add(p);
                idsPago.add(p.idPago());
            }
        }

        List<Models.Facturacion> facturas = new ArrayList<>();
        for (Models.Facturacion f : ApiService.facturacion()) {
            if (idsPago.contains(f.idPago())) {
                facturas.add(f);
            }
        }

        // Citas del mismo vehiculo (contexto del servicio).
        List<Models.Cita> citas = new ArrayList<>();
        String desc = norm(servicio.vehiculoDescripcion());
        for (Models.Cita c : ApiService.citas()) {
            if (desc.equals(norm(c.vehiculoDescripcion()))
                    || (vehiculo != null && c.idVehiculo() == vehiculo.idVehiculo())) {
                citas.add(c);
            }
        }

        List<Models.HistorialVehiculo> historial = new ArrayList<>();
        for (Models.HistorialVehiculo h : ApiService.historialVehiculo()) {
            if (desc.equals(norm(h.vehiculoDescripcion()))) {
                historial.add(h);
            }
        }

        List<Models.Vehiculo> veh = vehiculo != null
                ? List.of(vehiculo) : List.of();

        return new Relacion360(
                "Servicio #" + servicio.idServicio(),
                textoOguion(servicio.tipoServicio())
                        + "  ·  " + textoOguion(servicio.vehiculoDescripcion())
                        + "  ·  Total $ " + String.format("%,.2f", servicio.total()),
                Origen.SERVICIO,
                cliente,
                veh, citas, List.of(servicio), pagos, facturas,
                historial, ApiService.mecanicos());
    }

    // ════════════════════════════════════════════════════════════════
    // PUNTO DE ENTRADA POR PAGO
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con un pago: el servicio que abona, el
     * vehiculo y cliente de ese servicio, y la factura del pago.
     *
     * @param pago pago raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detallePago(Models.Pago pago) {
        Relacion360 desdeApi = USAR_ENDPOINT_DEDICADO
                ? detallePagoDesdeApi(pago.idPago())
                : null;
        return resolver(desdeApi, detallePagoEnMemoria(pago));
    }

    /**
     * Construye el detalle del pago cruzando en memoria los recursos de
     * {@link ApiService}.
     *
     * @param pago pago raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detallePagoEnMemoria(Models.Pago pago) {
        Models.Servicio servicio = null;
        for (Models.Servicio s : ApiService.servicios()) {
            if (s.idServicio() == pago.idServicio()) {
                servicio = s;
                break;
            }
        }

        Models.Vehiculo vehiculo = servicio != null
                ? buscarVehiculoPorDescripcion(servicio.vehiculoDescripcion())
                : null;
        Models.Cliente cliente = vehiculo != null
                ? buscarCliente(vehiculo.idCliente(), vehiculo.clienteNombre())
                : buscarClientePorNombre(pago.clienteNombre());

        List<Models.Facturacion> facturas = new ArrayList<>();
        for (Models.Facturacion f : ApiService.facturacion()) {
            if (f.idPago() == pago.idPago()) {
                facturas.add(f);
            }
        }

        List<Models.Servicio> servicios = servicio != null
                ? List.of(servicio) : List.of();
        List<Models.Vehiculo> veh = vehiculo != null
                ? List.of(vehiculo) : List.of();

        return new Relacion360(
                "Pago #" + pago.idPago(),
                textoOguion(pago.tipoPago()) + " · " + textoOguion(pago.metodo())
                        + "  ·  Monto $ " + String.format("%,.2f", pago.monto())
                        + "  ·  Servicio #" + pago.idServicio(),
                Origen.PAGO,
                cliente,
                veh, List.of(), servicios, List.of(pago), facturas,
                List.of(), ApiService.mecanicos());
    }

    // ════════════════════════════════════════════════════════════════
    // PUNTO DE ENTRADA POR FACTURA
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve todo lo relacionado con una factura: el pago facturado, el
     * servicio de ese pago, el vehiculo y el cliente.
     *
     * @param factura factura raiz
     * @return paquete de relaciones
     */
    public static Relacion360 detalleFactura(Models.Facturacion factura) {
        Relacion360 desdeApi = USAR_ENDPOINT_DEDICADO
                ? detalleFacturaDesdeApi(factura.idFacturacion())
                : null;
        return resolver(desdeApi, detalleFacturaEnMemoria(factura));
    }

    /**
     * Construye el detalle de la factura cruzando en memoria los recursos de
     * {@link ApiService}.
     *
     * @param factura factura raiz
     * @return paquete de relaciones
     */
    private static Relacion360 detalleFacturaEnMemoria(Models.Facturacion factura) {
        Models.Pago pago = null;
        for (Models.Pago p : ApiService.pagos()) {
            if (p.idPago() == factura.idPago()) {
                pago = p;
                break;
            }
        }

        Models.Servicio servicio = null;
        if (pago != null) {
            for (Models.Servicio s : ApiService.servicios()) {
                if (s.idServicio() == pago.idServicio()) {
                    servicio = s;
                    break;
                }
            }
        }

        Models.Vehiculo vehiculo = servicio != null
                ? buscarVehiculoPorDescripcion(servicio.vehiculoDescripcion())
                : null;
        Models.Cliente cliente = vehiculo != null
                ? buscarCliente(vehiculo.idCliente(), vehiculo.clienteNombre())
                : buscarClientePorNombre(factura.clienteNombre());

        List<Models.Pago> pagos = pago != null ? List.of(pago) : List.of();
        List<Models.Servicio> servicios = servicio != null
                ? List.of(servicio) : List.of();
        List<Models.Vehiculo> veh = vehiculo != null
                ? List.of(vehiculo) : List.of();

        return new Relacion360(
                "Factura #" + factura.idFacturacion(),
                "Pago #" + factura.idPago()
                        + "  ·  RFC " + textoOguion(factura.rfcCliente())
                        + "  ·  Monto $ " + String.format("%,.2f", factura.monto())
                        + "  ·  Emisor " + textoOguion(factura.taller()),
                Origen.FACTURA,
                cliente,
                veh, List.of(), servicios, pagos, List.of(factura),
                List.of(), ApiService.mecanicos());
    }

    // ════════════════════════════════════════════════════════════════
    // BUSQUEDAS AUXILIARES
    // ════════════════════════════════════════════════════════════════

    /**
     * Busca un cliente por id; si no aparece, lo intenta por nombre.
     *
     * @param idCliente id buscado
     * @param nombre    nombre legible de respaldo
     * @return el cliente, o {@code null} si no se encuentra
     */
    private static Models.Cliente buscarCliente(int idCliente, String nombre) {
        List<Models.Cliente> clientes = ApiService.clientes();
        for (Models.Cliente c : clientes) {
            if (c.idCliente() == idCliente && idCliente > 0) {
                return c;
            }
        }
        return buscarClientePorNombre(nombre);
    }

    /**
     * Busca un cliente comparando su nombre completo.
     *
     * @param nombre nombre legible buscado
     * @return el cliente, o {@code null} si no hay coincidencia
     */
    private static Models.Cliente buscarClientePorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        String objetivo = norm(nombre);
        for (Models.Cliente c : ApiService.clientes()) {
            if (norm(c.nombreCompleto()).equals(objetivo)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Busca un vehiculo por id; si no aparece, lo intenta por descripcion.
     *
     * @param idVehiculo  id buscado
     * @param descripcion descripcion legible de respaldo
     * @return el vehiculo, o {@code null} si no se encuentra
     */
    private static Models.Vehiculo buscarVehiculo(int idVehiculo,
                                                  String descripcion) {
        for (Models.Vehiculo v : ApiService.vehiculos()) {
            if (v.idVehiculo() == idVehiculo && idVehiculo > 0) {
                return v;
            }
        }
        return buscarVehiculoPorDescripcion(descripcion);
    }

    /**
     * Busca un vehiculo comparando su descripcion legible.
     *
     * @param descripcion descripcion buscada
     * @return el vehiculo, o {@code null} si no hay coincidencia
     */
    private static Models.Vehiculo buscarVehiculoPorDescripcion(
            String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }
        String objetivo = norm(descripcion);
        for (Models.Vehiculo v : ApiService.vehiculos()) {
            if (norm(v.descripcion()).equals(objetivo)) {
                return v;
            }
        }
        return null;
    }

    // ════════════════════════════════════════════════════════════════
    // COMPARACIONES NORMALIZADAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Compara el nombre legible de una entidad con el del cliente.
     *
     * @param nombreEntidad nombre que trae la entidad relacionada
     * @param cliente       cliente de referencia
     * @return {@code true} si los nombres coinciden tras normalizar
     */
    private static boolean coincideNombre(String nombreEntidad,
                                          Models.Cliente cliente) {
        if (nombreEntidad == null || nombreEntidad.isBlank()) {
            return false;
        }
        return norm(nombreEntidad).equals(norm(cliente.nombreCompleto()));
    }

    /**
     * Compara dos RFC de forma tolerante a mayusculas y espacios.
     *
     * @param rfcA primer RFC
     * @param rfcB segundo RFC
     * @return {@code true} si ambos RFC no estan vacios y coinciden
     */
    private static boolean coincideRfc(String rfcA, String rfcB) {
        if (rfcA == null || rfcB == null
                || rfcA.isBlank() || rfcB.isBlank()) {
            return false;
        }
        return norm(rfcA).equals(norm(rfcB));
    }

    /**
     * Normaliza un texto para comparar: sin espacios sobrantes ni mayusculas.
     *
     * @param value texto de entrada (puede ser null)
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
}
