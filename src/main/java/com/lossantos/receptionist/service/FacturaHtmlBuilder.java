package com.lossantos.receptionist.service;

import com.lossantos.receptionist.model.Models;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.Locale;

/**
 * Genera HTML autocontenido (sin CDN) para vista previa, PDF e impresion.
 */
public final class FacturaHtmlBuilder {

    private static final String EMBEDDED_CSS = """
            * { box-sizing: border-box; margin: 0; padding: 0; }
            body {
                font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
                background: #f3f4f6; color: #111; padding: 16px;
            }
            .page {
                max-width: 210mm; margin: 0 auto; background: #fff;
                border-radius: 12px; overflow: hidden;
                box-shadow: 0 8px 32px rgba(0,0,0,.12);
            }
            .header {
                background: #2a1f4a; color: #fff; padding: 24px 28px;
                border-bottom: 4px solid #c0c0c0;
            }
            .header-row {
                display: flex; flex-wrap: wrap; align-items: center;
                justify-content: space-between; gap: 16px;
            }
            .brand { display: flex; align-items: center; gap: 16px; }
            .brand img { height: 96px; width: auto; object-fit: contain; }
            .brand h1 { font-size: 1.75rem; font-weight: 700; letter-spacing: -.02em; }
            .brand p { font-size: .8rem; color: #d1d5db; margin-top: 4px; }
            .header-meta { text-align: right; }
            .header-meta .num { font-size: 1.1rem; font-weight: 600; }
            .header-meta p { font-size: .8rem; color: #d1d5db; margin-top: 2px; }
            .divider { height: 2px; margin-top: 14px;
                background: linear-gradient(90deg,#c0c0c0,#fff,#c0c0c0); }
            .body { padding: 24px 28px; }
            .grid-2 {
                display: grid; grid-template-columns: 1fr 1fr; gap: 20px;
                margin-bottom: 28px;
            }
            @media (max-width: 640px) { .grid-2 { grid-template-columns: 1fr; } }
            .card {
                background: #f9fafb; border: 1px solid #e5e7eb;
                border-radius: 10px; padding: 16px;
            }
            .card h2 {
                font-size: .65rem; text-transform: uppercase; letter-spacing: .12em;
                color: #2a1f4a; font-weight: 600; margin-bottom: 10px;
            }
            .card .name { font-size: 1.05rem; font-weight: 600; }
            .card p { font-size: .85rem; color: #4b5563; margin-top: 4px; }
            .section-title {
                font-size: 1rem; font-weight: 700; color: #2a1f4a;
                margin-bottom: 10px;
            }
            table { width: 100%; border-collapse: collapse; font-size: .85rem; margin-bottom: 28px; }
            th, td { padding: 10px 8px; text-align: left; border-bottom: 1px solid #e5e7eb; }
            th { border-bottom: 2px solid #c0c0c0; font-weight: 600; }
            td.num, th.num { text-align: right; }
            tfoot td { font-weight: 600; border-top: 2px solid #c0c0c0; border-bottom: none; }
            .summary {
                background: #f9fafb; border: 2px solid #c0c0c0;
                border-radius: 10px; padding: 20px 24px; margin-bottom: 24px;
            }
            .summary-row {
                display: flex; justify-content: space-between;
                font-size: .85rem; margin-bottom: 8px;
            }
            .summary-row.total {
                font-size: 1rem; font-weight: 700;
                border-top: 2px solid #2a1f4a; padding-top: 10px; margin-top: 6px;
            }
            .summary-row.saldo {
                font-weight: 700; border-top: 1px dashed #9ca3af; padding-top: 8px;
            }
            .summary-row .green { color: #15803d; font-weight: 600; }
            .summary-row .red { color: #dc2626; font-weight: 600; }
            .note { font-size: .65rem; color: #9ca3af; text-align: right; margin-top: 6px; }
            .footer {
                text-align: center; font-size: .75rem; color: #6b7280;
                border-top: 1px solid #e5e7eb; padding: 16px 20px 20px;
            }
            .footer .taller { font-weight: 600; color: #2a1f4a; font-size: .85rem; }
            .no-print { margin-top: 12px; }
            .btn {
                display: inline-block; margin: 4px; padding: 10px 20px;
                border: none; border-radius: 999px; font-size: .85rem;
                font-weight: 500; cursor: pointer; color: #fff;
            }
            .btn-primary { background: #2a1f4a; }
            .btn-secondary { background: #5b21b6; }
            @media print {
                body { background: #fff; padding: 0; }
                .page { box-shadow: none; border-radius: 0; max-width: none; }
                .header { background: #fff !important; color: #000 !important;
                    border-color: #999; }
                .header, .brand p, .header-meta p { color: #000 !important; }
                .no-print { display: none !important; }
                @page { size: A4; margin: 15mm; }
            }
            """;

    private static final String LOGO_FALLBACK =
            "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='112' "
                    + "height='112' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' "
                    + "fill='%23c0c0c0' rx='12'/%3E%3Ctext x='50' y='55' font-size='18' "
                    + "fill='%232a1f4a' text-anchor='middle' font-family='sans-serif' "
                    + "font-weight='bold'%3ELSC%3C/text%3E%3C/svg%3E";

    private static final String[] LOGO_CLASSPATH = {
            "/com/lossantos/receptionist/images/logo.png",
            "/com/lossantos/receptionist/logo/logo.png",
            "/com/lossantos/receptionist/images/logo.jpg",
            "/com/lossantos/receptionist/logo/logo.jpg"
    };

    private FacturaHtmlBuilder() { }

    public static String logoDataUri() {
        for (String path : LOGO_CLASSPATH) {
            String uri = loadImageDataUri(path);
            if (uri != null) {
                return uri;
            }
        }
        return LOGO_FALLBACK;
    }

    private static String loadImageDataUri(String classpath) {
        try (InputStream in = FacturaHtmlBuilder.class.getResourceAsStream(classpath)) {
            if (in == null) {
                return null;
            }
            byte[] bytes = in.readAllBytes();
            if (bytes.length == 0) {
                return null;
            }
            String mime = classpath.endsWith(".jpg") || classpath.endsWith(".jpeg")
                    ? "image/jpeg" : "image/png";
            return "data:" + mime + ";base64,"
                    + Base64.getEncoder().encodeToString(bytes);
        } catch (Exception ex) {
            return null;
        }
    }

    public static String build(Models.DetalleFacturaCompleta d) {
        double totalRep = d.detallesRepuesto().stream()
                .mapToDouble(Models.FacturaLineaRepuesto::subtotalCalculado)
                .sum();
        double totalServ = d.detallesServicio().stream()
                .mapToDouble(Models.FacturaLineaServicio::subtotalCalculado)
                .sum();
        double totalFactura = totalRep + totalServ;
        double pago = d.pago().monto();
        double saldo = Math.max(0, totalFactura - pago);
        boolean pagoParcial = totalFactura > 0 && pago < totalFactura;

        String fechaEmision = formatFecha(d.pago().fecha());
        String fechaCorta = fechaEmision.contains(" ")
                ? fechaEmision.substring(0, fechaEmision.indexOf(' '))
                : fechaEmision;

        return """
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Factura #%d - Los Santos Customs MTY</title>
<style>%s</style>
</head>
<body>
<div class="page">
<header class="header">
<div class="header-row">
<div class="brand">
<img src="%s" alt="Los Santos Customs">
<div>
<h1>Los Santos Customs</h1>
<p>MTY • Taller de Alto Rendimiento</p>
</div>
</div>
<div class="header-meta">
<p class="num">FACTURA #%d</p>
<p>RFC: %s</p>
<p>%s</p>
</div>
</div>
<div class="divider"></div>
</header>
<div class="body">
<div class="grid-2">
<div class="card">
<h2>Cliente</h2>
<p class="name">%s</p>
<p>RFC: %s</p>
<p>%s</p>
<p>%s</p>
</div>
<div class="card">
<h2>Información del Pago</h2>
<p><strong>ID Pago:</strong> %d</p>
<p><strong>Fecha:</strong> %s</p>
<p><strong>Monto pagado:</strong> %s MXN</p>
<p style="font-style:italic;color:#6b7280">* Pago registrado contra factura</p>
</div>
</div>
<div class="section-title">Repuestos</div>
<table>
<thead><tr>
<th>Cant.</th><th>Descripción</th>
<th class="num">Precio Unit.</th><th class="num">Subtotal</th>
</tr></thead>
<tbody>%s</tbody>
<tfoot><tr>
<td colspan="3" class="num">Total Repuestos</td>
<td class="num">%s</td>
</tr></tfoot>
</table>
<div class="section-title">Servicios</div>
<table>
<thead><tr>
<th>Cant.</th><th>Concepto</th>
<th class="num">Precio Unit.</th><th class="num">Subtotal</th>
</tr></thead>
<tbody>%s</tbody>
<tfoot><tr>
<td colspan="3" class="num">Total Servicios</td>
<td class="num">%s</td>
</tr></tfoot>
</table>
<div class="summary">
<div class="summary-row"><span>Factura #%d</span><span></span></div>
<div class="summary-row"><span>Fecha de emisión</span><span>%s</span></div>
<div class="summary-row"><span>Subtotal Repuestos</span><span>%s</span></div>
<div class="summary-row"><span>Subtotal Servicios</span><span>%s</span></div>
<div class="summary-row total"><span>Total Factura</span><span>%s</span></div>
<div class="summary-row"><span>Pago realizado</span><span class="green">%s</span></div>
<div class="summary-row saldo"><span>Saldo pendiente</span><span class="red">%s</span></div>
%s
</div>
</div>
<footer class="footer">
<p class="taller">%s</p>
<p>RFC: %s | Gracias por su preferencia</p>
<p style="margin-top:6px">Esta factura es un documento oficial. Conservar para cualquier aclaración.</p>
<div class="no-print">
<button class="btn btn-primary" onclick="if(window.javaBridge){window.javaBridge.imprimir();}">Imprimir</button>
<button class="btn btn-secondary" onclick="if(window.javaBridge){window.javaBridge.pdf();}">Guardar PDF</button>
</div>
</footer>
</div>
</body>
</html>
""".formatted(
                d.idFacturacion(),
                EMBEDDED_CSS,
                logoDataUri(),
                d.idFacturacion(),
                esc(d.taller().rfc()),
                esc(d.taller().nombre()),
                esc(d.cliente().nombreCompleto()),
                esc(d.cliente().rfc()),
                esc(d.cliente().correo()),
                esc(d.cliente().telefono()),
                d.pago().idPago(),
                esc(fechaEmision),
                money(pago),
                filasRepuesto(d),
                money(totalRep),
                filasServicio(d),
                money(totalServ),
                d.idFacturacion(),
                esc(fechaCorta),
                money(totalRep),
                money(totalServ),
                money(totalFactura),
                money(pago),
                money(saldo),
                pagoParcial
                        ? "<p class=\"note\">* Pago parcial registrado</p>"
                        : "",
                esc(d.taller().nombre()),
                esc(d.taller().rfc()));
    }

    private static String filasRepuesto(Models.DetalleFacturaCompleta d) {
        if (d.detallesRepuesto().isEmpty()) {
            return rowEmpty("Sin repuestos en esta factura");
        }
        StringBuilder sb = new StringBuilder();
        for (Models.FacturaLineaRepuesto r : d.detallesRepuesto()) {
            sb.append("<tr><td>").append(r.cantidad()).append("</td>")
                    .append("<td>").append(esc(r.nombre())).append("</td>")
                    .append("<td class=\"num\">").append(money(r.precioUnitario())).append("</td>")
                    .append("<td class=\"num\">").append(money(r.subtotalCalculado())).append("</td></tr>");
        }
        return sb.toString();
    }

    private static String filasServicio(Models.DetalleFacturaCompleta d) {
        if (d.detallesServicio().isEmpty()) {
            return rowEmpty("Sin servicios en esta factura");
        }
        StringBuilder sb = new StringBuilder();
        for (Models.FacturaLineaServicio s : d.detallesServicio()) {
            sb.append("<tr><td>").append(s.cantidad()).append("</td>")
                    .append("<td>").append(esc(s.concepto())).append("</td>")
                    .append("<td class=\"num\">").append(money(s.precioUnitario())).append("</td>")
                    .append("<td class=\"num\">").append(money(s.subtotalCalculado())).append("</td></tr>");
        }
        return sb.toString();
    }

    private static String rowEmpty(String texto) {
        return "<tr><td colspan=\"4\" style=\"text-align:center;color:#6b7280;padding:12px\">"
                + esc(texto) + "</td></tr>";
    }

    private static String money(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    private static String formatFecha(String iso) {
        if (iso == null || iso.isBlank()) return "";
        String normalized = iso.trim().replace("Z", "");
        try {
            if (normalized.length() > 10) {
                return LocalDateTime.parse(normalized)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            }
            return LocalDateTime.parse(normalized + "T00:00:00")
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException ex) {
            return iso;
        }
    }

    private static String esc(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
