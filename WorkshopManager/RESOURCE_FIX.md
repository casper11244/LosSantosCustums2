# Corrección de Recursos CSS - WorkshopManager

## Problema Resuelto
La aplicación no encontraba los archivos CSS (estilos) porque:
1. Los archivos CSS no existían en `src/main/resources`
2. Maven no estaba copiando los recursos a `target/classes`
3. El código de `ThemeManager.java` no manejaba bien el caso cuando los recursos no se encontraban

## Cambios Realizados

### 1. Creación de Archivos CSS
Se crearon los siguientes archivos:

**`src/main/resources/com/lossantos/workshopmanager/styles/`**
- `base.css` - Estilos base comunes a todos los temas

**`src/main/resources/com/lossantos/workshopmanager/styles/themes/`**
- `theme-nocturno.css` - Tema oscuro con morado neon
- `theme-blanco.css` - Tema claro para el día
- `theme-midnight.css` - Morado profundo intenso
- `theme-chrome.css` - Gris cromado metálico
- `theme-sunset.css` - Naranjas y ámbar del atardecer
- `theme-emerald.css` - Verde dinero estilo GTA
- `theme-bloodred.css` - Rojo agresivo de alto contraste

### 2. Actualización de ThemeManager.java
Se mejoró el método `applyTo()` para:
- Buscar recursos usando múltiples métodos de ClassLoader
- Validar que los recursos existan antes de usarlos
- Mostrar mensajes de error informativos si faltan recursos
- Evitar excepciones silenciosas con `Objects.requireNonNull()`

## Cómo Ejecutar la Aplicación

### Opción 1: Desde la Línea de Comandos (Recomendado)
```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager
mvn clean compile
mvn javafx:run
```

### Opción 2: Desde IntelliJ IDEA
1. Click en **Build** → **Clean Project**
2. Click en **Build** → **Build Project**
3. Click en **Run** → **Run 'Launcher'** (o presiona Shift+F10)

### Opción 3: Ejecutar Directamente con Java
```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager
mvn clean compile
java -m com.lossantos.workshopmanager/com.lossantos.workshopmanager.app.Launcher
```

## Verificación

Si todo está funcionando correctamente:
- ✅ La aplicación inicia sin errores `NullPointerException`
- ✅ No ves mensajes de error sobre CSS faltantes
- ✅ Los estilos se aplican correctamente a la interfaz
- ✅ Puedes cambiar entre temas en la pantalla de Configuración

## Nota Importante
Si después de hacer cambios en los archivos CSS en IDEA sigues viendo errores:
1. Ejecuta `mvn clean compile` desde la terminal
2. O haz **Build → Rebuild Project** en IDEA
3. Luego ejecuta la aplicación de nuevo

Esto asegura que Maven copie los nuevos recursos a `target/classes`.

