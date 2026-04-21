# Configuración de MongoDB en Spring Boot - Guía Paso a Paso

## ¿Qué se ha hecho?

He configurado tu aplicación Spring Boot para migrar de JPA a MongoDB, con gestión automática del contenedor Docker. Aquí está explicado en detalle:

---

## 📋 PASOS REALIZADOS

### PASO 1: Actualizar `build.gradle`
**¿Por qué?** Necesitamos remover cualquier dependencia de JPA y confirmar que MongoDB está presente.

**Cambios:**
- ✅ Confirmado: `spring-boot-starter-data-mongodb` (ya estaba)
- ✅ Agregado: `de.flapdoodle.embed:de.flapdoodle.embed.mongo.spring30x:4.10.0` para tests con MongoDB embebido

**Resultado:** El proyecto tiene todas las dependencias necesarias para MongoDB.

---

### PASO 2: Crear entidad MongoDB - `PriceMongoEntity`
**Ubicación:** `src/main/java/org/example/proyectozara_smartpadel/infrastucture/persistence/PriceMongoEntity.java`

**¿Qué es?** La versión de MongoDB de tu entidad anterior `PriceJpaEntity`.

**Diferencias principales:**
- Usa `@Document(collection = "prices")` en lugar de `@Entity`
- Usa `@Id` de Spring Data (no de JPA)
- Usa `@Indexed` en campos clave para optimizar búsquedas (brandId, startDate, productId, endDate)
- Los campos son iguales a la versión anterior

**Ventaja:** MongoDB es flexible, así que los datos se almacenan en documentos JSON en la colección "prices".

---

### PASO 3: Crear repositorio MongoDB - `PriceMongoRepository`
**Ubicación:** `src/main/java/org/example/proyectozara_smartpadel/infrastucture/persistence/PriceMongoRepository.java`

**¿Qué es?** Reemplaza a `PriceJpaRepository` con métodos específicos para MongoDB.

**Query MongoDB:**
```
{ productId: productId, brandId: brandId, startDate: { $lte: date }, endDate: { $gte: date } }
```

**Explicación:**
- Busca documentos donde `productId` y `brandId` coincidan
- Y la `date` esté ENTRE `startDate` y `endDate`
- `$lte` = menor o igual, `$gte` = mayor o igual

**Nota importante:** El orden de parámetros es: `productId, brandId, date` (por posición en la query: `?0, ?1, ?2`)

---

### PASO 4: Crear adaptador MongoDB - `PriceMongoAdapter`
**Ubicación:** `src/main/java/org/example/proyectozara_smartpadel/infrastucture/adapter/out/PriceMongoAdapter.java`

**¿Qué es?** Un "convertidor" que implementa la interfaz `PriceRepository` usando `PriceMongoRepository`.

**Patrón Arquitectónico (Adapter Pattern):**
```
Lógica de negocio (UseCase) 
         ↓
   PriceRepository (interfaz)
         ↓
PriceMongoAdapter (implementación)
         ↓
PriceMongoRepository (Spring Data)
         ↓
MongoDB
```

**Ventaja:** Si en el futuro cambias a otra BD (PostgreSQL, etc.), solo cambias el adapter, la lógica de negocio no cambia.

**Cambios en adapter:**
- Ordena resultados por prioridad (descendente) para obtener el precio más importante
- Convierte `PriceMongoEntity` a `Price` (modelo de dominio)

---

### PASO 5: Desactivar adaptador JPA
**Archivo:** `PriceJpaAdapter.java`

**¿Por qué?** Spring Boot cargaría DOS adaptadores (JPA y Mongo) y no sabría cuál usar, causando error.

**Solución:** Comenté la anotación `@Component` para que Spring no lo cargue.

---

### PASO 6: Crear gestor de contenedor Docker - `DockerMongoManager`
**Ubicación:** `src/main/java/org/example/proyectozara_smartpadel/infrastucture/config/DockerMongoManager.java`

**¿Qué hace?**

```
┌─────────────────────────┐
│  Arranca aplicación     │
└────────────┬────────────┘
             ↓
┌─────────────────────────────────┐
│ DockerMongoManager detecta si:  │
│ - ¿Contenedor está corriendo?   │
│ - ¿Existe el contenedor?        │
└────────────┬────────────────────┘
             ↓
    ┌─────────────────┐
    │  Inicia Docker  │
    │   Container     │
    └─────────────────┘
             ↓
┌─────────────────────────┐
│ Espera a MongoDB listo  │
│  (max 5 intentos)       │
└─────────────────────────┘
```

**Métodos principales:**

1. **`@EventListener(ApplicationReadyEvent.class)`** - Se ejecuta cuando Spring termina de iniciar
   - Verifica si el contenedor "mongo" está corriendo
   - Si existe pero no está corriendo, lo inicia
   - Si no existe, muestra advertencia

2. **`@EventListener(ApplicationClosedEvent.class)`** - Se ejecuta cuando cierras la app
   - Detiene el contenedor "mongo" automáticamente

3. **`waitForMongoDB()`** - Valida que MongoDB esté respondiendo
   - Intenta conectar hasta 5 veces (cada 2 segundos)
   - Usa `mongosh` dentro del contenedor para verificar

**Comandos Docker usados:**
```bash
docker ps --filter name=mongo              # Ver si está corriendo
docker ps -a --filter name=mongo           # Ver si existe
docker start mongo                          # Iniciar
docker stop mongo                           # Detener
docker exec mongo mongosh --eval "db.adminCommand('ping')"  # Verificar
```

---

### PASO 7: Crear servicio de migración de datos - `DataInitializerService`
**Ubicación:** `src/main/java/org/example/proyectozara_smartpadel/infrastucture/config/DataInitializerService.java`

**¿Qué hace?** Migra automáticamente los datos de `data.sql` a MongoDB.

**Proceso:**
```
┌──────────────────────────────┐
│ Aplicación inicia            │
└────────────┬─────────────────┘
             ↓
┌──────────────────────────────┐
│ DataInitializerService ejecuta│
└────────────┬─────────────────┘
             ↓
┌──────────────────────────────┐
│ ¿MongoDB está vacío?         │
│ (count == 0)                 │
└────────────┬─────────────────┘
         SÍ ↓ NO
    ┌────────────────┐
    │ Inserta datos  │  (omite)
    │ de data.sql    │
    └────────────────┘
```

**Datos migrados (4 registros):**
```json
1. { id: 1, brandId: 1, productId: 35455, price: 35.50, ... }
2. { id: 2, brandId: 1, productId: 35455, price: 25.45, ... }
3. { id: 3, brandId: 1, productId: 35455, price: 30.50, ... }
4. { id: 4, brandId: 1, productId: 35455, price: 38.95, ... }
```

**Ventaja:** No necesitas importar manualmente datos. Se insertan automáticamente en la primera ejecución.

---

### PASO 8: Actualizar `application.yml`
**Ubicación:** `src/main/resources/application.yml`

**Cambios:**
```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/zara
      auto-index-creation: true  # ← NUEVO: Crea índices automáticamente
```

**Explicación:**
- `uri`: Conecta a MongoDB en localhost:27017, base de datos "zara"
- `auto-index-creation: true`: Spring crea automáticamente los índices definidos con `@Indexed`

---

## 🚀 CÓMO USAR

### 1️⃣ PRIMERA VEZ (Asegurar que el contenedor existe)

Abre terminal y crea el contenedor si NO existe:
```powershell
docker run -d --name mongo -p 27017:27017 mongo:7.0
```

**Si ya existe:**
```powershell
docker ps -a  # Ver contenedores
# Si ves "mongo" pero no está corriendo, solo arranca la app
```

### 2️⃣ INICIAR LA APLICACIÓN

```powershell
cd C:\Users\samue\IdeaProjects\ProyectoZara_SmartPadel
.\gradlew.bat bootRun
```

**Qué pasa automáticamente:**
1. ✅ `DockerMongoManager` inicia el contenedor "mongo" (si existe)
2. ✅ La aplicación se conecta a MongoDB en `localhost:27017`
3. ✅ `DataInitializerService` inserta los 4 registros de `data.sql` en la colección "prices"
4. ✅ La aplicación está lista en `http://localhost:8080`

### 3️⃣ VERIFICAR EN MONGODB COMPASS

- **Host:** `localhost`
- **Puerto:** `27017`
- **Base de datos:** `zara`
- **Colección:** `prices`

Deberías ver los 4 documentos con los precios.

### 4️⃣ APAGAR LA APLICACIÓN

```
Ctrl + C
```

**Qué pasa automáticamente:**
- ✅ `DockerMongoManager` detiene el contenedor "mongo"
- ✅ Se guarda todo en MongoDB (persiste)

### 5️⃣ LA PRÓXIMA VEZ

Simplemente:
```powershell
.\gradlew.bat bootRun
```

El contenedor se inicia automáticamente, MongoDB carga los datos anteriores, y la app está lista.

---

## 📝 RESUMEN DE CAMBIOS

| Archivo | Acción | Razón |
|---------|--------|-------|
| `build.gradle` | Agregó dep. de test MongoDB | Soporte para tests con MongoDB |
| `PriceMongoEntity.java` | CREADO | Entidad para MongoDB |
| `PriceMongoRepository.java` | CREADO | Repositorio MongoDB |
| `PriceMongoAdapter.java` | CREADO | Adaptador para usar MongoDB |
| `DockerMongoManager.java` | CREADO | Gestión automática Docker |
| `DataInitializerService.java` | CREADO | Migración de datos automática |
| `PriceJpaAdapter.java` | Comentado @Component | Evitar conflicto de adaptadores |
| `application.yml` | Agregó auto-index-creation | Crear índices automáticamente |

---

## ✅ VENTAJAS DE ESTA SOLUCIÓN

1. **Automático:** Docker se inicia/detiene solo
2. **Limpio:** Datos persisten en MongoDB
3. **Escalable:** Si cambias de BD, solo cambias el adapter
4. **Migraciones automáticas:** Datos se insertan la primera vez
5. **Índices optimizados:** Búsquedas rápidas
6. **Sin datos duplicados:** Si reinician la app, no se duplican datos

---

## 🔧 TROUBLESHOOTING

### ❌ "Docker no encontrado"
→ Asegúrate de tener Docker instalado y en PATH

### ❌ "Contenedor 'mongo' no existe"
→ Crea con: `docker run -d --name mongo -p 27017:27017 mongo:7.0`

### ❌ "No puede conectar a MongoDB"
→ Verifica en terminal: `docker ps` (¿está el contenedor corriendo?)

### ❌ "Datos no se insertan"
→ MongoDB Compass → Base de datos "zara" → Colección "prices" → ¿Está vacía?

---

## 📞 PRÓXIMOS PASOS

1. ✅ Compilar: `.\gradlew.bat clean build`
2. ✅ Ejecutar: `.\gradlew.bat bootRun`
3. ✅ Verificar en MongoDB Compass
4. ✅ Hacer peticiones a los endpoints con los datos

¿Necesitas algo más?

