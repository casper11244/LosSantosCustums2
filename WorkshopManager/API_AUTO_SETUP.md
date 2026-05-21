# Configuración Automática de la API

## Cómo Funciona Ahora

### Resumen
**Solo necesitas introducir la IP en Ajustes.** La aplicación automáticamente construye todos los endpoints sin que tengas que rellenar nada más.

---

## Paso a Paso

### 1️⃣ Abre Ajustes (Settings) en la app

### 2️⃣ Ve a la sección "Conexion a la API - SOLO INGRESA LA IP"

### 3️⃣ Ingresa SOLO estos datos:
- **Servidor (IP:PUERTO)**: `192.168.191.221:8080`
- **Esquema**: `http` (o `https` si es necesario)
- **Prefijo de la API**: `/api` (normalmente es así)

### 4️⃣ Pulsa "Guardar conexion"

---

## ¿Qué Pasará Automáticamente?

La app construirá estas URLs sin que hagas nada:

```
http://192.168.191.221:8080/api/autenticacion
http://192.168.191.221:8080/api/clientes
http://192.168.191.221:8080/api/vehiculos
http://192.168.191.221:8080/api/citas
http://192.168.191.221:8080/api/servicios
http://192.168.191.221:8080/api/repuestos
http://192.168.191.221:8080/api/proveedores
http://192.168.191.221:8080/api/pagos
http://192.168.191.221:8080/api/facturacion
http://192.168.191.221:8080/api/empleados
http://192.168.191.221:8080/api/mecanicos
http://192.168.191.221:8080/api/talleres
```

**Todos los endpoints se generan automáticamente. No necesitas hacer nada más.**

---

## Seguridad - HTTP Basic Auth

En la sección **"Seguridad - HTTP Basic Auth"** introduce:
- **Usuario**: `admin` (o el usuario que uses)
- **Contraseña**: `tese2026` (o la contraseña real)

Pulsa "Guardar credenciales" y listo.

---

## ⚙️ Configuración Avanzada (SOLO si tienes URLs personalizadas)

Si la API tiene URLs personalizadas o diferentes, puedes:

1. Expande **"⚙️ Configuracion avanzada (Endpoints personalizados)"** (está colapsado por defecto)
2. Rellenar solo los endpoints que necesites
3. Los que dejes en blanco usarán la URL automática

**En la mayoría de los casos NO necesitas esto.**

---

## Flujo Completo

```
192.168.191.221:8080
          ↓ (Guardar)
          ↓
Limpia overrides previos
          ↓
App construye automáticamente:
- http://192.168.191.221:8080/api/{recurso}
          ↓
Navega a Clientes → Obtiene datos de http://192.168.191.221:8080/api/clientes
Navega a Vehículos → Obtiene datos de http://192.168.191.221:8080/api/vehiculos
... y así sucesivamente
```

---

## Recapitulando

✅ **Solo pones la IP**  
✅ **Presionas "Guardar"**  
✅ **Todo se conecta automáticamente**  
✅ **No necesitas rellenar cada endpoint**  

**¡Así de simple!**

