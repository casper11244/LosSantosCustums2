package com.lossantos.mechanic.util;

import javafx.scene.shape.SVGPath;

/**
 * Iconos SVG reutilizables para la interfaz del Mecanico.
 *
 * <p>Cada metodo devuelve una instancia <b>nueva</b> de {@link SVGPath} para
 * que pueda usarse de forma independiente en distintos lugares de la UI sin
 * compartir estado.</p>
 *
 * <p>El color de relleno se controla via CSS con la clase de estilo que se
 * asigne al nodo (ej. {@code "sidebar-icon"}).</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class Icons {

    private Icons() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Crea un SVGPath a partir de su definicion de ruta.
     *
     * @param content cadena del atributo {@code d} de un path SVG
     * @return nodo SVGPath listo para agregar a la escena
     */
    private static SVGPath of(String content) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.getStyleClass().add("svg-icon");
        return path;
    }

    /** @return icono de llave inglesa (servicios / trabajos). */
    public static SVGPath wrench() {
        return of("M14.7 6.3a4 4 0 0 0-5.4 5.4L3 18v3h3l6.3-6.3a4 4 0 0 0 "
                + "5.4-5.4l-2.8 2.8-2.3-.6-.6-2.3 2.7-2.6z");
    }

    /** @return icono de coche (vehiculos). */
    public static SVGPath car() {
        return of("M5 11l1.5-4.5A2 2 0 0 1 8.4 5h7.2a2 2 0 0 1 1.9 1.5L19 11"
                + " M3 11h18v6H3z M6 17v2 M18 17v2 M6.5 14h.01 M17.5 14h.01");
    }

    /** @return icono de calendario (citas). */
    public static SVGPath calendar() {
        return of("M7 2v3 M17 2v3 M3 8h18 M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 "
                + "1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z");
    }

    /** @return icono de caja/almacen (inventario / repuestos). */
    public static SVGPath inventory() {
        return of("M3 7l9-4 9 4-9 4-9-4z M3 7v10l9 4 9-4V7 M12 11v10");
    }

    /** @return icono de lista de verificacion (mano de obra / detalle). */
    public static SVGPath checklist() {
        return of("M9 5h11 M9 12h11 M9 19h11 M4 5l1 1 2-2 M4 12l1 1 2-2"
                + " M4 19l1 1 2-2");
    }

    /** @return icono de engranaje (refacciones usadas). */
    public static SVGPath gear() {
        return of("M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8z M19 12l2-1-1-3-2 .5"
                + "-1.5-1.5L17 5l-3-1-1 2h-2l-1-2-3 1 .5 2.5L5 9l-2-.5-1 3"
                + " 2 1v2l-2 1 1 3 2-.5L7 19l3 1 1-2h2l1 2 3-1-.5-2.5L19 14z");
    }

    /** @return icono de persona (perfil del mecanico). */
    public static SVGPath user() {
        return of("M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8z M4 21v-1a6 6 0 0 1 "
                + "6-6h4a6 6 0 0 1 6 6v1");
    }

    /** @return icono de lupa (busqueda). */
    public static SVGPath search() {
        return of("M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14z M21 21l-5.2-5.2");
    }

    /** @return icono de recarga (refrescar datos). */
    public static SVGPath refresh() {
        return of("M21 12a9 9 0 1 1-2.6-6.4 M21 3v6h-6");
    }

    /** @return icono de check (confirmar / guardar). */
    public static SVGPath check() {
        return of("M5 13l4 4L19 7");
    }

    /** @return icono de lapiz (editar). */
    public static SVGPath edit() {
        return of("M16 3l5 5L8 21H3v-5L16 3z");
    }

    /** @return icono de mas (agregar nuevo). */
    public static SVGPath plus() {
        return of("M12 5v14 M5 12h14");
    }

    /** @return icono de panel/dashboard. */
    public static SVGPath dashboard() {
        return of("M3 3h8v8H3z M13 3h8v5h-8z M13 10h8v11h-8z M3 13h8v8H3z");
    }

    /** @return icono de logout (cerrar sesion). */
    public static SVGPath logout() {
        return of("M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4 M16 17l5-5-5-5"
                + " M21 12H9");
    }
}
