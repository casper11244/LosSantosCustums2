# 🔐 log — Interfaz de Login · Los Santos Customs

Proyecto **independiente** con **únicamente la interfaz de inicio de sesión**
del personal del taller (recepcionista, jefe de taller, almacén, mecánicos).
Hecho en **JavaFX**.

---

## ▶️ Cómo ejecutar

```bash
cd log
mvn clean javafx:run
```

Requisitos: **JDK 17+** y **Maven**.

---

## 🎨 Diseño — punto medio con la interfaz de trabajadores

Esta versión está afinada para **no chocar** con la interfaz de los
trabajadores. Es la *antesala* de esa app, no una aplicación distinta:

- **Fondo negro real** (`#000000`) con un resplandor radial muy tenue
  detrás de la tarjeta — da profundidad sin estridencia.
- **Tarjetas, bordes y superficies idénticos** a la interfaz de trabajadores
  (mismos tonos violáceos `#1c1630` / `#2e2647`, mismos radios).
- **Acento morado del sistema** por defecto (paleta "Taller Nocturno"),
  el mismo violeta de la interfaz de trabajadores.
- **Efectos sobrios**: el borde animado es fino, el halo tenue, las
  partículas pocas y discretas, y la rejilla viene **apagada por defecto**.

Todo se sigue pudiendo subir de intensidad desde Ajustes si se quiere más
espectáculo — pero de fábrica es elegante y coherente.

---

## 🔌 Dónde conectar tus interfaces

En `app/LoginApp.java`, el método `showWelcome(sesion)` es el punto de
enganche. Al loguearse, muestra una pantalla placeholder
("Abriste interfaz Almacén" según el rol). Reemplázala por tu panel real:

```java
private void showWelcome(AuthService.Sesion sesion) {
    switch (sesion.rolLegible()) {
        case "Almacen"        -> /* tu interfaz de Almacén */;
        case "Recepcionista"  -> /* tu interfaz de Recepción */;
        case "Jefe de Taller" -> /* tu interfaz de Jefe */;
        case "Mecanico"       -> /* tu interfaz de Mecánicos */;
    }
}
```

`AuthService.Sesion` te da `idAutenticacion`, `email` e `idRol`.

---

## ⚙️ Panel de Ajustes  (engrane arriba a la derecha)

- **Conexión**: IP:PUERTO del servidor (no es localhost, cambia). El sistema
  arma la URL solo. También credenciales Basic Auth. Se persiste.
- **Apariencia**: 8 paletas de acento. La de fábrica, "Taller Nocturno",
  combina con la interfaz de trabajadores.
- **Efectos**: glow, velocidad del borde, blur, borde animado, partículas
  y rejilla — todo on/off y graduable, aplicado en vivo.

---

## 🎬 El efecto del borde

JavaFX no tiene `conic-gradient`, así que en `ConicGlowBorder.java` se
recrea: un `Canvas` dibuja el degradado en sectores y un `AnimationTimer`
lo rota. En esta versión el marco es fino y el halo tenue, para un acabado
premium y discreto.

---

## 📂 Estructura

```
log/
├─ pom.xml
└─ src/main/
   ├─ java/
   │  ├─ module-info.java
   │  └─ com/lossantos/login/
   │     ├─ app/        LoginApp, Launcher
   │     ├─ config/     AccentPalette, LoginConfig
   │     ├─ service/    AuthService
   │     ├─ util/        Animations
   │     └─ view/        LoginView, LoginSettingsPanel, WelcomeView
   │        └─ components/  ConicGlowBorder, AnimatedBackground
   └─ resources/com/lossantos/login/styles/
      └─ login.css
```
