package com.lossantos.receptionist.service;

import com.lossantos.receptionist.view.components.Notifier;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import netscape.javascript.JSObject;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

/**
 * Impresion y PDF de facturas: en Linux genera PDF con Chrome/Chromium/Brave
 * y abre el dialogo de impresion del sistema (Evince). En Windows usa JavaFX
 * y, si falla, el mismo flujo por PDF.
 */
public final class FacturaPrintSupport {

    private static final String[] PDF_BROWSERS = {
            "/usr/bin/google-chrome-stable",
            "/usr/bin/google-chrome",
            "/usr/bin/chromium-browser",
            "/snap/bin/chromium",
            "/snap/bin/brave",
            "google-chrome-stable",
            "google-chrome",
            "chromium-browser",
            "chromium",
            "brave-browser",
            "brave"
    };

    private FacturaPrintSupport() { }

    public static final class JsPrintBridge {
        private final Runnable onPrint;
        private final Runnable onPdf;

        public JsPrintBridge(Runnable onPrint, Runnable onPdf) {
            this.onPrint = onPrint;
            this.onPdf = onPdf;
        }

        @SuppressWarnings("unused")
        public void imprimir() {
            if (onPrint != null) {
                onPrint.run();
            }
        }

        @SuppressWarnings("unused")
        public void pdf() {
            if (onPdf != null) {
                onPdf.run();
            }
        }
    }

    public static void bindPrintBridge(
            WebView webView, Runnable onPrint, Runnable onPdf, Runnable onReady) {
        var engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state != Worker.State.SUCCEEDED) {
                return;
            }
            try {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaBridge", new JsPrintBridge(onPrint, onPdf));
            } catch (Exception ex) {
                System.err.println("[FacturaPrint] Puente JS: " + ex.getMessage());
            }
            if (onReady != null) {
                onReady.run();
            }
        });
    }

    /**
     * Imprime la factura. En Linux siempre pasa por PDF + dialogo del sistema.
     */
    public static void imprimir(WebView webView, Window owner, String html) {
        imprimir(webView, owner, html, null);
    }

    public static void imprimir(WebView webView, Window owner, String html, Runnable onFinished) {
        if (!isLinux() && tryJavaFxPrint(webView, owner)) {
            if (onFinished != null) {
                Platform.runLater(onFinished);
            }
            return;
        }
        Notifier.info("Preparando impresion", "Generando PDF, espere un momento…");
        ejecutarEnFondo(() -> imprimirViaPdf(html, owner), onFinished);
    }

    public static void guardarPdf(String html, Window owner, int idFacturacion) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar factura como PDF");
        chooser.setInitialFileName("factura-" + idFacturacion + ".pdf");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF (*.pdf)", "*.pdf"));
        var destino = chooser.showSaveDialog(owner);
        if (destino == null) {
            return;
        }

        String path = destino.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".pdf")) {
            path += ".pdf";
        }
        final String destinoFinal = path;

        ejecutarEnFondo(() -> {
            Path generado = generarPdfDesdeHtml(html);
            Files.copy(generado, Path.of(destinoFinal), StandardCopyOption.REPLACE_EXISTING);
            Files.deleteIfExists(generado);
            notificar(() -> {
                Notifier.success("PDF guardado correctamente.");
                abrirPdf(Path.of(destinoFinal));
            });
        }, null);
    }

    private static void imprimirViaPdf(String html, Window owner) throws Exception {
        Path pdf = generarPdfDesdeHtml(html);
        boolean enviado = abrirDialogoImpresion(pdf);
        if (enviado) {
            notificar(() -> Notifier.success(
                    "Se abrio el dialogo de impresion. Elija impresora y confirme."));
        } else {
            notificar(() -> {
                Notifier.info("Impresion",
                        "Se abrio el PDF. Use Archivo → Imprimir o Ctrl+P.");
                abrirPdf(pdf);
            });
        }
    }

    private static boolean tryJavaFxPrint(WebView webView, Window owner) {
        if (webView == null
                || webView.getEngine().getLoadWorker().getState() != Worker.State.SUCCEEDED) {
            return false;
        }
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            return false;
        }
        Printer printer = job.getPrinter();
        PageLayout layout = printer.createPageLayout(
                Paper.A4, PageOrientation.PORTRAIT, 12, 12, 12, 12);
        job.getJobSettings().setPageLayout(layout);
        if (!job.showPrintDialog(owner)) {
            job.endJob();
            return true;
        }
        try {
            webView.getEngine().print(job);
            job.endJob();
            Notifier.success("Enviado a la impresora.");
            return true;
        } catch (Exception ex) {
            job.endJob();
            System.err.println("[FacturaPrint] JavaFX print: " + ex.getMessage());
            return false;
        }
    }

    private static Path generarPdfDesdeHtml(String html) throws Exception {
        Path htmlFile = Files.createTempFile("factura-lsc-", ".html");
        Files.writeString(htmlFile, html);

        Path pdfFile = Files.createTempFile("factura-lsc-", ".pdf");
        String browser = findPdfBrowser();
        if (browser == null) {
            Files.deleteIfExists(htmlFile);
            throw new IOException(
                    "No se encontro Chrome, Chromium ni Brave. "
                            + "Instale: sudo apt install google-chrome-stable");
        }

        String pdfAbs = pdfFile.toAbsolutePath().toString();
        String htmlUri = htmlFile.toUri().toString();

        ProcessBuilder pb = new ProcessBuilder(
                browser,
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--run-all-compositor-stages-before-draw",
                "--print-to-pdf=" + pdfAbs,
                htmlUri
        );
        pb.redirectErrorStream(true);
        Process proc = pb.start();
        boolean ok = proc.waitFor(60, TimeUnit.SECONDS);
        Files.deleteIfExists(htmlFile);

        if (!ok || proc.exitValue() != 0) {
            throw new IOException("El navegador no pudo generar el PDF (codigo "
                    + (ok ? proc.exitValue() : "timeout") + ").");
        }
        if (!Files.exists(pdfFile) || Files.size(pdfFile) < 500) {
            throw new IOException("El archivo PDF generado esta vacio o corrupto.");
        }
        return pdfFile;
    }

    /**
     * Abre dialogo de impresion nativo en Linux (Evince) o envia a CUPS.
     */
    private static boolean abrirDialogoImpresion(Path pdf) {
        String path = pdf.toAbsolutePath().toString();
        try {
            if (commandExists("evince")) {
                new ProcessBuilder("evince", "-p", path).start();
                return true;
            }
            if (commandExists("gtklp")) {
                new ProcessBuilder("gtklp", path).start();
                return true;
            }
            if (commandExists("okular")) {
                new ProcessBuilder("okular", "-p", path).start();
                return true;
            }
            if (commandExists("lp")) {
                Process p = new ProcessBuilder("lp", path).start();
                if (p.waitFor(30, TimeUnit.SECONDS) && p.exitValue() == 0) {
                    return true;
                }
            }
        } catch (Exception ex) {
            System.err.println("[FacturaPrint] Dialogo impresion: " + ex.getMessage());
        }
        return false;
    }

    private static void abrirPdf(Path pdf) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdf.toFile());
                return;
            }
        } catch (Exception ignored) {
            // xdg-open abajo
        }
        try {
            new ProcessBuilder("xdg-open", pdf.toAbsolutePath().toString()).start();
        } catch (Exception ex) {
            Notifier.error("No se pudo abrir el PDF: " + ex.getMessage());
        }
    }

    private static String findPdfBrowser() {
        for (String bin : PDF_BROWSERS) {
            if (bin.startsWith("/") && Files.isExecutable(Path.of(bin))) {
                return bin;
            }
            if (!bin.startsWith("/") && commandExists(bin)) {
                return bin;
            }
        }
        return null;
    }

    private static boolean commandExists(String command) {
        try {
            if (command.startsWith("/")) {
                return Files.isExecutable(Path.of(command));
            }
            Process p = new ProcessBuilder("which", command).start();
            return p.waitFor(3, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (Exception ex) {
            return false;
        }
    }

    private static boolean isLinux() {
        String os = System.getProperty("os.name", "").toLowerCase();
        return os.contains("linux") || os.contains("nix");
    }

    private static void ejecutarEnFondo(ThrowingRunnable task, Runnable onFinished) {
        Thread t = new Thread(() -> {
            try {
                task.run();
            } catch (Exception ex) {
                System.err.println("[FacturaPrint] " + ex.getMessage());
                notificar(() -> Notifier.error(
                        "No se pudo completar: " + ex.getMessage()));
            } finally {
                if (onFinished != null) {
                    Platform.runLater(onFinished);
                }
            }
        }, "factura-print");
        t.setDaemon(true);
        t.start();
    }

    private static void notificar(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
