package com.lossantos.login.app;

import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.service.AuthService;
import com.lossantos.login.service.DesktopAppLauncher;
import com.lossantos.login.service.EmpleadoLookup;
import com.lossantos.login.service.UserRole;
import com.lossantos.login.session.LoginSessionSnapshot;
import com.lossantos.login.session.SessionFileStore;
import com.lossantos.login.util.Animations;
import com.lossantos.login.util.WindowSizing;
import com.lossantos.login.view.ClientePortalView;
import com.lossantos.login.view.LaunchingView;
import com.lossantos.login.view.LoginView;
import com.lossantos.login.view.WelcomeView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Punto de entrada JavaFX - Interfaz de Login de Los Santos Customs.
 *
 * Tras autenticarse contra {@code POST /api/autenticacion/login}, enruta segun
 * {@code idRol} de la respuesta:
 * <ul>
 *   <li>{@code mecanico} -> Mechanic</li>
 *   <li>{@code admin} / {@code administrador} -> WorkshopManager (jefe de taller)</li>
 *   <li>{@code recepcionista} -> Receptionist</li>
 *   <li>{@code almacen} -> Warehouse</li>
 *   <li>{@code cliente} -> pantalla de portal web simulado</li>
 * </ul>
 */
public class LoginApp extends Application {

    private static final String APP_TITLE = "Los Santos Customs - Acceso";

    private Scene scene;
    private StackPane sceneRoot;

    @Override
    public void start(Stage stage) {
        sceneRoot = new StackPane();
        // Tamano de la escena adaptable: parte del diseno 1320x820 y se
        // reduce solo si la pantalla es mas pequena (ver WindowSizing).
        scene = new Scene(sceneRoot,
                WindowSizing.initialWidth(), WindowSizing.initialHeight());

        cargarHojaDeEstilos();
        showLogin();

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        // Aplica tamano inicial, minimos seguros y centrado segun la pantalla.
        WindowSizing.apply(stage);
        stage.show();
    }

    private void cargarHojaDeEstilos() {
        String ruta = "/com/lossantos/login/styles/login.css";
        java.net.URL css = LoginApp.class.getResource(ruta);
        if (css == null) {
            css = Thread.currentThread().getContextClassLoader()
                    .getResource("com/lossantos/login/styles/login.css");
        }
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Advertencia: no se encontro login.css.");
        }
    }

    private void showLogin() {
        LoginView login = new LoginView();
        login.setOnBack(Platform::exit);
        login.setOnLoginSuccess(sesion -> {
            login.dispose();
            onLoginSuccess(sesion);
        });
        sceneRoot.getChildren().setAll(login.getRoot());
    }

    private void onLoginSuccess(AuthService.Sesion sesion) {
        UserRole role = sesion.rol();

        if (role == UserRole.CLIENTE) {
            showClientePortal(sesion);
            return;
        }
        if (role == UserRole.DESCONOCIDO) {
            showUnknownRole(sesion);
            return;
        }
        launchDesktopApp(role, sesion);
    }

    private void showClientePortal(AuthService.Sesion sesion) {
        ClientePortalView portal = new ClientePortalView(sesion);
        portal.setOnBack(this::showLogin);
        StackPane wrap = new StackPane(portal.getRoot());
        sceneRoot.getChildren().setAll(wrap);
        Animations.fadeIn(wrap, 320);
    }

    private void launchDesktopApp(UserRole role, AuthService.Sesion sesion) {
        LaunchingView launching = new LaunchingView(role);
        sceneRoot.getChildren().setAll(launching.getRoot());
        Animations.fadeIn(launching.getRoot(), 220);
        launching.setStatus("Cargando datos del empleado...");

        Task<DesktopAppLauncher.LaunchResult> task = new Task<>() {
            @Override
            protected DesktopAppLauncher.LaunchResult call() throws Exception {
                var empleado = EmpleadoLookup.buscarPorAutenticacion(
                        sesion.idAutenticacion());
                LoginSessionSnapshot snapshot = LoginSessionSnapshot.from(
                        sesion, empleado, LoginConfig.getInstance());
                java.nio.file.Path sessionFile = SessionFileStore.write(snapshot);
                launching.setStatus("Abriendo interfaz...");
                return DesktopAppLauncher.launch(role, sessionFile);
            }
        };

        task.setOnSucceeded(e -> {
            DesktopAppLauncher.LaunchResult res = task.getValue();
            if (res.ok()) {
                Platform.exit();
            } else {
                showLaunchFailure(launching, res.message());
            }
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            String msg = ex != null ? ex.getMessage() : "Error desconocido";
            showLaunchFailure(launching, msg);
        });

        Thread t = new Thread(task, "app-launch-" + role.name());
        t.setDaemon(true);
        t.start();
    }

    private void showLaunchFailure(LaunchingView launching, String message) {
        launching.showFailure(message, this::showLogin);
    }

    /** Rol no reconocido: se mantiene la vista informativa anterior. */
    private void showUnknownRole(AuthService.Sesion sesion) {
        WelcomeView welcome = new WelcomeView(sesion);
        welcome.setOnLogout(this::showLogin);
        StackPane wrap = new StackPane(welcome.getRoot());
        sceneRoot.getChildren().setAll(wrap);
        Animations.fadeIn(wrap, 320);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
