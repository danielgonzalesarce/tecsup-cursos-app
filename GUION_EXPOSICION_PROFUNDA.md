# Guion de Exposición Profunda - Aplicación Cursos TECSUP
## Análisis Técnico Detallado con Demostración en Vivo

## 🎯 Objetivo de la Exposición
Realizar un análisis técnico profundo de la arquitectura, implementación y decisiones de diseño, mientras se demuestra la aplicación funcionando en tiempo real.

**Duración estimada**: 25-30 minutos

---

## 📋 Estructura de la Exposición

### 1. INTRODUCCIÓN Y CONTEXTO TÉCNICO (3 minutos)

#### Presentación y Objetivo
> "Buenos días/tardes. Mi nombre es [Tu Nombre] y hoy realizaré una exposición técnica profunda sobre la aplicación **Cursos TECSUP**, desarrollada para el examen práctico de laboratorio.
> 
> Durante esta exposición analizaremos:
> - La arquitectura MVVM implementada en detalle
> - Las decisiones de diseño y sus justificaciones técnicas
> - Los patrones de diseño utilizados
> - El flujo completo de datos desde la UI hasta la persistencia
> - Las mejores prácticas de Android implementadas
> 
> Mientras explico, estaré demostrando la aplicación funcionando en este dispositivo/emulador."

#### Stack Tecnológico Completo
> "El proyecto utiliza un stack moderno de Android:
> 
> **Lenguaje**: Kotlin 2.0.21 - Lenguaje moderno con corrutinas nativas
> **UI**: Jetpack Compose - Framework declarativo moderno
> **Arquitectura**: MVVM - Separación de responsabilidades
> **Persistencia**: Room 2.6.1 - Abstracción sobre SQLite
> **Networking**: Retrofit 2.9.0 - Cliente HTTP type-safe
> **Asincronía**: Coroutines 1.9.0 - Programación asíncrona
> **Servidor Local**: NanoHTTPD 2.3.1 - Servidor HTTP ligero
> **Inyección**: Patrón Singleton manual - Simple y efectivo"

---

### 2. ARQUITECTURA MVVM - ANÁLISIS PROFUNDO (5 minutos)

#### Demostración Inicial
> "Primero, déjenme mostrar la aplicación funcionando. [Ejecutar app y mostrar pantalla inicial]"

#### Fundamentos de MVVM
> "La arquitectura MVVM (Model-View-ViewModel) es un patrón arquitectónico que separa la lógica de presentación de la lógica de negocio y de datos. Veamos cómo está implementada en nuestro proyecto."

#### Separación de Capas - Análisis Detallado

**Capa de Vista (View Layer)**:
> "La capa de Vista está representada por `CursosScreen.kt` usando Jetpack Compose.
> 
> **Características técnicas**:
> - **Declarativa**: Define QUÉ mostrar, no CÓMO renderizarlo
> - **Reactiva**: Observa cambios mediante `collectAsState()`
> - **Sin estado propio**: Todo el estado viene del ViewModel
> - **Composable**: Construida con funciones `@Composable`
> 
> **Código clave**:
```kotlin
@Composable
fun CursosScreen(viewModel: CursoViewModel) {
    // Observa estados reactivamente
    val cursos by viewModel.cursos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    
    // La UI se reconstruye automáticamente cuando cambian los estados
    // No hay lógica de negocio aquí, solo presentación
}
```
> 
> **Ventajas de esta implementación**:
> - La UI es completamente testeable sin ViewModel
> - Fácil de cambiar el diseño sin afectar lógica
> - Compose optimiza automáticamente las recomposiciones"

**Capa de ViewModel (ViewModel Layer)**:
> "El ViewModel (`CursoViewModel.kt`) contiene la lógica de negocio y maneja el estado de la UI.
> 
> **Características técnicas**:
> - **Sobrevive a cambios de configuración**: Usa `viewModelScope`
> - **StateFlow para estado reactivo**: Más moderno que LiveData
> - **Corrutinas para asincronía**: No bloquea el hilo principal
> - **Separa lógica de negocio**: No conoce detalles de UI
> 
> **Implementación de StateFlow**:
```kotlin
class CursoViewModel(private val repository: CursoRepository) : ViewModel() {
    // StateFlow es un Flow que siempre tiene un valor
    private val _cursos = MutableStateFlow<List<Curso>>(emptyList())
    val cursos: StateFlow<List<Curso>> = _cursos.asStateFlow()
    
    // Solo el ViewModel puede modificar el estado
    // La UI solo puede leerlo
}
```
> 
> **¿Por qué StateFlow sobre LiveData?**
> - StateFlow es parte de Kotlin Coroutines
> - Mejor integración con Compose
> - Type-safe y más moderno
> - Permite operaciones de Flow (map, filter, etc.)"

**Capa de Model/Data (Data Layer)**:
> "La capa de datos está dividida en múltiples componentes siguiendo el principio de responsabilidad única."

---

### 3. CAPA DE DATOS - ANÁLISIS PROFUNDO (6 minutos)

#### Repository Pattern - Implementación Detallada

> "El `CursoRepository` implementa el patrón Repository, que abstrae las fuentes de datos."

**Análisis del Código**:
```kotlin
class CursoRepository(
    private val cursoApiService: CursoApiService,  // Fuente remota
    private val cursoDao: CursoDao                 // Fuente local
) {
    // Única fuente de verdad para datos
    suspend fun sincronizarCursos(): Result<String> {
        // 1. Eliminar datos locales (operación atómica)
        deleteAllCursos()
        
        // 2. Obtener datos remotos (puede fallar)
        val cursosResult = getCursosFromApi()
        
        // 3. Si éxito, guardar localmente
        if (cursosResult.isSuccess) {
            val cursos = cursosResult.getOrNull() ?: emptyList()
            saveCursos(cursos)
            return Result.success("Sincronización exitosa")
        }
        
        // 4. Si falla, retornar error
        return Result.failure(cursosResult.exceptionOrNull() ?: Exception("Error desconocido"))
    }
}
```

**Decisiones de Diseño**:
> "**¿Por qué usar `Result<T>`?**
> - Type-safe: El compilador fuerza manejo de errores
> - Funcional: Permite encadenar operaciones con `map`, `flatMap`
> - Explícito: Hace visible que una operación puede fallar
> 
> **¿Por qué eliminar antes de insertar?**
> - Garantiza datos frescos
> - Evita duplicados
> - Operación atómica (todo o nada)"

#### Room Database - Análisis Técnico

**Entidad - Análisis de Anotaciones**:
```kotlin
@Entity(tableName = "cursos")
data class CursoEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val docente: String,
    val creditos: Int,
    val ciclo: String
)
```

> "**Análisis técnico**:
> - `@Entity`: Room genera código SQLite automáticamente
> - `tableName`: Especifica nombre de tabla (mejor que default)
> - `@PrimaryKey`: Room crea índice automáticamente
> - `data class`: Inmutabilidad y métodos útiles (equals, hashCode, copy)
> 
> **¿Por qué inmutabilidad?**
> - Thread-safe por defecto
> - Previene bugs de estado compartido
> - Facilita testing"

**DAO - Análisis de Operaciones**:
```kotlin
@Dao
interface CursoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cursos: List<CursoEntity>)
    
    @Query("SELECT * FROM cursos")
    suspend fun getAll(): List<CursoEntity>
    
    @Query("DELETE FROM cursos")
    suspend fun deleteAll()
}
```

> "**Análisis técnico**:
> - `@Insert`: Room genera código de inserción optimizado
> - `OnConflictStrategy.REPLACE`: Si existe, reemplaza (idempotente)
> - `suspend`: Operaciones asíncronas, no bloquean hilo principal
> - `@Query`: SQL directo para máximo control
> 
> **¿Por qué suspend functions?**
> - Room ejecuta en background thread automáticamente
> - No bloquea UI thread
> - Integración perfecta con corrutinas
> - Type-safe: El compilador fuerza uso correcto"

**Database - Patrón Singleton**:
```kotlin
@Database(entities = [CursoEntity::class], version = 1)
abstract class CursoDatabase : RoomDatabase() {
    companion object {
        @Volatile
        private var INSTANCE: CursoDatabase? = null
        
        fun getDatabase(context: Context): CursoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(...).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

> "**Análisis técnico**:
> - `@Volatile`: Garantiza visibilidad entre threads
> - `synchronized`: Thread-safe singleton (double-checked locking)
> - Una única instancia: Evita múltiples conexiones a DB
> - `applicationContext`: Evita memory leaks
> 
> **¿Por qué Singleton?**
> - Base de datos es costosa de crear
> - Una conexión es suficiente
> - Evita problemas de concurrencia"

#### Retrofit - Análisis Técnico Profundo

**Interfaz del Servicio**:
```kotlin
interface CursoApiService {
    @GET("cursos")
    suspend fun getCursos(): List<Curso>
}
```

> "**Análisis técnico**:
> - `@GET`: Anotación de Retrofit para método HTTP
> - `suspend`: Integración con corrutinas
> - `List<Curso>`: Deserialización automática con Gson
> - Type-safe: El compilador valida tipos
> 
> **Ventajas de Retrofit**:
> - Genera código en tiempo de compilación (no reflection)
> - Type-safe: Errores en compile-time, no runtime
> - Interceptores: Logging, autenticación, etc.
> - Converters: Gson, Moshi, etc."

**Cliente Retrofit - Configuración Detallada**:
```kotlin
object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:8080/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)  // Logging de peticiones
        .connectTimeout(30, TimeUnit.SECONDS)  // Timeout de conexión
        .readTimeout(30, TimeUnit.SECONDS)      // Timeout de lectura
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val cursoApiService: CursoApiService = retrofit.create(CursoApiService::class.java)
}
```

> "**Análisis técnico**:
> - **Interceptor**: Intercepta peticiones/respuestas (logging, auth)
> - **Timeouts**: Previene bloqueos indefinidos
> - **GsonConverter**: Deserializa JSON automáticamente
> - **Singleton**: Una instancia de Retrofit es suficiente
> 
> **¿Por qué 30 segundos de timeout?**
> - Balance entre UX y estabilidad
> - Suficiente para conexiones lentas
> - No tan largo que parezca colgado"

#### Servidor HTTP Local - Implementación Técnica

> "El servidor local usa NanoHTTPD, una librería ligera para servidores HTTP embebidos."

**Análisis del Código**:
```kotlin
class LocalApiServer(private val context: Context, port: Int = 8080) : NanoHTTPD(port) {
    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        
        return when {
            uri == "/cursos" || uri == "/cursos/" -> serveJsonFile()
            else -> newFixedLengthResponse(Response.Status.NOT_FOUND, ...)
        }
    }
    
    private fun serveJsonFile(): Response {
        val inputStream: InputStream = context.assets.open("cursos.json")
        val jsonContent = inputStream.bufferedReader().use { it.readText() }
        
        return newFixedLengthResponse(
            Response.Status.OK,
            "application/json",
            jsonContent
        ).apply {
            addHeader("Access-Control-Allow-Origin", "*")
        }
    }
}
```

> "**Análisis técnico**:
> - **Herencia de NanoHTTPD**: Extiende funcionalidad base
> - **Manejo de rutas**: Pattern matching para endpoints
> - **Lectura de assets**: Usa `context.assets` para leer JSON
> - **Headers CORS**: Permite peticiones cross-origin
> - **Resource management**: `use` garantiza cierre de streams
> 
> **¿Por qué servidor local?**
> - No requiere internet externa
> - Datos controlados localmente
> - Perfecto para desarrollo y pruebas
> - Funciona completamente offline"

---

### 4. MAPPER PATTERN - ANÁLISIS PROFUNDO (3 minutos)

> "El Mapper convierte entre modelos de diferentes capas, manteniendo desacoplamiento."

**Análisis del Código**:
```kotlin
object CursoMapper {
    fun toEntity(curso: Curso): CursoEntity {
        return CursoEntity(
            id = curso.id,
            nombre = curso.nombre,
            docente = curso.docente,
            creditos = curso.creditos,
            ciclo = curso.ciclo
        )
    }
    
    fun toEntityList(cursos: List<Curso>): List<CursoEntity> {
        return cursos.map { toEntity(it) }
    }
}
```

> "**Análisis técnico**:
> - **Object**: Singleton, no necesita instancia
> - **Funciones puras**: Sin efectos secundarios
> - **Inmutabilidad**: Crea nuevos objetos, no modifica existentes
> - **Extension functions**: `map` para transformar listas
> 
> **¿Por qué separar modelos?**
> - `Curso`: Para API (puede cambiar sin afectar Room)
> - `CursoEntity`: Para Room (puede tener campos adicionales)
> - Desacoplamiento: Cambios en una capa no afectan otras
> - Single Responsibility: Cada modelo tiene un propósito"

---

### 5. INYECCIÓN DE DEPENDENCIAS - ANÁLISIS PROFUNDO (3 minutos)

> "Aunque usamos un patrón simple, es efectivo y fácil de entender."

**Análisis del Código**:
```kotlin
object AppModule {
    private var database: CursoDatabase? = null
    private var repository: CursoRepository? = null
    
    fun getDatabase(context: Context): CursoDatabase {
        if (database == null) {
            database = CursoDatabase.getDatabase(context)
        }
        return database!!
    }
    
    fun getCursoRepository(context: Context): CursoRepository {
        if (repository == null) {
            repository = CursoRepository(
                cursoApiService = getCursoApiService(),
                cursoDao = getCursoDao(context)
            )
        }
        return repository!!
    }
}
```

> "**Análisis técnico**:
> - **Object**: Singleton para módulo
> - **Lazy initialization**: Crea solo cuando se necesita
> - **Dependency graph**: Construye dependencias en orden correcto
> - **Thread-safe**: Para producción, usar `@Volatile` y `synchronized`
> 
> **¿Por qué no usar Dagger/Hilt?**
> - Para este proyecto, la complejidad no justifica el overhead
> - Patrón simple es más fácil de entender y mantener
> - Menos dependencias = build más rápido
> - Para proyectos grandes, Dagger/Hilt sería mejor opción"

---

### 6. JETPACK COMPOSE - ANÁLISIS PROFUNDO (4 minutos)

#### Demostración de la UI
> "[Mostrar la aplicación funcionando] Como pueden ver, la UI es moderna y responsiva."

#### Análisis Técnico de Componentes

**Header con Gradiente**:
```kotlin
Box(
    modifier = Modifier
        .fillMaxWidth()
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.primaryContainer
                )
            )
        )
)
```

> "**Análisis técnico**:
> - **Brush.verticalGradient**: Crea gradiente vertical
> - **MaterialTheme.colorScheme**: Usa colores del tema (soporta modo oscuro)
> - **Modifier chain**: Encadena modificadores de manera declarativa
> - **Recomposición optimizada**: Solo se reconstruye si cambian los colores del tema"

**StateFlow y Recomposición**:
```kotlin
val cursos by viewModel.cursos.collectAsState()

LazyColumn {
    items(cursos) { curso ->
        CursoItem(curso = curso)
    }
}
```

> "**Análisis técnico**:
> - **collectAsState()**: Convierte StateFlow a State de Compose
> - **Recomposición inteligente**: Solo reconstruye items que cambian
> - **LazyColumn**: Renderiza solo items visibles (virtualización)
> - **Key stability**: Compose usa `id` como key para optimización
> 
> **Performance**:
> - LazyColumn renderiza solo ~10-15 items visibles
> - Recomposición granular: Solo cambia lo necesario
> - No hay findViewById ni actualización manual"

**Componente Reutilizable**:
```kotlin
@Composable
fun InfoRow(
    label: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(text = icon)
        Column {
            Text(text = label)
            Text(text = value)
        }
    }
}
```

> "**Análisis técnico**:
> - **Composable function**: Puede usarse en cualquier lugar
> - **Parámetros**: Hace el componente flexible
> - **Modifier pattern**: Permite personalización externa
> - **Reutilizable**: DRY (Don't Repeat Yourself)
> 
> **Ventajas**:
> - Consistencia visual
> - Fácil de mantener
> - Testeable independientemente"

---

### 7. FLUJO COMPLETO DE DATOS - ANÁLISIS PROFUNDO (4 minutos)

#### Demostración del Flujo
> "[Presionar botón Sincronizar y explicar paso a paso]"

#### Flujo Técnico Detallado

**Paso 1: Evento de Usuario**:
```kotlin
// CursosScreen.kt
Button(onClick = { viewModel.sincronizarCursos() })
```
> "El usuario presiona el botón → Se dispara evento onClick → Se llama al ViewModel"

**Paso 2: ViewModel Procesa**:
```kotlin
// CursoViewModel.kt
fun sincronizarCursos() {
    viewModelScope.launch {  // Corrutina en scope del ViewModel
        _isLoading.value = true  // Actualiza estado de carga
        
        val result = repository.sincronizarCursos()  // Llama al Repository
        
        // Maneja resultado
        if (result.isSuccess) {
            val cursosActualizados = repository.getCursosFromLocal()
            _cursos.value = cursosActualizados  // Actualiza estado
            _mensaje.value = result.getOrNull()
        } else {
            _mensaje.value = "Error: ${result.exceptionOrNull()?.message}"
        }
        
        _isLoading.value = false
    }
}
```
> "**Análisis técnico**:
> - `viewModelScope`: Corrutina scope que se cancela cuando ViewModel se destruye
> - `launch`: Lanza corrutina asíncrona
> - Actualización de StateFlow: Dispara recomposición automática
> - Manejo de errores: Captura y muestra al usuario"

**Paso 3: Repository Coordina**:
```kotlin
// CursoRepository.kt
suspend fun sincronizarCursos(): Result<String> {
    deleteAllCursos()  // Operación suspend
    
    val cursosResult = getCursosFromApi()  // Operación suspend
    
    if (cursosResult.isSuccess) {
        saveCursos(cursosResult.getOrNull()!!)  // Operación suspend
    }
    
    return result
}
```
> "**Análisis técnico**:
> - Todas las operaciones son `suspend`: No bloquean hilo principal
> - Secuencial: Una operación espera a la anterior
> - Manejo de errores: Result type hace errores explícitos"

**Paso 4: API Call**:
```kotlin
// Retrofit hace petición HTTP
// LocalApiServer recibe petición
// Lee cursos.json desde assets
// Retorna JSON
// Retrofit deserializa con Gson → List<Curso>
```
> "**Análisis técnico**:
> - Thread pool: Retrofit usa threads de fondo
> - Deserialización: Gson convierte JSON a objetos Kotlin
> - Type-safe: El compilador valida tipos"

**Paso 5: Persistencia**:
```kotlin
// CursoMapper convierte List<Curso> → List<CursoEntity>
// CursoDao.insertAll() guarda en Room
// Room ejecuta SQL en background thread
// SQLite escribe en disco
```
> "**Análisis técnico**:
> - Room ejecuta en background thread automáticamente
> - Transacción: Room agrupa operaciones
> - Persistencia: Datos quedan en disco"

**Paso 6: Actualización de UI**:
```kotlin
// ViewModel actualiza _cursos StateFlow
// Compose detecta cambio
// Recompone CursosScreen
// LazyColumn muestra nuevos items
```
> "**Análisis técnico**:
> - Reactividad: StateFlow notifica cambios
> - Recomposición: Compose reconstruye solo lo necesario
> - Performance: Optimización automática"

---

### 8. CONFIGURACIÓN DE SEGURIDAD DE RED - ANÁLISIS PROFUNDO (2 minutos)

> "Android bloquea HTTP por defecto desde Android 9+ (API 28) por seguridad."

**Problema**:
```
CLEARTEXT communication to 127.0.0.1 not permitted by network security policy
```

**Solución Técnica**:
```xml
<!-- network_security_config.xml -->
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">127.0.0.1</domain>
        <domain includeSubdomains="true">localhost</domain>
    </domain-config>
</network-security-config>
```

> "**Análisis técnico**:
> - `cleartextTrafficPermitted="true"`: Permite HTTP (no HTTPS)
> - Solo para localhost: No afecta seguridad general
> - `includeSubdomains`: Incluye todos los subdominios
> 
> **¿Por qué es seguro?**
> - Solo aplica a localhost (127.0.0.1)
> - No afecta comunicación externa
> - Datos nunca salen del dispositivo
> - Para producción con servidor remoto, usar HTTPS"

---

### 9. MEJORES PRÁCTICAS IMPLEMENTADAS (3 minutos)

#### 1. Separación de Responsabilidades
> "- Cada clase tiene una única responsabilidad
> - Repository: Coordina datos
> - ViewModel: Lógica de negocio
> - UI: Solo presentación"

#### 2. Inmutabilidad
> "- `data class` con `val` (valores inmutables)
> - StateFlow con valores inmutables
> - Previene bugs de estado compartido"

#### 3. Manejo de Errores
> "- `Result<T>` type para errores explícitos
> - Try-catch en puntos críticos
> - Mensajes de error al usuario"

#### 4. Performance
> "- LazyColumn para listas grandes
> - Corrutinas para operaciones asíncronas
> - Room en background threads
> - Recomposición optimizada en Compose"

#### 5. Testabilidad
> "- Cada componente puede probarse independientemente
> - Dependencias inyectadas (fáciles de mockear)
> - Funciones puras donde sea posible"

#### 6. Código Limpio
> "- Nombres descriptivos
> - Funciones pequeñas y enfocadas
> - Comentarios donde es necesario
> - Estructura clara y organizada"

---

### 10. DECISIONES DE DISEÑO Y ALTERNATIVAS (3 minutos)

#### ¿Por qué MVVM y no MVP o MVC?
> "- **MVVM**: Mejor para Compose (reactivo)
> - **MVP**: Más verboso, requiere más código
> - **MVC**: Acoplamiento fuerte entre View y Controller"

#### ¿Por qué Room y no SQLite directo?
> "- **Room**: Type-safe, menos código boilerplate
> - **SQLite directo**: Más código, más propenso a errores
> - Room genera código en compile-time (performance)"

#### ¿Por qué Retrofit y no Volley o OkHttp directo?
> "- **Retrofit**: Type-safe, menos código
> - **Volley**: Más antiguo, menos mantenido
> - **OkHttp directo**: Más código manual"

#### ¿Por qué StateFlow y no LiveData?
> "- **StateFlow**: Parte de Coroutines, mejor con Compose
> - **LiveData**: Más antiguo, menos flexible
> - StateFlow permite operaciones de Flow"

#### ¿Por qué Servidor Local y no MockAPI?
> "- **Servidor Local**: Funciona offline, datos controlados
> - **MockAPI**: Requiere internet, servicio externo
> - Para desarrollo, servidor local es más rápido"

---

### 11. ANÁLISIS DE PERFORMANCE (2 minutos)

#### Optimizaciones Implementadas

**LazyColumn**:
> "- Renderiza solo items visibles (~10-15)
> - Virtualización: No carga todos los items en memoria
> - Scroll suave incluso con miles de items"

**Corrutinas**:
> "- No bloquea UI thread
> - Operaciones en paralelo cuando es posible
> - Cancela automáticamente si ViewModel se destruye"

**Room**:
> "- Queries optimizadas automáticamente
> - Índices en primary keys
> - Transacciones agrupan operaciones"

**Compose**:
> "- Recomposición granular
> - Solo reconstruye lo que cambia
> - Key stability para optimización"

---

### 12. CASOS DE USO Y ESCENARIOS (2 minutos)

#### Escenario 1: Primera Apertura
> "1. App inicia → MainActivity.onCreate()
> 2. Servidor local inicia
> 3. ViewModel carga cursos locales (vacío)
> 4. Usuario presiona sincronizar
> 5. Datos se descargan y guardan
> 6. UI se actualiza automáticamente"

#### Escenario 2: Apertura Subsecuente
> "1. App inicia
> 2. ViewModel carga cursos desde Room
> 3. UI muestra datos inmediatamente (offline)
> 4. Usuario puede sincronizar para actualizar"

#### Escenario 3: Error de Red
> "1. Usuario presiona sincronizar
> 2. API falla (servidor no responde)
> 3. Repository retorna Result.failure
> 4. ViewModel muestra mensaje de error
> 5. UI muestra error al usuario
> 6. Datos locales se mantienen"

---

### 13. EXTENSIBILIDAD Y MEJORAS FUTURAS (2 minutos)

#### Fácil de Extender

**Agregar Nuevo Campo**:
> "1. Agregar campo a `Curso` y `CursoEntity`
> 2. Actualizar Mapper
> 3. Room migra automáticamente (con migración)
> 4. UI muestra nuevo campo"

**Agregar Nueva Pantalla**:
> "1. Crear nuevo Screen en `ui/screen/`
> 2. Crear ViewModel en `ui/viewmodel/`
> 3. Agregar navegación
> 4. Reutilizar Repository existente"

**Agregar Nueva Fuente de Datos**:
> "1. Implementar nueva fuente en `data/`
> 2. Actualizar Repository para usar ambas fuentes
> 3. ViewModel no cambia (abstracción)"

---

### 14. RESUMEN TÉCNICO (2 minutos)

#### Arquitectura Implementada
> "Hemos implementado una arquitectura MVVM completa y profesional:
> - **Separación clara** de responsabilidades
> - **Código limpio** y mantenible
> - **Performance optimizada**
> - **Testeable** y extensible"

#### Tecnologías Clave
> "- **Kotlin Coroutines**: Asincronía moderna
> - **Jetpack Compose**: UI declarativa
> - **Room**: Persistencia type-safe
> - **Retrofit**: Networking type-safe
> - **StateFlow**: Estado reactivo"

#### Logros Técnicos
> "- Arquitectura escalable
> - Código sin acoplamiento fuerte
> - Manejo de errores robusto
> - Performance optimizada
> - Código mantenible y testeable"

---

### 15. PREGUNTAS TÉCNICAS AVANZADAS

**P: ¿Cómo maneja Room las migraciones de base de datos?**
> R: "Room requiere migraciones explícitas cuando cambias el esquema. Se define en `Migration` objects y se pasan al builder. En este proyecto, versión 1 no requiere migración, pero al agregar campos, se incrementa la versión y se define la migración."

**P: ¿Por qué usar `suspend` en lugar de callbacks?**
> R: "Suspend functions son más legibles (código secuencial), manejan errores mejor (try-catch), y se integran perfectamente con corrutinas. Los callbacks crean 'callback hell' y son más difíciles de manejar."

**P: ¿Cómo funciona la recomposición en Compose?**
> R: "Compose rastrea qué State lee cada Composable. Cuando un State cambia, solo se recompone ese Composable y sus hijos. Usa un sistema de 'snapshot' para detectar cambios eficientemente."

**P: ¿Por qué StateFlow necesita `asStateFlow()`?**
> R: "`MutableStateFlow` es mutable (solo ViewModel puede escribir). `asStateFlow()` retorna una versión read-only para la UI. Esto previene que la UI modifique el estado directamente."

**P: ¿Cómo se maneja la concurrencia en Room?**
> R: "Room es thread-safe. Puedes llamar desde cualquier thread, pero Room ejecuta operaciones en background threads automáticamente. Para operaciones múltiples, Room agrupa en transacciones."

---

## 🎤 CONSEJOS PARA LA EXPOSICIÓN TÉCNICA

### Preparación
- ✅ Tener código abierto en IDE para mostrar
- ✅ Preparar diagramas de flujo
- ✅ Tener aplicación funcionando para demostrar
- ✅ Preparar respuestas a preguntas técnicas

### Durante la Exposición
- ✅ **Mostrar código real** mientras explicas
- ✅ **Demostrar funcionamiento** en tiempo real
- ✅ **Explicar decisiones técnicas** y alternativas
- ✅ **Usar diagramas** para flujos complejos
- ✅ **Comparar con alternativas** cuando sea relevante

### Nivel de Detalle
- ✅ Explicar **por qué** además de **qué**
- ✅ Mostrar **código real** del proyecto
- ✅ Explicar **trade-offs** de decisiones
- ✅ Mencionar **mejores prácticas** implementadas

---

## 📊 DIAGRAMA TÉCNICO DE FLUJO COMPLETO

```
┌─────────────────────────────────────────────────────────┐
│                    USUARIO                              │
│              Presiona "Sincronizar"                    │
└────────────────────┬────────────────────────────────────┘
                     │ Evento onClick
                     ▼
┌─────────────────────────────────────────────────────────┐
│              CursosScreen (Compose)                    │
│  - Observa: viewModel.cursos.collectAsState()          │
│  - Llama: viewModel.sincronizarCursos()                │
└────────────────────┬────────────────────────────────────┘
                     │ Método público
                     ▼
┌─────────────────────────────────────────────────────────┐
│            CursoViewModel                              │
│  - viewModelScope.launch { ... }                       │
│  - Actualiza: _isLoading.value = true                  │
│  - Llama: repository.sincronizarCursos()               │
└────────────────────┬────────────────────────────────────┘
                     │ Operación suspend
                     ▼
┌─────────────────────────────────────────────────────────┐
│            CursoRepository                             │
│  1. deleteAllCursos() → CursoDao.deleteAll()          │
│  2. getCursosFromApi() → Retrofit                      │
│  3. saveCursos() → CursoDao.insertAll()               │
└──────┬──────────────────────────────┬──────────────────┘
       │                              │
       ▼                              ▼
┌──────────────┐            ┌──────────────────────┐
│  CursoDao    │            │  CursoApiService    │
│  (Room)      │            │  (Retrofit)         │
│              │            │                      │
│ suspend fun  │            │ suspend fun         │
│ deleteAll()  │            │ getCursos()          │
│ insertAll()  │            │                      │
└──────┬───────┘            └──────────┬───────────┘
       │                              │
       ▼                              ▼
┌──────────────┐            ┌──────────────────────┐
│ SQLite DB    │            │  LocalApiServer      │
│ (Disco)      │            │  (NanoHTTPD)         │
│              │            │                      │
│ DELETE       │            │ GET /cursos          │
│ INSERT       │            │ → Lee cursos.json   │
│              │            │ → Retorna JSON       │
└──────────────┘            └──────────────────────┘
                                     │
                                     ▼
                            ┌──────────────────────┐
                            │  assets/cursos.json  │
                            │  (Archivo local)     │
                            └──────────────────────┘
```

---

**¡Listo para una exposición técnica profunda!** 🚀

Este guion te permitirá realizar un análisis técnico detallado mientras demuestras la aplicación funcionando.

