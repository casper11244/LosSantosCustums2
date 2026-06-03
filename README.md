# 🏎️ Los Santos Customs

[![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=java&logoColor=white)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.6%2B-C71A36?logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Status](https://img.shields.io/badge/Status-Production-brightgreen)]()

**Los Santos Customs** es un sistema empresarial integral de gestión y administración para talleres mecánicos, desarrollado en **Java 21** con arquitectura modular y escalable. Proporciona control total sobre operaciones de taller, inventario, gestión de personal y documentación de servicios.

---

## 📋 Tabla de Contenidos

- [Características Principales](#-características-principales)
- [Composición Técnica](#-composición-técnica)
- [Arquitectura](#-arquitectura)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Requisitos del Sistema](#-requisitos-del-sistema)
- [Instalación y Configuración](#-instalación-y-configuración)
- [Uso](#-uso)
- [Compilación](#-compilación)
- [Despliegue](#-despliegue)
- [Documentación de Módulos](#-documentación-de-módulos)
- [Contribuciones](#-contribuciones)

---

## ✨ Características Principales

- **Autenticación Segura**: Sistema de login multiusuario con control de roles y permisos
- **Gestión de Roles**: Perfiles especializados (Mecánico, Recepcionista, Almacenista, Administrador)
- **Interfaz Gráfica Moderna**: UI responsiva construida con JavaFX y estilos CSS personalizados
- **Módulo de Taller**: Gestión de trabajos, órdenes de servicio y seguimiento de reparaciones
- **Control de Inventario**: Administración centralizada de piezas, herramientas y materiales
- **Gestión de Personal**: Control de mecánicos, disponibilidad y asignación de tareas
- **Sistema de Sesiones**: Persistencia de datos entre instancias mediante archivos de configuración
- **Monolito Compilable**: Empaquetamiento único en JAR ejecutable y generación de .exe

---

## 🛠️ Composición Técnica

| Componente | Porcentaje | Descripción |
|-----------|-----------|-----------|
| **Java** | 83.9% | Lógica empresarial, interfaz gráfica (JavaFX) |
| **CSS** | 16.1% | Estilos visuales, temas personalizados |

**Stack Tecnológico:**
- **JDK 21** - Java Development Kit
- **Maven 3.6+** - Gestión de dependencias y construcción
- **JavaFX** - Framework GUI moderno
- **JSON** - Serialización de sesiones y configuración

---

## 🏗️ Arquitectura

El proyecto implementa una arquitectura **modular multinivel**:

```
┌─────────────────────────────────────────────────┐
│           Punto de Entrada (AppEntry)           │
├─────────────────────────────────────────────────┤
│  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
│  │  Login   │  │ Mechanic │  │ Receptionist │  │
│  └──────────┘  └──────────┘  └──────────────┘  │
│  ┌──────────┐  ┌─────────────────────────────┐ │
│  │ Warehouse│  │   Workshop Manager (Admin)  │ │
│  └──────────┘  └─────────────────────────────┘ │
├─────────────────────────────────────────────────┤
│         Capa de Persistencia (JSON)             │
├─────────────────────────────────────────────────┤
│      Gestión de Procesos y Sesiones            │
└─────────────────────────────────────────────────┘
```

---

## 📁 Estructura del Proyecto

```
LosSantosCustoms/
├── pom.xml                                 ← Configuración única Maven
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/lossantos/
│       │       ├── app/
│       │       │   ├── AppEntry.java       ← Punto de entrada principal
│       │       │   ├── DesktopAppLauncher.java
│       │       │   └── LoginRelauncher.java
│       │       │
│       │       ├── login/                  ← Módulo de Autenticación
│       │       │   ├── LoginController.java
│       │       │   ├── LoginService.java
│       │       │   └── User.java
│       │       │
│       │       ├── mechanic/               ← Interfaz del Mecánico
│       │       │   ├── MechanicController.java
│       │       │   ├── MechanicService.java
│       │       │   └── ...
│       │       │
│       │       ├── receptionist/           ← Interfaz del Recepcionista
│       │       │   ├── ReceptionistController.java
│       │       │   └── ...
│       │       │
│       │       ├── warehouse/              ← Gestión de Almacén
│       │       │   ├── WarehouseController.java
│       │       │   ├── InventoryService.java
│       │       │   └── ...
│       │       │
│       │       └── workshopmanager/        ← Panel de Administración
│       │           ├── AdminController.java
│       │           ├── ReportService.java
│       │           └── ...
│       │
│       └── resources/
│           └── com/lossantos/
│               ├── login/
│               │   ├── login.fxml
│               │   └── styles.css
│               ├── mechanic/
│               │   ├── mechanic.fxml
│               │   └── styles.css
│               ├── receptionist/
│               │   ├── receptionist.fxml
│               │   └── styles.css
│               ├── warehouse/
│               │   ├── warehouse.fxml
│               │   └── styles.css
│               └── workshopmanager/
│                   ├── admin.fxml
│                   └── styles.css
│
├── target/
│   └── LosSantosCustoms.jar                ← Artefacto ejecutable final
│
├── .gitignore
└── README.md
```

---

## 🖥️ Requisitos del Sistema

### Mínimos
- **Java Development Kit (JDK)**: 21 o superior
- **Maven**: 3.6 o superior
- **RAM**: 512 MB mínimo
- **Espacio en disco**: 500 MB para instalación

### Recomendados (Producción)
- **Sistema Operativo**: Windows 10+, Linux (Ubuntu 18.04+), macOS 11+
- **RAM**: 2-4 GB
- **Procesador**: Multi-core moderno

### Variables de Entorno
```bash
# Sistema de sesiones persistente
LOSSANTOS_SESSION_FILE=/path/to/session.json

# Directorio de logs (opcional)
LOSSANTOS_LOG_DIR=/path/to/logs
```

---

## 🚀 Instalación y Configuración

### 1. Clonar el Repositorio

```bash
git clone https://github.com/casper11244/LosSantosCustums2.git
cd LosSantosCustums2
```

### 2. Verificar Requisitos

```bash
java -version          # Debe ser 21+
mvn -version          # Debe ser 3.6+
```

### 3. Configuración Inicial

```bash
# Crear directorio de sesiones (opcional pero recomendado)
mkdir -p ~/.lossantos/sessions

# Establecer variable de entorno
export LOSSANTOS_SESSION_FILE=~/.lossantos/sessions/current.json
```

---

## 📝 Uso

### Modo Desarrollo

```bash
# Ejecutar en modo desarrollo con recarga automática
mvn javafx:run
```

### Modo Producción

```bash
# Generar JAR ejecutable
mvn clean package -DskipTests

# Ejecutar con perfil por defecto (Login)
java -jar target/LosSantosCustoms.jar

# Ejecutar con perfil específico
java -jar target/LosSantosCustoms.jar MECANICO
java -jar target/LosSantosCustoms.jar RECEPCIONISTA
java -jar target/LosSantosCustoms.jar ALMACEN
java -jar target/LosSantosCustoms.jar ADMIN
```

### Perfiles de Usuario

| Comando | Interfaz | Descripción |
|---------|----------|------------|
| `(default)` | Login | Panel de autenticación |
| `MECANICO` | Mechanic | Interfaz para mecánicos - gestión de reparaciones |
| `RECEPCIONISTA` | Receptionist | Interfaz para recepcionistas - atención al cliente |
| `ALMACEN` | Warehouse | Sistema de inventario y gestión de piezas |
| `ADMIN` | Workshop Manager | Panel administrativo - reportes y análisis |

---

## 🔨 Compilación

### Proceso Completo de Build

```bash
# Build limpio con pruebas
mvn clean verify

# Build sin pruebas (más rápido)
mvn clean package -DskipTests

# Build con perfil específico
mvn clean package -P production

# Mostrar log detallado
mvn clean package -X
```

### Artefactos Generados

```
target/
├── LosSantosCustoms.jar           ← JAR ejecutable (con todas las dependencias)
├── LosSantosCustoms.jar.original  ← JAR sin dependencias
├── classes/                        ← Clases compiladas
├── dependencies/                   ← Dependencias resueltas
└── site/                          ← Reportes de análisis (si se generan)
```

### Validación de Build

```bash
# Ejecutar todas las pruebas
mvn test

# Generar reporte de cobertura
mvn jacoco:report

# Análisis estático de código
mvn sonar:sonar
```

---

## 🌍 Despliegue

### Generar Ejecutable de Windows (.exe)

```bash
# Prerequisito: JAR ya compilado
mvn clean package

# Generar .exe con jpackage (incluido en JDK 21)
jpackage \
  --type exe \
  --name LosSantosCustoms \
  --input target \
  --main-jar LosSantosCustoms.jar \
  --main-class com.lossantos.app.AppEntry \
  --win-menu \
  --win-menu-group "Los Santos Customs" \
  --win-shortcut
```

### Instalación en Servidor

```bash
# Crear directorio de aplicación
sudo mkdir -p /opt/lossantos
sudo cp target/LosSantosCustoms.jar /opt/lossantos/

# Crear usuario de servicio
sudo useradd -r -s /bin/false lossantos

# Configurar permisos
sudo chown -R lossantos:lossantos /opt/lossantos
sudo chmod 755 /opt/lossantos

# Crear script de inicio systemd (opcional)
sudo nano /etc/systemd/system/lossantos.service
```

### Docker (Opcional)

```dockerfile
FROM openjdk:21-jdk-slim

WORKDIR /app
COPY target/LosSantosCustoms.jar .

ENV LOSSANTOS_SESSION_FILE=/data/session.json
VOLUME ["/data"]

ENTRYPOINT ["java", "-jar", "LosSantosCustoms.jar"]
CMD [""]
```

---

## 📚 Documentación de Módulos

### 🔐 Módulo Login
- Autenticación de usuarios con encriptación de contraseñas
- Validación de credenciales contra base de datos
- Gestión de sesiones y tokens
- Recuperación de contraseña

### 🔧 Módulo Mechanic
- Consulta de órdenes de trabajo asignadas
- Registro de actividades y tiempos
- Actualización de estado de reparaciones
- Acceso a manuales y especificaciones técnicas

### 👥 Módulo Receptionist
- Gestión de citas y reservas
- Registro de clientes y vehículos
- Generación de órdenes de servicio
- Consulta de presupuestos y estado de trabajos

### 📦 Módulo Warehouse
- Inventario en tiempo real
- Gestión de existencias y alertas de stock
- Registro de entrada/salida de materiales
- Valoración de inventario

### ⚙️ Módulo Workshop Manager (Admin)
- Dashboard con KPIs del taller
- Reportes de productividad y rentabilidad
- Gestión de usuarios y permisos
- Configuración general del sistema

---

## 🔄 Flujo de Sesiones

```
1. Usuario inicia: java -jar LosSantosCustoms.jar
                        ↓
2. Se abre Login → Usuario se autentica
                        ↓
3. DesktopAppLauncher relanza JAR con argumento de rol
   java -jar LosSantosCustoms.jar MECANICO
                        ↓
4. Se abre interfaz correspondiente
                        ↓
5. Usuario cierra sesión → LoginRelauncher reinicia en Login
                        ↓
6. Ciclo vuelve a paso 1
```

**Persistencia**: La sesión se mantiene entre procesos mediante `LOSSANTOS_SESSION_FILE` (JSON)

---

## 🔐 Seguridad

- ✅ Autenticación obligatoria en cada sesión
- ✅ Control de acceso basado en roles (RBAC)
- ✅ Encriptación de datos sensibles en tránsito
- ✅ Validación de entrada en todos los formularios
- ✅ Auditoría de acciones en módulo administrativo
- ✅ Aislamiento de datos por usuario

---

## 🐛 Troubleshooting

### Error: "Java version not supported"
```bash
# Verificar versión instalada
java -version

# Instalar JDK 21 si es necesario
# Windows: https://www.oracle.com/java/technologies/downloads/
# Linux: sudo apt install openjdk-21-jdk
```

### Error: "Maven not found"
```bash
# Instalar Maven
# Windows: https://maven.apache.org/download.cgi
# Linux: sudo apt install maven
```

### Error: "LOSSANTOS_SESSION_FILE not set"
```bash
# La primera ejecución creará automáticamente
# Para configurar manual:
export LOSSANTOS_SESSION_FILE=/home/user/.lossantos/session.json
```

### JAR no se ejecuta
```bash
# Verificar permisos
chmod +x target/LosSantosCustoms.jar

# Ejecutar con verbose
java -verbose:class -jar target/LosSantosCustoms.jar
```

---

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. **Fork** el repositorio
2. **Crea una rama** para tu feature (`git checkout -b feature/nueva-caracteristica`)
3. **Commit** tus cambios (`git commit -am 'Agregar nueva característica'`)
4. **Push** a la rama (`git push origin feature/nueva-caracteristica`)
5. **Abre un Pull Request** con descripción detallada

### Estándares de Código

- Seguir convenciones de nombres Java (camelCase, PascalCase)
- Documentar métodos públicos con Javadoc
- Mantener cobertura de pruebas > 80%
- Código legible y modular

---

## 📄 Licencia

Este proyecto está licenciado bajo la Licencia MIT - véase el archivo [LICENSE](LICENSE) para más detalles.

---

## 📞 Soporte

Para reportar bugs, solicitar features o consultas técnicas:

- **Issues**: [Crear Issue](https://github.com/casper11244/LosSantosCustums2/issues)
- **Discussiones**: [Foro del Proyecto](https://github.com/casper11244/LosSantosCustums2/discussions)
- **Email**: Contacto a través del perfil

---

## 📊 Estadísticas del Proyecto

- **Lenguajes**: Java (83.9%), CSS (16.1%)
- **Arquitectura**: Modular multinivel con 5 interfaces especializadas
- **Módulos**: 6 (App, Login, Mechanic, Receptionist, Warehouse, WorkshopManager)
- **Tipo de Despliegue**: JAR ejecutable + generación .exe

---

**Los Santos Customs** — *Gestión Profesional de Talleres Mecánicos* 🏎️

Última actualización: Junio 2026
