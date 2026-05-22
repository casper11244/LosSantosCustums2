package com.lossantos.warehouse.service;

import com.lossantos.warehouse.model.Models;

import java.util.ArrayList;
import java.util.List;

/**
 * Proveedor de datos simulados para la interfaz del Almacen.
 *
 * <p>Solo se usa como respaldo cuando {@code ApiConfig.USE_MOCK_DATA} es
 * {@code true}. Con la API conectada, {@link ApiService} consulta el servidor
 * real y esta clase queda como datos de demostracion offline.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class MockDataProvider {

    private MockDataProvider() {
        // Clase de utilidad, no instanciable
    }

    /** Taller por defecto usado en los datos simulados. */
    private static final int TALLER = 1;

    // ════════════════════════════════════════════════════════════════
    // REPUESTOS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de repuestos del inventario
     */
    public static List<Models.Repuesto> repuestos() {
        List<Models.Repuesto> lista = new ArrayList<>();
        lista.add(new Models.Repuesto(1, "Aceite de motor 5W30", "Mobil",
                350.00, 20, "MOB-5W30-4L", 1, "Autopartes Garcia S.A.",
                1, "Aceites y Lubricantes", 5, TALLER));
        lista.add(new Models.Repuesto(2, "Filtro de aire premium", "Bosch",
                280.00, 15, "BOSCH-AF1234", 1, "Autopartes Garcia S.A.",
                2, "Filtros", 3, TALLER));
        lista.add(new Models.Repuesto(3, "Balatas delanteras ceramicas", "Brembo",
                890.00, 2, "BREMBO-BD-09", 2, "Refacciones del Norte",
                3, "Frenos", 4, TALLER));
        lista.add(new Models.Repuesto(4, "Bujia de iridio", "NGK",
                145.00, 48, "NGK-IR-7B", 2, "Refacciones del Norte",
                4, "Encendido", 12, TALLER));
        lista.add(new Models.Repuesto(5, "Amortiguador trasero", "Monroe",
                1250.00, 0, "MON-AT-552", 3, "Distribuidora Pacifico",
                5, "Suspension", 2, TALLER));
        lista.add(new Models.Repuesto(6, "Liquido de frenos DOT 4", "ATE",
                95.00, 30, "ATE-DOT4-1L", 1, "Autopartes Garcia S.A.",
                3, "Frenos", 8, TALLER));
        lista.add(new Models.Repuesto(7, "Banda de distribucion", "Gates",
                620.00, 6, "GATES-BD-88", 3, "Distribuidora Pacifico",
                6, "Motor", 3, TALLER));
        lista.add(new Models.Repuesto(8, "Filtro de aceite", "Fram",
                110.00, 24, "FRAM-PH-7317", 1, "Autopartes Garcia S.A.",
                2, "Filtros", 10, TALLER));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // PROVEEDORES
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de proveedores
     */
    public static List<Models.Proveedor> proveedores() {
        List<Models.Proveedor> lista = new ArrayList<>();
        lista.add(new Models.Proveedor(1, "Autopartes Garcia S.A. de C.V.",
                "Lic. Garcia", "5587654321", "ventas@autopartesgarcia.com",
                TALLER));
        lista.add(new Models.Proveedor(2, "Refacciones del Norte",
                "Ing. Marta Solis", "8112349876", "contacto@refnorte.mx",
                TALLER));
        lista.add(new Models.Proveedor(3, "Distribuidora Pacifico",
                "Sr. Ramirez", "3331122334", "pedidos@distpacifico.com",
                TALLER));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // CATEGORIAS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de categorias de repuestos
     */
    public static List<Models.Categoria> categorias() {
        List<Models.Categoria> lista = new ArrayList<>();
        lista.add(new Models.Categoria(1, "Aceites y Lubricantes", 1));
        lista.add(new Models.Categoria(2, "Filtros", 2));
        lista.add(new Models.Categoria(3, "Frenos", 2));
        lista.add(new Models.Categoria(4, "Encendido", 1));
        lista.add(new Models.Categoria(5, "Suspension", 1));
        lista.add(new Models.Categoria(6, "Motor", 1));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // MOVIMIENTOS DE INVENTARIO
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada de movimientos de inventario
     */
    public static List<Models.MovimientoInventario> movimientos() {
        List<Models.MovimientoInventario> lista = new ArrayList<>();
        lista.add(new Models.MovimientoInventario(1, 1, "Aceite de motor 5W30",
                10, "entrada", "Reabastecimiento semanal", "2026-05-18", TALLER));
        lista.add(new Models.MovimientoInventario(2, 1, "Aceite de motor 5W30",
                -2, "salida", "Usado en servicio", "2026-05-19", TALLER));
        lista.add(new Models.MovimientoInventario(3, 4, "Bujia de iridio",
                48, "entrada", "Compra a proveedor", "2026-05-19", TALLER));
        lista.add(new Models.MovimientoInventario(4, 3, "Balatas delanteras ceramicas",
                -4, "salida", "Usado en servicio", "2026-05-20", TALLER));
        lista.add(new Models.MovimientoInventario(5, 8, "Filtro de aceite",
                24, "entrada", "Reabastecimiento", "2026-05-20", TALLER));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // HISTORIAL DE INVENTARIO
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista simulada del historial de inventario
     */
    public static List<Models.HistorialInventario> historial() {
        List<Models.HistorialInventario> lista = new ArrayList<>();
        lista.add(new Models.HistorialInventario(1, "Aceite de motor 5W30",
                "entrada", 10, 30, "2026-05-18 09:14"));
        lista.add(new Models.HistorialInventario(2, "Aceite de motor 5W30",
                "salida", -2, 28, "2026-05-19 11:02"));
        lista.add(new Models.HistorialInventario(3, "Bujia de iridio",
                "entrada", 48, 48, "2026-05-19 15:30"));
        lista.add(new Models.HistorialInventario(4, "Balatas delanteras ceramicas",
                "salida", -4, 2, "2026-05-20 10:47"));
        lista.add(new Models.HistorialInventario(5, "Filtro de aceite",
                "entrada", 24, 24, "2026-05-20 16:08"));
        return lista;
    }
}
