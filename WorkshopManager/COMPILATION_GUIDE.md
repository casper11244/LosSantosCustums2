# 🚀 Compilación y Ejecución - WorkshopManager CRUD

## 📋 Requisitos Previos

- **Maven 3.8.9+** instalado
- **Java JDK 17+** instalado
- **JavaFX SDK 21.0.2** (se descarga automáticamente con Maven)
- **Backend (API)** ejecutándose en `http://192.168.191.15:8080/api/`

---

## ⚙️ Compilación

### Opción 1: Compilar y Ejecutar Directamente

```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager

# Limpiar compilación anterior y compilar
mvn clean compile
```

### Opción 2: Empaquetar como JAR

```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager

# Crear JAR con todas las dependencias (fat-jar)
mvn clean package

# El JAR se genera en: target/workshop-manager-1.0.0.jar
```

---

## ▶️ Ejecución

### Opción 1: Desde Maven (Desarrollo)

```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager

# Ejecutar directamente con el plugin javafx-maven-plugin
mvn javafx:run
```

### Opción 2: Desde JAR (Producción)

```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager

java -jar target/workshop-manager-1.0.0.jar
```

### Opción 3: Desde IDE (IntelliJ IDEA)

1. Abre el proyecto en IntelliJ
2. Dirígete a `src/main/java/com/lossantos/workshopmanager/app/Launcher.java`
3. Haz clic derecho → "Run 'Launcher.main()'"
4. O presiona `Shift + F10`

---

## 🔌 Configuración de Conexión a API

La primera vez que ejecutes la app:

1. Haz clic en el botón **Ajustes** (engranaje) en la esquina inferior izquierda
2. Ingresa la dirección del servidor: `192.168.191.15:8080`
3. Usuario: `admin`
4. Contraseña: `tese2026`
5. Haz clic en "Guardar" o "Aplicar"

Los datos se guardan localmente y se usan en futuras ejecuciones.

---

## ✨ Nuevas Funcionalidades CRUD

Después de compilar exitosamente, podrás:

### Clientes
- ✅ Hacer clic en "Nuevo registro" para crear cliente
- ✅ Hacer clic en "Editar" en la tabla para modificar
- ✅ Hacer clic en "Eliminar" para remover

### Vehículos
- ✅ Crear nuevo vehículo
- ✅ Editar vehículo existente
- ✅ Eliminar vehículo

### Repuestos
- ✅ Agregar nuevo repuesto al inventario
- ✅ Editar precio, stock, etc.
- ✅ Eliminar repuesto

### Proveedores
- ✅ Crear nuevo proveedor
- ✅ Editar datos de contacto
- ✅ Eliminar proveedor

---

## 📊 Estructura de Compilados

```
target/
├── classes/                    # Archivos .class compilados
├── generated-sources/          # Generados por Maven
├── maven-status/               # Estado de compilación
├── workshop-manager-1.0.0.jar  # JAR empaquetado (fat-jar)
└── ...
```

---

## 🐛 Resolución de Problemas

### Error: "Cannot find symbol"
```
Solución:
mvn clean compile -DskipTests
```

### Error: "JavaFX not found"
```
Solución:
# Asegúrate de tener la propiedad javafx.version en pom.xml
# Debería ser: <javafx.version>21.0.2</javafx.version>
```

### Error: "Module not found"
```
Solución:
# Verifica que module-info.java existe en src/main/java/
mvn clean compile
```

### La aplicación no se conecta a la API
```
Solución:
1. Verifica que la API está ejecutándose: http://192.168.191.15:8080/api/
2. Abre los Ajustes de la app y reconfigura:
   - Host: 192.168.191.15:8080
   - Usuario: admin
   - Contraseña: tese2026
3. Reclica en "Actualizar" en cualquier tabla para refrescar
```

---

## 📈 Pasos para Completar más CRUD

1. Crea un nuevo `FormBuilder` (ej: `CitaFormBuilder.java`)
2. Copia el patrón de `ClienteFormBuilder`
3. Integra en `ViewRegistry` reemplazando el método de vista
4. Compila: `mvn clean compile`
5. Prueba en la interfaz

**Ejemplo rápido:**
```bash
# Esto crea la estructura básica
cat > src/main/java/com/lossantos/workshopmanager/view/forms/CitaFormBuilder.java << 'EOF'
# Pegue el contenido del patrón
EOF
```

---

## ✅ Checklist Pre-Deploy

Antes de usar en producción:

- [ ] Compiló sin errores: `mvn clean compile`
- [ ] Las pruebas pasan: `mvn test` (si existen)
- [ ] El JAR se genera: `mvn package`
- [ ] La app conecta a la API
- [ ] Los botones Nuevo/Editar/Eliminar funcionan
- [ ] Los datos se guardan en la API
- [ ] Las tablas se refrescan automáticamente

---

## 📞 Soporte

Si encuentras problemas:

1. Revisa los logs en la consola
2. Abre los Ajustes y verifica la configuración de API
3. Intenta refrescar la tabla manualmente
4. Revisa el documento `CRUD_IMPLEMENTATION_GUIDE.md` para entender la arquitectura

¡Listo! Todo debería funcionar. 🎉

