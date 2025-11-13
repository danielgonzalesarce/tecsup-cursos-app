# Guion de Exposición Detallada - Estructura de Carpetas y Archivos
## Aplicación Cursos TECSUP

## 🎯 Objetivo de la Exposición
Explicar de manera detallada la estructura del proyecto, la organización de carpetas y archivos, y cómo cada componente contribuye al funcionamiento de la aplicación.

**Duración estimada**: 15-20 minutos

---

## 📋 Estructura de la Exposición

### 1. INTRODUCCIÓN (2 minutos)

#### Saludo y Presentación
> "Buenos días/tardes. Mi nombre es [Tu Nombre] y hoy les presentaré la **estructura completa** del proyecto de la aplicación Cursos TECSUP. Voy a explicar cómo está organizado el código, qué hace cada carpeta y cada archivo importante."

#### Contexto del Proyecto
> "Esta es una aplicación Android desarrollada con Kotlin que sigue la arquitectura MVVM. El proyecto está organizado de manera profesional para facilitar el mantenimiento y la escalabilidad."

#### Objetivo de la Exposición
> "En esta exposición veremos:
> - La estructura completa de carpetas del proyecto
> - La función de cada carpeta principal
> - Los archivos más importantes y su propósito
> - Cómo se relacionan los componentes entre sí"

---

### 2. VISIÓN GENERAL DE LA ESTRUCTURA (3 minutos)

#### Mostrar Estructura Raíz
> "Empecemos por la estructura principal del proyecto. En la raíz tenemos varios archivos y carpetas importantes."

**Mostrar en pantalla/IDE**:

```
evaluacion06Gonzales/
├── app/                    # Módulo principal de la aplicación
├── gradle/                 # Configuración de Gradle
├── build.gradle.kts        # Configuración del proyecto
├── settings.gradle.kts     # Configuración de módulos
├── README.md              # Documentación principal
└── DOCUMENTACION_COMPLETA.md  # Documentación técnica
```

#### Explicar Archivos Raíz
> "En la raíz tenemos:
> 
> - **`build.gradle.kts`**: Configuración del proyecto raíz, define plugins y repositorios comunes
> - **`settings.gradle.kts`**: Define qué módulos incluir en el proyecto (en este caso solo 'app')
> - **`README.md`**: Documentación básica del proyecto
> - **`DOCUMENTACION_COMPLETA.md`**: Documentación técnica detallada
> - **`gradle/`**: Contiene el wrapper de Gradle y archivos de configuración de versiones"

---

### 3. CARPETA `app/` - MÓDULO PRINCIPAL (5 minutos)

#### Introducción al Módulo App
> "La carpeta `app/` es el corazón de nuestra aplicación. Contiene todo el código fuente, recursos y configuraciones específicas de la app."

**Mostrar estructura**:
```
app/
├── build.gradle.kts        # Configuración del módulo app
├── src/                    # Código fuente
│   ├── main/              # Código principal
│   ├── androidTest/       # Tests de instrumentación
│   └── test/              # Tests unitarios
└── proguard-rules.pro     # Reglas de ProGuard
```

#### Explicar `build.gradle.kts`
> "El archivo `app/build.gradle.kts` es crucial. Aquí definimos:
> - **Plugins**: Android, Kotlin, Compose, KAPT
> - **Configuración del SDK**: minSdk 26, targetSdk 36
> - **Dependencias**: Room, Retrofit, Compose, ViewModel, Coroutines, NanoHTTPD
> 
> Este archivo le dice a Gradle cómo compilar nuestra aplicación."

**Mostrar código relevante** (opcional):
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt")
}

dependencies {
    // Room
    implementation(libs.androidx.room.runtime)
    // Retrofit
    implementation(libs.retrofit)
    // Compose
    implementation(libs.androidx.compose.material3)
}
```

---

### 4. CARPETA `src/main/` - CÓDIGO PRINCIPAL (8 minutos)

#### Estructura de `src/main/`
> "Dentro de `src/main/` tenemos tres partes principales: código Java/Kotlin, recursos y assets."

**Mostrar estructura completa**:
```
src/main/
├── java/com/tecsup/evaluacion06gonzales/  # Código Kotlin
├── res/                                    # Recursos Android
└── assets/                                 # Archivos de datos
```

---

#### 4.1. CARPETA `java/` - CÓDIGO KOTLIN

> "La carpeta `java/` contiene todo nuestro código Kotlin, organizado por paquetes siguiendo la arquitectura MVVM."

**Mostrar estructura de paquetes**:
```
java/com/tecsup/evaluacion06gonzales/
├── MainActivity.kt              # Punto de entrada
├── data/                        # Capa de datos
│   ├── model/                  # Modelos de datos
│   ├── local/                  # Room Database
│   ├── remote/                 # Retrofit API
│   ├── mapper/                 # Conversión de modelos
│   └── repository/             # Repositorio
├── di/                         # Inyección de dependencias
└── ui/                         # Capa de presentación
    ├── screen/                 # Pantallas Compose
    ├── viewmodel/              # ViewModels
    └── theme/                  # Temas y estilos
```

---

#### **MainActivity.kt** - Punto de Entrada
> "Empecemos con `MainActivity.kt`, el punto de entrada de nuestra aplicación.
> 
> Este archivo:
> - Hereda de `ComponentActivity` para usar Compose
> - Inicia el servidor HTTP local al crear la actividad
> - Configura la UI con Jetpack Compose
> - Crea e inyecta el ViewModel
> - Detiene el servidor cuando se destruye la actividad"

**Mostrar código clave**:
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    // Inicia servidor HTTP local
    LocalApiServer.startServer(this)
    
    // Configura Compose y ViewModel
    setContent {
        val viewModel: CursoViewModel = viewModel(
            factory = CursoViewModelFactory(...)
        )
        CursosScreen(viewModel = viewModel)
    }
}
```

---

#### **CARPETA `data/`** - Capa de Datos

> "La carpeta `data/` contiene toda la lógica relacionada con datos. Está dividida en subcarpetas según su función."

##### **`data/model/`** - Modelos de Datos
> "En `data/model/` tenemos `Curso.kt`:
> - Representa un curso recibido desde la API
> - Usa anotaciones `@SerializedName` para mapear JSON
> - Campos: id, nombre, docente, creditos, ciclo
> - Se usa para deserializar respuestas de Retrofit"

**Mostrar código**:
```kotlin
data class Curso(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("docente") val docente: String,
    @SerializedName("creditos") val creditos: Int,
    @SerializedName("ciclo") val ciclo: String
)
```

---

##### **`data/local/`** - Persistencia Local (Room)

> "La carpeta `data/local/` contiene todo lo relacionado con Room Database."

**Archivos en esta carpeta**:

1. **`CursoEntity.kt`**:
   > "Define cómo se almacenan los cursos en la base de datos:
   > - Anotación `@Entity` define la tabla 'cursos'
   > - `@PrimaryKey` marca el campo id
   > - Misma estructura que `Curso` pero para persistencia"

2. **`CursoDao.kt`**:
   > "Data Access Object - Define las operaciones de base de datos:
   > - `@Dao` marca la interfaz
   > - `insertAll()`: Inserta o actualiza cursos
   > - `getAll()`: Obtiene todos los cursos
   > - `deleteAll()`: Elimina todos los cursos
   > - Todas son funciones `suspend` para usar con corrutinas"

**Mostrar código**:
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

3. **`CursoDatabase.kt`**:
   > "Define la base de datos Room:
   > - Anotación `@Database` con entidades y versión
   > - Patrón Singleton para una única instancia
   > - Método `getDatabase()` crea o retorna la instancia"

4. **`LocalApiServer.kt`**:
   > "Servidor HTTP local usando NanoHTTPD:
   > - Se ejecuta en el puerto 8080
   > - Sirve el archivo JSON desde assets
   > - Responde a peticiones GET en `/cursos`
   > - Singleton para una única instancia"

---

##### **`data/remote/`** - API (Retrofit)

> "La carpeta `data/remote/` contiene la configuración de Retrofit."

**Archivos**:

1. **`CursoApiService.kt`**:
   > "Interfaz que define los endpoints de la API:
   > - `@GET("cursos")` define el endpoint
   > - Función `suspend` para corrutinas
   > - Retorna `List<Curso>` deserializado automáticamente"

**Mostrar código**:
```kotlin
interface CursoApiService {
    @GET("cursos")
    suspend fun getCursos(): List<Curso>
}
```

2. **`RetrofitClient.kt`**:
   > "Configura el cliente Retrofit:
   > - URL base: `http://127.0.0.1:8080/`
   > - Converter: Gson para deserialización
   > - Interceptor: Para logging
   > - Timeouts configurados
   > - Objeto Singleton"

---

##### **`data/mapper/`** - Conversión de Modelos

> "`CursoMapper.kt` convierte entre `Curso` (API) y `CursoEntity` (Room):
> - `toEntity()`: Convierte de API a Room
> - `toCurso()`: Convierte de Room a API
> - Métodos para listas también"

**Propósito**: "Permite trabajar con el mismo modelo en diferentes capas sin acoplamiento."

---

##### **`data/repository/`** - Repositorio

> "`CursoRepository.kt` es la única fuente de verdad para datos:
> - Coordina entre API (Retrofit) y Room
> - Método principal: `sincronizarCursos()`
> - Maneja la lógica de sincronización:
>   1. Elimina datos locales
>   2. Descarga desde API
>   3. Guarda en Room"

**Mostrar flujo**:
```kotlin
suspend fun sincronizarCursos(): Result<String> {
    deleteAllCursos()              // 1. Eliminar locales
    val cursos = getCursosFromApi() // 2. Descargar API
    saveCursos(cursos)              // 3. Guardar en Room
    return Result.success(...)
}
```

---

#### **CARPETA `di/`** - Inyección de Dependencias

> "`AppModule.kt` proporciona instancias de dependencias:
> - Patrón Singleton simple
> - Métodos para obtener Database, DAO, API Service, Repository
> - Centraliza la creación de objetos"

**Propósito**: "Facilita el testing y el mantenimiento al centralizar la creación de dependencias."

---

#### **CARPETA `ui/`** - Capa de Presentación

> "La carpeta `ui/` contiene toda la interfaz de usuario."

##### **`ui/screen/`** - Pantallas

> "`CursosScreen.kt` es la pantalla principal:
> - Usa Jetpack Compose
> - Observa estados del ViewModel con `collectAsState()`
> - Componentes:
>   - Header con gradiente
>   - Botón de sincronización
>   - Mensajes de confirmación/error
>   - Lista de cursos con `LazyColumn`
> - Componente `CursoItem` para cada curso
> - Componente `InfoRow` reutilizable"

**Mostrar estructura del componente**:
```kotlin
@Composable
fun CursosScreen(viewModel: CursoViewModel) {
    val cursos by viewModel.cursos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    // Header con gradiente
    // Botón sincronizar
    // Lista de cursos
}
```

##### **`ui/viewmodel/`** - ViewModels

1. **`CursoViewModel.kt`**:
   > "Maneja la lógica de negocio y estado:
   > - Estados: `cursos`, `isLoading`, `mensaje` (StateFlow)
   > - Métodos: `sincronizarCursos()`, `cargarCursosLocales()`
   > - Usa `viewModelScope` para corrutinas
   > - Separa lógica de negocio de la UI"

2. **`CursoViewModelFactory.kt`**:
   > "Factory para crear ViewModel con dependencias:
   > - Requerido por Android para ViewModels con parámetros
   > - Implementa `ViewModelProvider.Factory`"

##### **`ui/theme/`** - Temas

> "Contiene archivos de tema de Compose:
> - `Color.kt`: Paleta de colores
> - `Theme.kt`: Configuración del tema
> - `Type.kt`: Tipografía"

---

### 5. CARPETA `res/` - RECURSOS ANDROID (3 minutos)

> "La carpeta `res/` contiene recursos estáticos de Android."

**Estructura**:
```
res/
├── xml/
│   └── network_security_config.xml  # Configuración seguridad red
├── values/
│   ├── strings.xml                  # Strings de la app
│   ├── colors.xml                   # Colores
│   └── themes.xml                   # Temas XML
├── drawable/                        # Drawables
└── mipmap-*/                        # Iconos de la app
```

#### Archivos Importantes

1. **`xml/network_security_config.xml`**:
   > "Permite comunicación HTTP con localhost:
   > - Necesario porque Android bloquea HTTP por defecto
   > - Resuelve el error 'CLEARTEXT communication not permitted'
   > - Referenciado en AndroidManifest.xml"

2. **`values/strings.xml`**:
   > "Contiene strings de la aplicación:
   > - Nombre de la app: 'Cursos TECSUP'"

3. **`AndroidManifest.xml`**:
   > "Configuración principal de Android:
   > - Permisos (INTERNET)
   > - Declaración de MainActivity
   > - Configuración de seguridad de red
   > - Tema y nombre de la app"

---

### 6. CARPETA `assets/` - ARCHIVOS DE DATOS (2 minutos)

> "La carpeta `assets/` contiene archivos que se incluyen en el APK."

**Archivo**: `cursos.json`
> "Contiene los datos de cursos en formato JSON:
> - Servido por el servidor HTTP local
> - Estructura con id, nombre, docente, creditos, ciclo
> - Puede modificarse para cambiar los datos disponibles"

**Mostrar ejemplo**:
```json
[
  {
    "id": 1,
    "nombre": "Desarrollo de Aplicaciones Móviles",
    "docente": "Juan Gómez",
    "creditos": 4,
    "ciclo": "III"
  }
]
```

---

### 7. CARPETA `gradle/` - CONFIGURACIÓN GRADLE (2 minutos)

> "La carpeta `gradle/` contiene configuración de Gradle."

**Estructura**:
```
gradle/
├── libs.versions.toml    # Versiones centralizadas
└── wrapper/              # Gradle wrapper
```

#### **`libs.versions.toml`**
> "Archivo de versiones centralizadas:
> - Define versiones de todas las dependencias
> - Facilita actualizaciones
> - Secciones: [versions], [libraries], [plugins]
> - Referenciado en build.gradle.kts"

**Mostrar ejemplo**:
```toml
[versions]
room = "2.6.1"
retrofit = "2.9.0"
kotlin = "2.0.21"

[libraries]
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
```

---

### 8. FLUJO DE RELACIONES ENTRE ARCHIVOS (3 minutos)

#### Diagrama de Flujo
> "Ahora veamos cómo se relacionan los archivos cuando el usuario presiona 'Sincronizar'."

**Flujo paso a paso**:

1. **UI → ViewModel**:
   > "`CursosScreen.kt` llama a `viewModel.sincronizarCursos()`
   > - El ViewModel está en `ui/viewmodel/CursoViewModel.kt`"

2. **ViewModel → Repository**:
   > "`CursoViewModel.kt` llama a `repository.sincronizarCursos()`
   > - El Repository está en `data/repository/CursoRepository.kt`"

3. **Repository → DAO**:
   > "`CursoRepository.kt` llama a `dao.deleteAll()`
   > - El DAO está en `data/local/CursoDao.kt`"

4. **Repository → API**:
   > "`CursoRepository.kt` llama a `apiService.getCursos()`
   > - El API Service está en `data/remote/CursoApiService.kt`
   > - RetrofitClient está en `data/remote/RetrofitClient.kt`"

5. **API → Servidor Local**:
   > "Retrofit hace petición HTTP a `http://127.0.0.1:8080/cursos`
   > - El servidor está en `data/local/LocalApiServer.kt`
   > - Lee `assets/cursos.json`"

6. **Repository → Mapper**:
   > "`CursoRepository.kt` usa `CursoMapper.toEntityList()`
   > - El Mapper está en `data/mapper/CursoMapper.kt`
   > - Convierte `List<Curso>` a `List<CursoEntity>`"

7. **Repository → DAO**:
   > "`CursoRepository.kt` llama a `dao.insertAll()`
   > - Guarda en Room Database"

8. **ViewModel → UI**:
   > "`CursoViewModel.kt` actualiza `cursos` StateFlow
   > - `CursosScreen.kt` observa y actualiza la UI"

---

### 9. ORGANIZACIÓN POR CAPAS (2 minutos)

#### Arquitectura MVVM
> "El proyecto está organizado siguiendo MVVM en tres capas principales:"

**Capa de Datos** (`data/`):
> "- Modelos: `model/`
> - Persistencia: `local/`
> - API: `remote/`
> - Conversión: `mapper/`
> - Coordinación: `repository/`"

**Capa de Presentación** (`ui/`):
> "- Pantallas: `screen/`
> - ViewModels: `viewmodel/`
> - Temas: `theme/`"

**Capa de Inyección** (`di/`):
> "- Módulo: `AppModule.kt`"

**Ventajas de esta organización**:
> "- Separación clara de responsabilidades
> - Fácil de navegar y encontrar código
> - Escalable para agregar nuevas funcionalidades
> - Testeable (cada capa puede probarse independientemente)"

---

### 10. ARCHIVOS DE CONFIGURACIÓN IMPORTANTES (2 minutos)

#### Archivos Clave para el Funcionamiento

1. **`.gitignore`**:
   > "Define qué archivos NO subir a Git:
   > - Archivos compilados (`build/`)
   > - Configuración local (`local.properties`)
   > - Archivos de IDE (`.idea/`)"

2. **`gradle.properties`**:
   > "Propiedades de Gradle:
   > - Configuración de JVM
> - Opciones de compilación"

3. **`proguard-rules.pro`**:
   > "Reglas de ProGuard para ofuscar código en release"

---

### 11. RESUMEN Y PREGUNTAS (2 minutos)

#### Resumen de la Estructura
> "En resumen, el proyecto está organizado de manera profesional:
> 
> **Raíz**: Configuración del proyecto y documentación
> 
> **app/**: Módulo principal con todo el código
> 
> **src/main/java/**: Código Kotlin organizado por capas:
> - `data/`: Lógica de datos (Room, Retrofit, Repository)
> - `di/`: Inyección de dependencias
> - `ui/`: Interfaz de usuario (Compose, ViewModel)
> 
> **src/main/res/**: Recursos Android (XML, valores, drawables)
> 
> **src/main/assets/**: Archivos de datos (JSON)
> 
> **gradle/**: Configuración de versiones"

#### Ventajas de esta Estructura
> "- **Clara separación de responsabilidades**
> - **Fácil de navegar** - Cada archivo tiene su lugar
> - **Escalable** - Fácil agregar nuevas funcionalidades
> - **Mantenible** - Código organizado y documentado
> - **Testeable** - Cada componente puede probarse independientemente"

---

### 12. PREGUNTAS FRECUENTES PREPARADAS

**P: ¿Por qué separar `Curso` y `CursoEntity`?**
> R: "Son modelos diferentes para diferentes propósitos:
> - `Curso`: Para deserializar JSON de la API
> - `CursoEntity`: Para persistencia en Room
> - El Mapper convierte entre ellos, manteniendo las capas desacopladas"

**P: ¿Por qué usar un servidor HTTP local?**
> R: "Permite que la aplicación funcione completamente offline sin depender de servicios externos. Los datos están en `assets/cursos.json` y se sirven localmente."

**P: ¿Cómo se relacionan ViewModel y Repository?**
> R: "El ViewModel contiene la lógica de negocio y estado de la UI. El Repository coordina las fuentes de datos (API y Room). El ViewModel llama al Repository, nunca accede directamente a Room o Retrofit."

**P: ¿Qué hace el archivo `network_security_config.xml`?**
> R: "Permite comunicación HTTP con localhost. Android bloquea HTTP por defecto desde Android 9+, y este archivo configura una excepción para nuestro servidor local."

**P: ¿Por qué usar `libs.versions.toml`?**
> R: "Centraliza las versiones de dependencias. Facilita actualizaciones y mantiene consistencia en todo el proyecto."

---

## 🎤 CONSEJOS PARA LA EXPOSICIÓN

### Antes de Empezar
- ✅ Abrir Android Studio con el proyecto cargado
- ✅ Tener la vista de Project Explorer visible
- ✅ Navegar por los archivos mientras explicas
- ✅ Tener código relevante preparado para mostrar

### Durante la Exposición
- ✅ **Navegar por las carpetas** mientras explicas
- ✅ **Abrir archivos** para mostrar código cuando sea relevante
- ✅ **Usar diagramas** si es posible (pizarra o pantalla)
- ✅ **Mostrar relaciones** entre archivos
- ✅ **Explicar el propósito** de cada componente

### Herramientas Útiles
- **Android Studio**: Para navegar código
- **Diagrama de flujo**: Para mostrar relaciones
- **Pizarra**: Para dibujar arquitectura
- **Capturas de pantalla**: De la estructura de carpetas

### Tiempo Sugerido por Sección
- Introducción: 2 min
- Visión general: 3 min
- Carpeta app/: 5 min
- Código principal: 8 min
- Recursos: 3 min
- Assets: 2 min
- Gradle: 2 min
- Flujo de relaciones: 3 min
- Organización: 2 min
- Configuración: 2 min
- Resumen: 2 min
- **Total**: ~34 minutos (ajustar según tiempo disponible)

---

## 📊 DIAGRAMA DE ESTRUCTURA PARA REFERENCIA

```
evaluacion06Gonzales/
│
├── 📁 app/                          # Módulo principal
│   ├── 📄 build.gradle.kts         # Configuración del módulo
│   └── 📁 src/
│       ├── 📁 main/                # Código principal
│       │   ├── 📁 java/            # Código Kotlin
│       │   │   └── com/tecsup/evaluacion06gonzales/
│       │   │       ├── 📄 MainActivity.kt
│       │   │       ├── 📁 data/    # Capa de datos
│       │   │       │   ├── 📁 model/       → Curso.kt
│       │   │       │   ├── 📁 local/      → Room (Entity, Dao, Database)
│       │   │       │   ├── 📁 remote/      → Retrofit (Service, Client)
│       │   │       │   ├── 📁 mapper/      → CursoMapper.kt
│       │   │       │   └── 📁 repository/   → CursoRepository.kt
│       │   │       ├── 📁 di/      # Inyección
│       │   │       │   └── AppModule.kt
│       │   │       └── 📁 ui/      # Presentación
│       │   │           ├── 📁 screen/      → CursosScreen.kt
│       │   │           ├── 📁 viewmodel/    → ViewModel, Factory
│       │   │           └── 📁 theme/        → Color, Theme, Type
│       │   ├── 📁 res/             # Recursos Android
│       │   │   ├── 📁 xml/         → network_security_config.xml
│       │   │   ├── 📁 values/      → strings.xml, colors.xml
│       │   │   └── 📁 drawable/    → Iconos, imágenes
│       │   └── 📁 assets/          # Archivos de datos
│       │       └── cursos.json
│       ├── 📁 androidTest/         # Tests de instrumentación
│       └── 📁 test/                # Tests unitarios
│
├── 📁 gradle/                      # Configuración Gradle
│   └── libs.versions.toml         # Versiones centralizadas
│
├── 📄 build.gradle.kts             # Configuración proyecto
├── 📄 settings.gradle.kts         # Configuración módulos
└── 📄 README.md                   # Documentación
```

---

**¡Buena suerte con tu exposición!** 🚀

Este guion te ayudará a explicar de manera clara y detallada la estructura completa del proyecto.

