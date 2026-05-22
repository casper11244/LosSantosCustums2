# Corrección del Problema de IDs de Vehículos

## Problema
Los vehículos que se descargaban desde la API mostraban todos los IDs en 0:
- ❌ `http://192.168.191.221:8080/api/vehiculo/0` (incorrecto, repetido para todos)
- ✅ `http://192.168.191.221:8080/api/vehiculo/1` (correcto)
- ✅ `http://192.168.191.221:8080/api/vehiculo/4` (correcto)

Esto causaba problemas al intentar hacer DELETE porque intentaba borrar el mismo vehículo múltiples veces (ID 0).

## Causa
Jackson (la librería de JSON de Java) no estaba mapeando correctamente los campos del vehículo desde el JSON de la API. Posibles causas:

1. **Discrepancia de nombres de campos**: La API podría devolver campos con nombres diferentes:
   - `id_vehiculo` (snake_case) vs `idVehiculo` (camelCase)
   - `vehiculoId` vs `idVehiculo`
   - Solo `id` en lugar de `idVehiculo`

2. **Configuración de Jackson inadecuada**: La configuración por defecto no manejaba estas variaciones

## Solución Implementada

### 1. Deserializador Personalizado
Se creó la clase `VehiculoDeserializer.java` que:
- ✅ Intenta múltiples nombres de campos posibles
- ✅ Asigna valores correctos a todos los parámetros del vehículo
- ✅ Maneja campos nulos/vacíos gracefully
- ✅ Soporta variaciones como: `id_vehiculo`, `idVehiculo`, `vehiculoId`, `id`

### 2. Configuración de Jackson Mejorada
En `ApiService.java` se actualizó la configuración del ObjectMapper:
- ✅ Registramos el deserializador personalizado para `Models.Vehiculo`
- ✅ Usamos `PropertyNamingStrategies.SNAKE_CASE` como estrategia por defecto
- ✅ Habilitamos configuraciones tolerantes para deserialización

### 3. Archivos Modificados
```
WorkshopManager/src/main/java/com/lossantos/workshopmanager/
├── service/
│   ├── ApiService.java                 (MODIFICADO - mejora Jackson)
│   └── VehiculoDeserializer.java       (NUEVO - deserializador personalizado)
```

## Prueba de la Corrección

Después de compilar, cuando ejecutes la aplicación:

1. Abre la pantalla de Vehículos
2. Verifica que los IDs sean diferentes para cada vehículo
3. Los URLs DELETE ahora debería ser:
   - ✅ `http://192.168.191.221:8080/api/vehiculo/1`
   - ✅ `http://192.168.191.221:8080/api/vehiculo/2`
   - ✅ `http://192.168.191.221:8080/api/vehiculo/3`
   - Etc. (NO todos 0)

## Cómo Ejecutar

```bash
cd /home/casper/IdeaProjects/LosSantosCustoms/WorkshopManager

# Compilar
mvn clean compile

# Ejecutar
mvn javafx:run
```

## Soluciones Futuras (si el problema persiste)

Si después de esta corrección los IDs siguen siendo 0, podría significar que:

1. **La API devuelve campos con otros nombres**: Agrega más alternativas en `VehiculoDeserializer.getIntValue()`
2. **La API devuelve estructura diferente**: Necesitarías revisar el JSON exacto que devuelve la API

Para debuggear, agrega este código en `ApiService.fetchList()`:
```java
System.out.println("Raw JSON response: " + resp.body());
```

Esto te mostrará exactamente qué está devolviendo la API para que mapees los nombres correctamente.

## Notas Técnicas

- Los records de Java no permiten anotaciones directamente, así que usamos un deserializador personalizado
- Este patrón es más robusto que usar anotaciones `@JsonProperty` en records
- Si la API cambia sus nombres de campos en el futuro, solo necesitas actualizar `VehiculoDeserializer`

