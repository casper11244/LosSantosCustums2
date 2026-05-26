# Los Santos Customs

Sistema integral de gestion para el taller **Los Santos Customs**.

Antes el proyecto eran **5 proyectos Maven independientes** (`log`, `Mechanic`,
`Receptionist`, `Warehouse`, `WorkshopManager`), cada uno con su propio
`pom.xml`. Ahora todo vive en **un unico proyecto** con un solo `pom.xml`,
lo que permite compilar y empaquetar **un solo JAR ejecutable** (y de ahi,
un `.exe`).

## Estructura

```
LosSantosCustoms/
├── pom.xml                         <- unico pom del proyecto
└── src/
    └── main/
        ├── java/
        │   └── com/lossantos/
        │       ├── app/            <- AppEntry: punto de entrada del JAR
        │       ├── login/          <- interfaz de Login (antes "log")
        │       ├── mechanic/       <- interfaz de Mecanico
        │       ├── receptionist/   <- interfaz de Recepcionista
        │       ├── warehouse/      <- interfaz de Almacen
        │       └── workshopmanager/<- interfaz de Jefe de Taller
        └── resources/
            └── com/lossantos/      <- CSS e imagenes de cada interfaz
```

Cada interfaz conserva su propio paquete, sus clases y sus recursos
exactamente como estaban. No hubo colisiones porque cada modulo ya usaba
un paquete raiz distinto (`com.lossantos.login`, `com.lossantos.mechanic`,
etc.).

## Como funciona el arranque

El JAR tiene un unico punto de entrada: **`com.lossantos.app.AppEntry`**.
Segun el primer argumento decide que interfaz abrir:

| Comando                                          | Interfaz que abre   |
|--------------------------------------------------|---------------------|
| `java -jar LosSantosCustoms.jar`                 | Login (por defecto) |
| `java -jar LosSantosCustoms.jar MECANICO`        | Mecanico            |
| `java -jar LosSantosCustoms.jar RECEPCIONISTA`   | Recepcionista       |
| `java -jar LosSantosCustoms.jar ALMACEN`         | Almacen             |
| `java -jar LosSantosCustoms.jar ADMIN`           | Jefe de Taller      |

El flujo es el mismo de antes:

1. El usuario inicia el **Login**.
2. Tras autenticarse, el login abre la interfaz de su rol. En vez de
   buscar un proyecto Maven hermano, ahora **relanza este mismo JAR**
   con el argumento del rol (ver `DesktopAppLauncher`).
3. Al cerrar sesion, la interfaz **relanza el JAR sin argumentos**, lo
   que vuelve a abrir el Login (ver `LoginRelauncher`).
4. La sesion se comparte entre procesos mediante un archivo JSON, igual
   que antes (variable de entorno `LOSSANTOS_SESSION_FILE`).

## Compilar y ejecutar

Requisitos: **JDK 21** y **Maven**.

```bash
# Ejecutar directamente (modo desarrollo)
mvn javafx:run

# Generar el JAR ejecutable unico (fat-jar con todas las dependencias)
mvn clean package
# -> el resultado queda en target/LosSantosCustoms.jar

# Ejecutar el JAR
java -jar target/LosSantosCustoms.jar
```

## Generar el .exe

Una vez generado `target/LosSantosCustoms.jar`, se puede crear el
ejecutable de Windows con `jpackage` (incluido en el JDK):

```bash
jpackage --type exe \
  --name LosSantosCustoms \
  --input target \
  --main-jar LosSantosCustoms.jar \
  --main-class com.lossantos.app.AppEntry
```
