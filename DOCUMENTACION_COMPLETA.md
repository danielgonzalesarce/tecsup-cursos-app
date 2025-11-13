# Documentación Completa - Aplicación Cursos TECSUP

## 📋 Índice

1. [Descripción General](#descripción-general)
2. [Arquitectura del Proyecto](#arquitectura-del-proyecto)
3. [Estructura de Carpetas y Archivos](#estructura-de-carpetas-y-archivos)
4. [Flujo de Datos](#flujo-de-datos)
5. [Componentes Principales](#componentes-principales)
6. [Tecnologías Utilizadas](#tecnologías-utilizadas)
7. [Configuración y Uso](#configuración-y-uso)

---

## 📱 Descripción General

**Cursos TECSUP** es una aplicación móvil Android desarrollada con Kotlin que permite registrar y visualizar cursos disponibles en el portal académico de TECSUP. La aplicación implementa:

- **Arquitectura MVVM** (Model-View-ViewModel)
- **Persistencia local** con Room Database
- **Consumo de API** con Retrofit
- **Servidor HTTP local** para servir datos desde assets
- **Interfaz moderna** con Jetpack Compose

---

## 🏗️ Arquitectura del Proyecto

La aplicación sigue el patrón **MVVM** (Model-View-ViewModel) con las siguientes capas:

```
┌─────────────────────────────────────────┐
│           UI Layer (Compose)            │
│         CursosScreen.kt                 │
└─────────────────┬─────────────────────┘
                   │
┌──────────────────▼─────────────────────┐
│        ViewModel Layer                  │
│      CursoViewModel.kt                  │
└─────────────────┬─────────────────────┘
                   │
┌──────────────────▼─────────────────────┐
│      Repository Layer                   │
│      CursoRepository.kt                 │
└──────┬──────────────────────┬──────────┘
       │                      │
┌──────▼──────┐      ┌────────▼─────────┐
│  Room DB    │      │  Retrofit API    │
│  (Local)    │      │  (Local Server)  │
└─────────────┘      └──────────────────┘
```

### Separación de Responsabilidades

- **UI (CursosScreen)**: Solo se encarga de mostrar datos y capturar eventos del usuario
- **ViewModel**: Maneja la lógica de negocio y el estado de la UI
- **Repository**: Coordina entre las fuentes de datos (API y Room)
- **Room**: Persistencia local de datos
- **Retrofit**: Consumo de API REST

---

## 📁 Estructura de Carpetas y Archivos

### Estructura Completa del Proyecto

```
evaluacion06Gonzales/
│
├── app/
│   ├── build.gradle.kts              # Configuración del módulo app
│   │
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml   # Configuración de la app Android
│           │
│           ├── assets/
│           │   └── cursos.json       # Datos JSON de cursos (servido por API local)
│           │
│           ├── java/com/tecsup/evaluacion06gonzales/
│           │   │
│           │   ├── MainActivity.kt   # Actividad principal de la aplicación
│           │   │
│           │   ├── data/
│           │   │   ├── model/
│           │   │   │   └── Curso.kt              # Modelo de datos para API
│           │   │   │
│           │   │   ├── local/
│           │   │   │   ├── CursoEntity.kt        # Entidad de Room
│           │   │   │   ├── CursoDao.kt           # DAO (Data Access Object)
│           │   │   │   ├── CursoDatabase.kt      # Base de datos Room
│           │   │   │   └── LocalApiServer.kt     # Servidor HTTP local
│           │   │   │
│           │   │   ├── remote/
│           │   │   │   ├── CursoApiService.kt    # Interfaz de Retrofit
│           │   │   │   └── RetrofitClient.kt     # Cliente Retrofit configurado
│           │   │   │
│           │   │   ├── mapper/
│           │   │   │   └── CursoMapper.kt        # Conversión entre modelos
│           │   │   │
│           │   │   └── repository/
│           │   │       └── CursoRepository.kt    # Repositorio de datos
│           │   │
│           │   ├── di/
│           │   │   └── AppModule.kt              # Módulo de inyección de dependencias
│           │   │
│           │   └── ui/
│           │       ├── screen/
│           │       │   └── CursosScreen.kt       # Pantalla principal (Compose)
│           │       │
│           │       ├── viewmodel/
│           │       │   ├── CursoViewModel.kt     # ViewModel principal
│           │       │   └── CursoViewModelFactory.kt  # Factory para ViewModel
│           │       │
│           │       └── theme/                     # Temas y estilos de Compose
│           │           ├── Color.kt
│           │           ├── Theme.kt
│           │           └── Type.kt
│           │
│           └── res/                               # Recursos Android
│               ├── xml/
│               │   └── network_security_config.xml  # Configuración seguridad red
│               └── [otros recursos: imágenes, strings, etc.]
│
├── gradle/
│   └── libs.versions.toml            # Versiones centralizadas de dependencias
│
├── build.gradle.kts                  # Configuración del proyecto raíz
├── settings.gradle.kts               # Configuración de módulos
├── README.md                         # Documentación básica
├── DOCUMENTACION_COMPLETA.md         # Este archivo
└── GUION_EXPOSICION.md               # Guion para exposición
```

---

## 📄 Descripción Detallada de Archivos

### 1. **MainActivity.kt**
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/MainActivity.kt`

**Propósito**: Punto de entrada de la aplicación Android.

**Funcionalidades**:
- Inicia el servidor HTTP local al crear la actividad
- Configura Jetpack Compose como sistema de UI
- Crea e inyecta el ViewModel en la pantalla
- Detiene el servidor cuando la actividad se destruye

**Código Clave**:
```kotlin
// Inicia servidor local
LocalApiServer.startServer(this)

// Crea ViewModel con Factory
val viewModel: CursoViewModel = viewModel(
    factory = CursoViewModelFactory(
        AppModule.getCursoRepository(this@MainActivity)
    )
)
```

---

### 2. **Curso.kt** (Modelo de Datos)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/model/Curso.kt`

**Propósito**: Representa un curso recibido desde la API.

**Campos**:
- `id: Int` - Identificador único
- `nombre: String` - Nombre del curso
- `docente: String` - Nombre del docente
- `creditos: Int` - Número de créditos
- `ciclo: String` - Ciclo académico

**Uso**: Se usa para deserializar JSON de la API con Gson.

---

### 3. **CursoEntity.kt** (Entidad Room)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/local/CursoEntity.kt`

**Propósito**: Representa un curso almacenado en la base de datos Room.

**Anotaciones**:
- `@Entity(tableName = "cursos")` - Define la tabla
- `@PrimaryKey` - Marca el campo id como clave primaria

**Diferencia con Curso**: Esta es la versión para persistencia local, mientras que `Curso` es para la API.

---

### 4. **CursoDao.kt** (Data Access Object)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/local/CursoDao.kt`

**Propósito**: Define las operaciones de base de datos.

**Métodos**:
- `insertAll(cursos: List<CursoEntity>)` - Inserta o actualiza múltiples cursos
- `getAll(): List<CursoEntity>` - Obtiene todos los cursos
- `deleteAll()` - Elimina todos los cursos

**Anotaciones Room**:
- `@Insert(onConflict = OnConflictStrategy.REPLACE)` - Inserta reemplazando si existe
- `@Query("SELECT * FROM cursos")` - Query SQL personalizado
- `@Query("DELETE FROM cursos")` - Query de eliminación

---

### 5. **CursoDatabase.kt** (Base de Datos Room)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/local/CursoDatabase.kt`

**Propósito**: Define y gestiona la base de datos Room.

**Características**:
- `@Database` - Anotación que define la base de datos
- `entities = [CursoEntity::class]` - Lista de entidades
- `version = 1` - Versión de la base de datos
- Patrón Singleton para una única instancia

**Métodos**:
- `getDatabase(context)` - Obtiene o crea la instancia de la base de datos
- `cursoDao()` - Retorna el DAO para operaciones

---

### 6. **LocalApiServer.kt** (Servidor HTTP Local)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/local/LocalApiServer.kt`

**Propósito**: Servidor HTTP que sirve el archivo JSON desde assets.

**Tecnología**: NanoHTTPD (servidor HTTP ligero)

**Funcionalidades**:
- Inicia servidor en puerto 8080
- Sirve el endpoint `/cursos` con el contenido de `cursos.json`
- Maneja errores y respuestas HTTP apropiadas
- Singleton para una única instancia

**Flujo**:
1. Al iniciar, lee `assets/cursos.json`
2. Responde a peticiones GET en `/cursos`
3. Retorna JSON con headers CORS apropiados

**Métodos Estáticos**:
- `startServer(context)` - Inicia el servidor
- `stopServer()` - Detiene el servidor
- `getBaseUrl()` - Retorna la URL base (`http://127.0.0.1:8080/`)

---

### 7. **CursoApiService.kt** (Interfaz Retrofit)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/remote/CursoApiService.kt`

**Propósito**: Define los endpoints de la API usando Retrofit.

**Endpoint**:
```kotlin
@GET("cursos")
suspend fun getCursos(): List<Curso>
```

**Características**:
- `@GET` - Anotación de Retrofit para método HTTP GET
- `suspend` - Función de corrutina para operaciones asíncronas
- Retorna `List<Curso>` - Lista de cursos deserializados automáticamente

---

### 8. **RetrofitClient.kt** (Cliente Retrofit)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/remote/RetrofitClient.kt`

**Propósito**: Configura y proporciona el cliente Retrofit.

**Configuración**:
- **Base URL**: `http://127.0.0.1:8080/` (servidor local)
- **Converter**: GsonConverterFactory (deserialización JSON)
- **Interceptor**: HttpLoggingInterceptor (logs de peticiones)
- **Timeouts**: 30 segundos para conexión y lectura

**Objeto Singleton**: Una única instancia del cliente Retrofit.

---

### 9. **CursoMapper.kt** (Mapper)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/mapper/CursoMapper.kt`

**Propósito**: Convierte entre `Curso` (API) y `CursoEntity` (Room).

**Métodos**:
- `toEntity(curso: Curso): CursoEntity` - Convierte de API a Room
- `toEntityList(cursos: List<Curso>): List<CursoEntity>` - Convierte lista
- `toCurso(entity: CursoEntity): Curso` - Convierte de Room a API
- `toCursoList(entities: List<CursoEntity>): List<Curso>` - Convierte lista

**Uso**: Permite trabajar con el mismo modelo en diferentes capas.

---

### 10. **CursoRepository.kt** (Repositorio)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/data/repository/CursoRepository.kt`

**Propósito**: Coordina entre API y Room, única fuente de verdad para datos.

**Métodos Principales**:
- `getCursosFromApi()` - Obtiene cursos desde API (Retrofit)
- `getCursosFromLocal()` - Obtiene cursos desde Room
- `saveCursos(cursos)` - Guarda cursos en Room
- `deleteAllCursos()` - Elimina todos los cursos de Room
- `sincronizarCursos()` - **Método principal**: Elimina locales, descarga de API y guarda

**Flujo de Sincronización**:
1. Elimina todos los cursos locales (`deleteAllCursos()`)
2. Descarga cursos desde API (`getCursosFromApi()`)
3. Guarda en Room (`saveCursos()`)
4. Retorna resultado con mensaje

---

### 11. **CursoViewModel.kt** (ViewModel)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/ui/viewmodel/CursoViewModel.kt`

**Propósito**: Maneja la lógica de negocio y el estado de la UI.

**Estados (StateFlow)**:
- `cursos: StateFlow<List<Curso>>` - Lista de cursos a mostrar
- `isLoading: StateFlow<Boolean>` - Estado de carga
- `mensaje: StateFlow<String?>` - Mensajes de confirmación/error

**Métodos**:
- `cargarCursosLocales()` - Carga cursos desde Room al iniciar
- `sincronizarCursos()` - Llama al repositorio para sincronizar
- `limpiarMensaje()` - Limpia el mensaje actual

**Características**:
- Usa `viewModelScope` para corrutinas
- Maneja errores y actualiza estados apropiadamente
- Separa lógica de negocio de la UI

---

### 12. **CursoViewModelFactory.kt** (Factory)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/ui/viewmodel/CursoViewModelFactory.kt`

**Propósito**: Crea instancias de `CursoViewModel` con dependencias inyectadas.

**Uso**: Requerido por Android para crear ViewModels con parámetros.

---

### 13. **CursosScreen.kt** (Pantalla Compose)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/ui/screen/CursosScreen.kt`

**Propósito**: Interfaz de usuario principal con diseño moderno y profesional.

**Componentes Principales**:

1. **Header con Gradiente**:
   - Fondo con gradiente vertical (primary → primaryContainer)
   - Título "Cursos TECSUP" en grande
   - Contador dinámico de cursos disponibles

2. **Botón Sincronizar Mejorado**:
   - Botón grande (56dp de altura) con bordes redondeados
   - Icono de refresh integrado
   - Indicador de carga animado durante sincronización
   - Texto dinámico ("Sincronizando..." / "Sincronizar Cursos")

3. **Mensaje de Confirmación/Error**:
   - Card con bordes redondeados
   - Colores diferenciados (éxito/error)
   - Elevación para destacar

4. **Lista de Cursos**:
   - `LazyColumn` con espaciado de 12dp entre items
   - Cada curso se muestra en una tarjeta moderna

**Composable `CursoItem`** (Diseño Mejorado):
- **Card con elevación**: Sombra y efecto de presión
- **ID del curso**: Badge destacado en la parte superior
- **Nombre del curso**: Título grande y en negrita
- **Información organizada**:
  - Docente con icono 👨‍🏫
  - Ciclo con icono 📅
  - Créditos destacados en badge con icono 💼
- **Dividers**: Separadores visuales entre secciones
- **Componente `InfoRow`**: Reutilizable para mostrar información consistente

**Campos Mostrados** (Según requisitos del examen):
- ✅ **ID**: Badge en la parte superior de cada tarjeta
- ✅ **Nombre**: Título principal del curso
- ✅ **Docente**: Con icono y formato claro
- ✅ **Créditos**: Badge destacado con icono
- ✅ **Ciclo**: Con icono y formato claro

**Estados Observados**:
- `cursos` - Lista a mostrar
- `isLoading` - Muestra/oculta indicador de carga
- `mensaje` - Muestra mensaje de confirmación/error

**Estados de UI**:
- **Cargando**: Spinner grande con texto "Cargando cursos..."
- **Vacío**: Emoji 📚 con mensaje instructivo
- **Con datos**: Lista de tarjetas con información completa

---

### 14. **AppModule.kt** (Inyección de Dependencias)
**Ubicación**: `app/src/main/java/com/tecsup/evaluacion06gonzales/di/AppModule.kt`

**Propósito**: Proporciona instancias de dependencias (patrón Singleton simple).

**Métodos**:
- `getDatabase(context)` - Obtiene instancia de Room Database
- `getCursoDao(context)` - Obtiene DAO
- `getCursoApiService()` - Obtiene servicio Retrofit
- `getCursoRepository(context)` - Obtiene repositorio con dependencias

**Uso**: Centraliza la creación de dependencias.

---

### 15. **cursos.json** (Datos)
**Ubicación**: `app/src/main/assets/cursos.json`

**Propósito**: Archivo JSON con datos de cursos servidos por el API local.

**Formato**:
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

**Modificación**: Puedes editar este archivo para cambiar los cursos disponibles.

---

### 16. **network_security_config.xml** (Configuración de Seguridad de Red)
**Ubicación**: `app/src/main/res/xml/network_security_config.xml`

**Propósito**: Permite comunicación HTTP con el servidor local.

**Configuración**:
- Permite tráfico HTTP (cleartext) con `127.0.0.1` y `localhost`
- Necesario porque Android bloquea HTTP por defecto desde Android 9+
- Resuelve el error "CLEARTEXT communication not permitted"

**Uso**: Referenciado en `AndroidManifest.xml` mediante `android:networkSecurityConfig`

---

### 17. **AndroidManifest.xml**
**Ubicación**: `app/src/main/AndroidManifest.xml`

**Configuraciones**:
- Permiso `INTERNET` - Requerido para Retrofit (aunque sea local)
- `android:usesCleartextTraffic="true"` - Permite HTTP local
- `android:networkSecurityConfig="@xml/network_security_config"` - Configuración de seguridad
- Declaración de `MainActivity` como actividad principal
- Configuración de tema y nombre de la app

---

### 18. **build.gradle.kts** (Módulo App)
**Ubicación**: `app/build.gradle.kts`

**Configuraciones**:
- Plugins: Android, Kotlin, Compose, KAPT
- SDK: minSdk 26, targetSdk 36, compileSdk 36
- Dependencias: Room, Retrofit, Compose, ViewModel, Coroutines, NanoHTTPD

---

## 🔄 Flujo de Datos

### Flujo Completo de Sincronización

```
1. Usuario presiona "Sincronizar"
   ↓
2. CursosScreen → CursoViewModel.sincronizarCursos()
   ↓
3. CursoViewModel → CursoRepository.sincronizarCursos()
   ↓
4. Repository:
   a) deleteAllCursos() → CursoDao.deleteAll()
   b) getCursosFromApi() → RetrofitClient → LocalApiServer
   c) LocalApiServer lee cursos.json desde assets
   d) Retrofit deserializa JSON → List<Curso>
   e) CursoMapper.toEntityList() → List<CursoEntity>
   f) saveCursos() → CursoDao.insertAll()
   ↓
5. Repository retorna Result<String>
   ↓
6. ViewModel actualiza estados:
   - isLoading = false
   - mensaje = "Sincronización exitosa"
   - cursos = getCursosFromLocal()
   ↓
7. CursosScreen observa cambios y actualiza UI
```

### Flujo de Carga Inicial

```
1. App inicia → MainActivity.onCreate()
   ↓
2. LocalApiServer.startServer()
   ↓
3. CursosScreen se compone
   ↓
4. CursoViewModel.init → cargarCursosLocales()
   ↓
5. Repository.getCursosFromLocal() → CursoDao.getAll()
   ↓
6. CursoMapper.toCursoList() → List<Curso>
   ↓
7. ViewModel actualiza cursos StateFlow
   ↓
8. CursosScreen muestra lista (vacía si no hay datos)
```

---

## 🧩 Componentes Principales

### 1. Capa de Datos (Data Layer)

#### Room Database
- **CursoEntity**: Entidad de base de datos
- **CursoDao**: Operaciones CRUD
- **CursoDatabase**: Gestión de la base de datos

#### API (Retrofit)
- **CursoApiService**: Interfaz de endpoints
- **RetrofitClient**: Cliente HTTP configurado
- **LocalApiServer**: Servidor HTTP local

#### Repository
- **CursoRepository**: Coordina API y Room
- **CursoMapper**: Conversión entre modelos

### 2. Capa de Presentación (Presentation Layer)

#### ViewModel
- **CursoViewModel**: Lógica de negocio y estado
- **CursoViewModelFactory**: Factory para creación

#### UI (Compose)
- **CursosScreen**: Pantalla principal
- **CursoItem**: Componente de item de curso

### 3. Capa de Inyección de Dependencias

#### DI Module
- **AppModule**: Proporciona instancias de dependencias

---

## 🛠️ Tecnologías Utilizadas

### Lenguajes y Frameworks
- **Kotlin 2.0.21**: Lenguaje de programación
- **Jetpack Compose**: Framework de UI declarativa
- **Material Design 3**: Sistema de diseño

### Persistencia
- **Room 2.6.1**: Base de datos local
- **KAPT**: Procesador de anotaciones para Room

### Networking
- **Retrofit 2.9.0**: Cliente HTTP
- **Gson 2.10.1**: Serialización JSON
- **OkHttp 4.12.0**: Cliente HTTP subyacente
- **NanoHTTPD 2.3.1**: Servidor HTTP local

### Arquitectura
- **ViewModel**: Gestión de estado y ciclo de vida
- **LiveData/StateFlow**: Observables reactivos
- **Coroutines**: Programación asíncrona

### Android SDK
- **minSdk 26**: Android 8.0 (Oreo)
- **targetSdk 36**: Última versión
- **compileSdk 36**: Compilación con SDK 36

---

## ⚙️ Configuración y Uso

### Requisitos Previos
- Android Studio Hedgehog o superior
- JDK 11 o superior
- Android SDK instalado
- Dispositivo o emulador Android (API 26+)

### Pasos para Abrir en Android Studio

1. **Abrir Proyecto**:
   - File → Open → Seleccionar carpeta `evaluacion06Gonzales`
   - Android Studio sincronizará Gradle automáticamente

2. **Sincronizar Gradle**:
   - Si no se sincroniza automáticamente: File → Sync Project with Gradle Files
   - Esperar a que descargue todas las dependencias

3. **Verificar Configuración**:
   - Verificar que `build.gradle.kts` tenga todas las dependencias
   - Verificar que `libs.versions.toml` tenga las versiones correctas

4. **Ejecutar**:
   - Conectar dispositivo o iniciar emulador
   - Click en Run (▶️) o Shift+F10
   - La app se instalará y ejecutará

### Modificar Datos

1. Editar `app/src/main/assets/cursos.json`
2. Reiniciar la aplicación
3. Presionar "Sincronizar" para cargar nuevos datos

### Estructura de Datos JSON

```json
[
  {
    "id": 1,                    // Entero único
    "nombre": "Nombre del curso", // String
    "docente": "Nombre docente",  // String
    "creditos": 4,               // Entero
    "ciclo": "III"              // String
  }
]
```

---

## 🔍 Puntos Clave de la Implementación

### 1. Servidor HTTP Local
- Se ejecuta dentro de la misma aplicación
- No requiere conexión a internet externa
- Sirve datos desde assets
- Configuración de seguridad de red para permitir HTTP local

### 2. Arquitectura MVVM
- Separación clara de responsabilidades
- ViewModel sobrevive a cambios de configuración
- UI reactiva con StateFlow

### 3. Persistencia Offline
- Room almacena datos localmente
- Funciona sin conexión después de primera sincronización
- Datos persistentes entre sesiones

### 4. Sincronización
- Elimina datos antiguos antes de cargar nuevos
- Maneja errores apropiadamente
- Muestra feedback al usuario

### 5. Inyección de Dependencias
- Patrón Singleton simple
- Facilita testing y mantenimiento
- Centraliza creación de objetos

### 6. Diseño Moderno y Profesional
- Header con gradiente atractivo
- Tarjetas con elevación y sombras
- Iconos para mejor visualización
- Badges destacados para información importante
- Componentes reutilizables (`InfoRow`)
- Todos los campos requeridos visibles y organizados

---

## 📝 Notas Finales

- La aplicación está completamente funcional y lista para usar
- Todos los requisitos del examen están implementados
- El código sigue buenas prácticas de Android
- La arquitectura es escalable y mantenible

## 🎨 Mejoras de Diseño Implementadas

### Diseño Moderno y Profesional

La aplicación implementa un diseño mejorado que incluye:

1. **Header con Gradiente**:
   - Fondo con gradiente vertical usando Material Design 3
   - Título grande y contador dinámico de cursos
   - Colores consistentes con el tema

2. **Botón de Sincronización Mejorado**:
   - Altura de 56dp para mejor accesibilidad
   - Icono de refresh integrado
   - Indicador de carga animado
   - Texto dinámico según estado
   - Bordes redondeados (12dp)

3. **Tarjetas de Cursos**:
   - Elevación de 4dp con efecto de presión
   - Bordes redondeados de 16dp
   - Espaciado interno de 20dp
   - Organización clara de información

4. **Campos Mostrados**:
   - **ID**: Badge destacado en primaryContainer
   - **Nombre**: Título grande y en negrita
   - **Docente**: Con icono y formato claro
   - **Ciclo**: Con icono y formato claro
   - **Créditos**: Badge destacado en primary color

5. **Componentes Reutilizables**:
   - `InfoRow`: Componente para mostrar información consistente
   - Iconos integrados para mejor UX

6. **Estados Mejorados**:
   - Estado vacío con emoji y mensaje claro
   - Estado de carga con spinner grande
   - Mensajes de confirmación/error con colores diferenciados

---

## 🔒 Configuración de Seguridad de Red

### Problema Resuelto

Android bloquea comunicación HTTP (cleartext) por defecto desde Android 9+ para mejorar la seguridad. Esto causaba el error:
```
CLEARTEXT communication to 127.0.0.1 not permitted by network security policy
```

### Solución Implementada

1. **network_security_config.xml**:
   - Permite tráfico HTTP con `127.0.0.1` y `localhost`
   - Configuración específica para el servidor local

2. **AndroidManifest.xml**:
   - `android:usesCleartextTraffic="true"` - Permite HTTP
   - `android:networkSecurityConfig="@xml/network_security_config"` - Referencia la configuración

Esta solución permite que el servidor HTTP local funcione correctamente sin afectar la seguridad general de la aplicación.

---

**Última actualización**: Diciembre 2024  
**Versión**: 1.1 (Diseño Mejorado)  
**Autor**: Desarrollado para examen práctico TECSUP

