package com.lossantos.receptionist.service;

import com.lossantos.receptionist.model.Models;

import java.util.ArrayList;
import java.util.List;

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
                "Calle Principal 200, Del Valle, CDMX"));
        lista.add(new Models.Cliente(2, "Maria", "Garcia", "Hernandez",
                "GAHM850101XYZ", "5544332211", "maria.garcia@email.com",
                "Av. Universidad 450, Narvarte, CDMX"));
        lista.add(new Models.Cliente(3, "Carlos", "Ramirez", "Soto",
                "RASC780815QW2", "5588776655", "carlos.ramirez@email.com",
                "Blvd. Reforma 88, Juarez, CDMX"));
        lista.add(new Models.Cliente(4, "Ana", "Torres", "Vega",
                "TOVA920303LM9", "5511223344", "ana.torres@email.com",
                "Calle Roble 12, Coyoacan, CDMX"));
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
                "ABC-1234", "Toyota", "Corolla", 2022, "Rojo", 15000));
        lista.add(new Models.Vehiculo(2, 2, "Maria Garcia Hernandez",
                "XYZ-9876", "Nissan", "Sentra", 2021, "Blanco", 28400));
        lista.add(new Models.Vehiculo(3, 3, "Carlos Ramirez Soto",
                "JKL-5544", "Honda", "Civic", 2023, "Gris", 8200));
        lista.add(new Models.Vehiculo(4, 1, "Juan Perez Lopez",
                "MNO-3322", "Mazda", "CX-5", 2020, "Azul", 41000));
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
                "Programada", null));
        lista.add(new Models.Cita(2, 2, "Nissan Sentra 2021",
                "Maria Garcia Hernandez", "2026-05-22 11:30",
                "Confirmada", null));
        lista.add(new Models.Cita(3, 3, "Honda Civic 2023",
                "Carlos Ramirez Soto", "2026-05-23 10:00",
                "Programada", null));
        lista.add(new Models.Cita(4, 4, "Mazda CX-5 2020",
                "Juan Perez Lopez", "2026-05-20 16:00",
                "Cancelada", "El cliente no pudo asistir"));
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
                "Completado", 3500.00, "2026-05-18"));
        lista.add(new Models.Servicio(2, "Nissan Sentra 2021",
                "Maria Garcia Hernandez", "Cambio de frenos",
                "En Progreso", 2100.00, "2026-05-20"));
        lista.add(new Models.Servicio(3, "Honda Civic 2023",
                "Carlos Ramirez Soto", "Afinacion",
                "Pendiente", 1450.00, "2026-05-21"));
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
                "Contado", "Pagado", "Efectivo", 3500.00,
                "PAGO-COMPLETO-001"));
        lista.add(new Models.Pago(2, 2, "Maria Garcia Hernandez",
                "Abono", "Pendiente", "Tarjeta Credito", 1000.00,
                "ABONO-001"));
        lista.add(new Models.Pago(3, 2, "Maria Garcia Hernandez",
                "Abono", "Pendiente", "Transferencia", 600.00,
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
        lista.add(new Models.Facturacion(1, 1, "Juan Perez Lopez",
                "PELJ900101ABC", 3500.00, "2026-05-18",
                "Los Santos Customs"));
        return lista;
    }
}
