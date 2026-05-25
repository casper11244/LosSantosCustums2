package com.lossantos.receptionist.service;

import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Proveedor de datos simulados para la interfaz del Recepcionista.
 *
 * <p>Mientras la API REST no este conectada, esta clase entrega datos de
 * ejemplo coherentes para que la interfaz se pueda ver y navegar tal como se
 * veria en produccion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class MockDataProvider {

    private MockDataProvider() {
        // Clase de utilidad, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // CLIENTES
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de clientes
     */
    public static List<Models.Cliente> clientes() {
        List<Models.Cliente> lista = new ArrayList<>();
        lista.add(new Models.Cliente(1, "Juan", "Perez", "Lopez",
                "PELJ900101ABC", "5512345678", "juan@email.com",
                "Calle Principal 200, Del Valle, CDMX", 1));
        lista.add(new Models.Cliente(2, "Maria", "Garcia", "Hernandez",
                "GAHM850101XYZ", "5544332211", "maria.garcia@email.com",
                "Av. Universidad 450, Narvarte, CDMX", 2));
        lista.add(new Models.Cliente(3, "Carlos", "Ramirez", "Soto",
                "RASC780815QW2", "5588776655", "carlos.ramirez@email.com",
                "Blvd. Reforma 88, Juarez, CDMX", 3));
        lista.add(new Models.Cliente(4, "Ana", "Torres", "Vega",
                "TOVA920303LM9", "5511223344", "ana.torres@email.com",
                "Calle Roble 12, Coyoacan, CDMX", 4));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULOS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de vehiculos
     */
    public static List<Models.Vehiculo> vehiculos() {
        List<Models.Vehiculo> lista = new ArrayList<>();
        lista.add(new Models.Vehiculo(1, 1, "Juan Perez Lopez",
                "ABC-1234", "Toyota", "Corolla", 2022, "Rojo", 15000, 1));
        lista.add(new Models.Vehiculo(2, 2, "Maria Garcia Hernandez",
                "XYZ-9876", "Nissan", "Sentra", 2021, "Blanco", 28400, 2));
        lista.add(new Models.Vehiculo(3, 3, "Carlos Ramirez Soto",
                "JKL-5544", "Honda", "Civic", 2023, "Gris", 8200, 3));
        lista.add(new Models.Vehiculo(4, 1, "Juan Perez Lopez",
                "MNO-3322", "Mazda", "CX-5", 2020, "Azul", 41000, 4));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // CITAS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de citas
     */
    public static List<Models.Cita> citas() {
        List<Models.Cita> lista = new ArrayList<>();
        lista.add(new Models.Cita(1, 1, "Toyota Corolla 2022",
                "Juan Perez Lopez", "2026-05-22 09:00",
                "Programada", null, 1, 1,
                "Los Santos Customs Sucursal Centro"));
        lista.add(new Models.Cita(2, 2, "Nissan Sentra 2021",
                "Maria Garcia Hernandez", "2026-05-22 11:30",
                "Confirmada", null, 2, 1,
                "Los Santos Customs Sucursal Centro"));
        lista.add(new Models.Cita(3, 3, "Honda Civic 2023",
                "Carlos Ramirez Soto", "2026-05-23 10:00",
                "Programada", null, 1, 2,
                "Los Santos Customs Sucursal Norte"));
        lista.add(new Models.Cita(4, 4, "Mazda CX-5 2020",
                "Juan Perez Lopez", "2026-05-20 16:00",
                "Cancelada", "El cliente no pudo asistir", 3, 1,
                "Los Santos Customs Sucursal Centro"));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // SERVICIOS (consulta)
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de servicios
     */
    public static List<Models.Servicio> servicios() {
        List<Models.Servicio> lista = new ArrayList<>();
        lista.add(new Models.Servicio(1, "Toyota Corolla 2022",
                "Juan Perez Lopez", "Mantenimiento mayor",
                "Completado", 3500.00, "2026-05-18",
                1, 1, 1, 4, "Luis Martinez Gomez"));
        lista.add(new Models.Servicio(2, "Nissan Sentra 2021",
                "Maria Garcia Hernandez", "Cambio de frenos",
                "En Progreso", 2100.00, "2026-05-20",
                2, 2, 2, 2, "Roberto Sanchez Diaz"));
        lista.add(new Models.Servicio(3, "Honda Civic 2023",
                "Carlos Ramirez Soto", "Afinacion",
                "Pendiente", 1450.00, "2026-05-21",
                3, 3, 1, 1, "Luis Martinez Gomez"));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // PAGOS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de pagos
     */
    public static List<Models.Pago> pagos() {
        List<Models.Pago> lista = new ArrayList<>();
        lista.add(new Models.Pago(1, 1, "Juan Perez Lopez",
                1, "Contado", 1, "Pagado", 1, "Efectivo", 3500.00,
                "PAGO-COMPLETO-001"));
        lista.add(new Models.Pago(2, 2, "Maria Garcia Hernandez",
                2, "Abono", 2, "Pendiente", 2, "Tarjeta Credito", 1000.00,
                "ABONO-001"));
        lista.add(new Models.Pago(3, 2, "Maria Garcia Hernandez",
                2, "Abono", 2, "Pendiente", 1, "Transferencia", 600.00,
                "ABONO-002"));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // FACTURACION
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de facturas
     */
    public static List<Models.Facturacion> facturacion() {
        List<Models.Facturacion> lista = new ArrayList<>();
        lista.add(new Models.Facturacion(1, 1, 1, "Juan Perez Lopez",
                "PELJ900101ABC", 3500.00, "2026-05-18",
                "Los Santos Customs"));
        return lista;
    }

    /**
     * @return detalle simulado para impresion de factura
     */
    public static List<Models.DetalleFacturaCompleta> detalleFact(int idCliente) {
        if (idCliente != 1) {
            return List.of();
        }
        return List.of(new Models.DetalleFacturaCompleta(
                1,
                new Models.FacturaCliente(
                        "Juan", "Perez", "Lopez",
                        "PELJ900101ABC", "juan@email.com", "5511111111"),
                new Models.FacturaPago(1, "2026-05-18T10:00:00", 3500.00),
                new Models.FacturaTaller("Los Santos Customs", "LSCM292567"),
                List.of(new Models.FacturaLineaRepuesto(
                        1, "Filtro de aceite", 250.0, 250.0)),
                List.of(new Models.FacturaLineaServicio(
                        1, "Afinacion mayor", 3250.0, 3250.0))));
    }

    // ════════════════════════════════════════════════════════════════
    // MECANICOS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de mecanicos disponibles para consulta
     */
    public static List<Models.Mecanico> mecanicos() {
        List<Models.Mecanico> lista = new ArrayList<>();
        lista.add(new Models.Mecanico(1, "Luis Martinez Gomez",
                "Motores a gasolina", "ASE Master Technician", true, 1));
        lista.add(new Models.Mecanico(2, "Roberto Sanchez Diaz",
                "Frenos y suspension", "Certificacion Bosch", true, 2));
        lista.add(new Models.Mecanico(3, "Elena Vargas Ruiz",
                "Sistema electrico", "Diagnostico automotriz", false, 3));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTOS / INVENTARIO
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de repuestos de inventario
     */
    public static List<Models.Repuesto> repuestos() {
        List<Models.Repuesto> lista = new ArrayList<>();
        lista.add(new Models.Repuesto(1, "Aceite de motor 5W30",
                "Mobil", 350.00, 20, 5, "MOB-5W30-4L",
                "Autopartes Garcia", 1));
        lista.add(new Models.Repuesto(2, "Filtro de aire premium",
                "Bosch", 280.00, 15, 3, "BOSCH-AF1234",
                "Autopartes Garcia", 1));
        lista.add(new Models.Repuesto(3, "Balatas delanteras",
                "Brembo", 950.00, 2, 4, "BRM-BD-778",
                "Refacciones del Centro", 2));
        lista.add(new Models.Repuesto(4, "Bateria 12V 600A",
                "LTH", 2450.00, 0, 2, "LTH-600-12V",
                "Energia Automotriz", 3));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // TALLERES
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de talleres o sucursales
     */
    public static List<Models.Taller> talleres() {
        List<Models.Taller> lista = new ArrayList<>();
        lista.add(new Models.Taller(1,
                "Los Santos Customs Sucursal Centro",
                "LSC123456ABC", "Persona Moral",
                "Av. Reforma 100, Centro, CDMX", 10));
        lista.add(new Models.Taller(2,
                "Los Santos Customs Sucursal Norte",
                "LSN987654XYZ", "Persona Moral",
                "Av. Norte 250, Industrial, CDMX", 11));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // HISTORIAL DE VEHICULO
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de historial de servicios por vehiculo
     */
    /** Catalogos para combos en modo simulado. */
    public static List<Models.CatalogoItem> catalogo(ApiResource resource) {
        return switch (resource) {
            case ESTADO_CITA -> List.of(
                    item(1, "Programada"),
                    item(2, "Confirmada"),
                    item(3, "Cancelada"));
            case TIPO_PAGO -> List.of(
                    item(1, "Contado"),
                    item(2, "Abono"));
            case ESTADO_PAGO -> List.of(
                    item(1, "Pagado"),
                    item(2, "Pendiente"));
            case METODO -> List.of(
                    item(1, "Efectivo"),
                    item(2, "Tarjeta Credito"),
                    item(3, "Transferencia"));
            case TALLER -> talleres().stream()
                    .map(t -> item(t.idTaller(), t.nombre()))
                    .toList();
            case TIPO_SERVICIO -> List.of(
                    item(1, "Mantenimiento mayor"),
                    item(2, "Cambio de frenos"),
                    item(3, "Afinacion"));
            case ESTADO_SERVICIO -> List.of(
                    item(1, "Pendiente"),
                    item(2, "En Progreso"),
                    item(3, "Completado"),
                    item(4, "Entregado"));
            default -> List.of();
        };
    }

    public static List<Models.CatalogoItem> direccionesCatalogo() {
        Map<Integer, String> unicas = new LinkedHashMap<>();
        for (Models.Cliente c : clientes()) {
            if (c.idDireccion() != null && c.idDireccion() > 0) {
                unicas.putIfAbsent(c.idDireccion(), c.direccion());
            }
        }
        for (Models.Taller t : talleres()) {
            if (t.idDireccion() != null && t.idDireccion() > 0) {
                unicas.putIfAbsent(t.idDireccion(), t.direccion());
            }
        }
        return unicas.entrySet().stream()
                .map(e -> item(e.getKey(), e.getValue()))
                .toList();
    }

    public static List<Models.VersionModelo> versionesModelo() {
        List<Models.VersionModelo> lista = new ArrayList<>();
        for (Models.Vehiculo v : vehiculos()) {
            if (v.idVersion() == null || v.idVersion() <= 0) {
                continue;
            }
            String etiqueta = v.marca() + " " + v.modelo() + " (" + v.anio() + ")";
            lista.add(new Models.VersionModelo(v.idVersion(), etiqueta));
        }
        return lista;
    }

    private static Models.CatalogoItem item(int id, String nombre) {
        return new Models.CatalogoItem(id, nombre);
    }

    public static List<Models.HistorialVehiculo> historialVehiculo() {
        List<Models.HistorialVehiculo> lista = new ArrayList<>();
        lista.add(new Models.HistorialVehiculo(1,
                "Toyota Corolla 2022", "Juan Perez Lopez",
                "Cambio de Aceite", "Completado", "2026-04-10",
                "Cambio de aceite sintetico y filtro."));
        lista.add(new Models.HistorialVehiculo(2,
                "Toyota Corolla 2022", "Juan Perez Lopez",
                "Frenos", "Entregado", "2026-03-02",
                "Revision y ajuste de frenos delanteros."));
        lista.add(new Models.HistorialVehiculo(3,
                "Nissan Sentra 2021", "Maria Garcia Hernandez",
                "Diagnostico", "Completado", "2026-05-05",
                "Diagnostico general previo a reparacion."));
        return lista;
    }

}
