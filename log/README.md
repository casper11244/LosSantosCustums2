# 🔐 log — Interfaz de Login · Los Santos Customs

Proyecto **independiente** que contiene **únicamente la interfaz de inicio
de sesión** del personal del taller (recepcionista, jefe de taller, almacén
y mecánicos). Temática GTA VI. Hecho en **JavaFX**.

Recrea el login web de referencia, incluido el efecto del **borde con
degradado cónico giratorio**.

---

## ▶️ Cómo ejecutar

```bash
cd log
mvn clean javafx:run
```

Requisitos: **JDK 17+** y **Maven**. Las dependencias (JavaFX 21, Jackson)
se descargan solas.

Para generar un ejecutable único:

```bash
mvn clean package
java -jar target/log-1.0.0.jar
```

---

## 🎬 Qué hace

1. **Pantalla de login** con la estética GTA VI: tarjeta de cristal,
   borde cónico de color que gira, halo que late, fondo synthwave.
2. Al autenticarse contra la API, **no conecta a otras interfaces**
   (eso lo harás tú). En su lugar muestra una pantalla de confirmación:
   por ejemplo, si el rol es almacén → **"Abriste interfaz Almacén"**.
3. Desde ahí se puede **Cerrar sesión** para volver al login.

> El fondo es **siempre oscuro**. Así el texto claro nunca pierde
> contraste — corrige el problema de las letras negras que se perdían.

---

## 🔌 Dónde conectar tus interfaces

En `app/LoginApp.java`, el método `showWelcome(sesion)` es el punto de
enganche. Reemplaza la `WelcomeView` por tu panel real según el rol:

```java
private void showWelcome(AuthService.Sesion sesion) {
    switch (sesion.rolLegible()) {
        case "Almacen"        -> /* abrir tu interfaz de Almacén */;
        case "Recepcionista"  -> /* abrir tu interfaz de Recepción */;
        case "Jefe de Taller" -> /* abrir tu interfaz de Jefe */;
        case "Mecanico"       -> /* abrir tu interfaz de Mecánicos */;
        ...
    }
}
```

El objeto `AuthService.Sesion` te da `idAutenticacion`, `email` e `idRol`.

---

## ⚙️ Panel de Ajustes  (engrane arriba a la derecha)

### Conexión al servidor
La IP **no es localhost** y cambia. Solo escribes `IP:PUERTO` y el sistema
arma la URL: `http://{IP}:{PUERTO}/api/autenticacion/login`. También
configuras el esquema y las credenciales Basic Auth. Todo se guarda con
`java.util.prefs` (sobrevive al cierre de la app).

### Apariencia — 8 paletas de acento
Cambian el degradado del borde animado, el título y los botones:
Vice Night · Sunset Boulevard · Miami Heat · Chrome Steel · Emerald Cash ·
Blood Neon · Deep Purple · Aurora.

### Efectos visuales
Resplandor (glow) · velocidad del borde animado · desenfoque del cristal ·
borde animado on/off · partículas flotantes on/off · rejilla de
perspectiva on/off. Todo se aplica **en vivo**.

---

## 🎨 El efecto del borde animado

El CSS de referencia usa `conic-gradient` + rotación. JavaFX no tiene
gradientes cónicos, así que en `view/components/ConicGlowBorder.java` se
recrea: un `Canvas` dibuja el degradado en 240 sectores triangulares
interpolando los 4 colores de la paleta, y un `AnimationTimer` rota el
ángulo cada frame. Un segundo `Canvas` difuminado produce el halo.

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
