# Guion de Exposición - Aplicación Cursos TECSUP

## 🎯 Objetivo de la Exposición
Demostrar el funcionamiento completo de la aplicación móvil "Cursos TECSUP", explicando la arquitectura MVVM, integración de Room y Retrofit, y el servidor HTTP local.

**Duración estimada**: 10-15 minutos

---

## 📋 Estructura de la Exposición

### 1. INTRODUCCIÓN (1 minuto)

#### Saludo y Presentación
> "Buenos días/tardes. Mi nombre es [Tu Nombre] y hoy presentaré la aplicación **Cursos TECSUP**, desarrollada para el examen práctico de laboratorio."

#### Contexto del Proyecto
> "Esta aplicación móvil permite registrar y visualizar cursos disponibles en el portal académico de TECSUP. Fue desarrollada usando Kotlin, Jetpack Compose, Room y Retrofit, siguiendo la arquitectura MVVM."

#### Tecnologías Utilizadas
> "Las tecnologías principales son:
> - **Kotlin** como lenguaje de programación
> - **Jetpack Compose** para la interfaz de usuario
> - **Room** para persistencia local de datos
> - **Retrofit** para consumo de API REST
> - **Arquitectura MVVM** para organización del código"

---

### 2. DEMOSTRACIÓN DE LA APLICACIÓN (3-4 minutos)

#### Apertura de la App
> "Voy a ejecutar la aplicación en el emulador/dispositivo."

**Acciones**:
- Abrir Android Studio
- Ejecutar la aplicación
- Mostrar la pantalla inicial

#### Explicación de la Interfaz
> "Como pueden ver, la aplicación tiene un diseño moderno y profesional:
> - Un **header con gradiente** que muestra el título 'Cursos TECSUP' y un contador de cursos
> - Un **botón grande de sincronización** con icono de refresh en la parte superior
> - Una lista vacía inicialmente con un mensaje instructivo y emoji (porque aún no hemos sincronizado datos)
> - El diseño sigue Material Design 3 con colores consistentes y espaciado adecuado"

#### Proceso de Sincronización
> "Ahora voy a presionar el botón 'Sincronizar'. Este botón realiza tres acciones:
> 1. **Elimina** todos los datos locales almacenados
> 2. **Descarga** nuevos cursos desde la API
> 3. **Guarda** los cursos en la base de datos local"

**Acciones**:
- Presionar botón "Sincronizar"
- Mostrar indicador de carga
- Esperar a que aparezcan los cursos

#### Resultado de la Sincronización
> "Perfecto. Como pueden ver:
> - Apareció un **mensaje de confirmación** en una tarjeta destacada indicando que se sincronizaron los cursos exitosamente
> - El contador en el header se actualizó mostrando '5 cursos disponibles'
> - La lista ahora muestra 5 cursos en **tarjetas modernas** con diseño profesional
> 
> Cada tarjeta muestra **todos los campos requeridos**:
> - **ID del curso**: Badge destacado en la parte superior
> - **Nombre del curso**: Título grande y en negrita
> - **Docente**: Con icono 👨‍🏫 y formato claro
> - **Ciclo académico**: Con icono 📅
> - **Créditos**: Badge destacado con icono 💼 en la parte derecha
> 
> El diseño incluye:
> - Elevación y sombras para dar profundidad
> - Dividers para separar secciones
> - Colores consistentes con Material Design 3
> - Espaciado adecuado para mejor legibilidad"

**Acciones**:
- Desplazarse por la lista
- Mostrar diferentes cursos destacando cada campo
- Explicar el diseño mejorado y la organización de la información

---

### 3. ARQUITECTURA Y COMPONENTES (4-5 minutos)

#### Introducción a MVVM
> "La aplicación sigue la arquitectura **MVVM** (Model-View-ViewModel), que separa el código en tres capas principales."

#### Capa de Vista (View)
> "La **capa de Vista** está representada por `CursosScreen.kt`, que usa Jetpack Compose.
> 
> Esta pantalla implementa un **diseño moderno y profesional**:
> - Header con gradiente para impacto visual
> - Botón de sincronización mejorado con iconos y estados
> - Tarjetas de cursos con elevación y diseño organizado
> - Componente reutilizable `InfoRow` para consistencia
> - Manejo de estados (cargando, vacío, con datos)
> 
> La pantalla:
> - Solo se encarga de **mostrar** datos de manera atractiva
> - **Captura** eventos del usuario (como presionar el botón)
> - **Observa** cambios en el ViewModel mediante StateFlow
> - **Muestra todos los campos requeridos** (ID, nombre, docente, créditos, ciclo)
> - No contiene lógica de negocio"

**Mostrar código** (opcional):
```kotlin
// CursosScreen solo observa estados
val cursos by viewModel.cursos.collectAsState()
val isLoading by viewModel.isLoading.collectAsState()

// Diseño mejorado con gradiente y componentes modernos
Box(
    modifier = Modifier.background(
        brush = Brush.verticalGradient(...)
    )
)
```

#### Capa de ViewModel
> "El **ViewModel** (`CursoViewModel.kt`) contiene la lógica de negocio:
> 
> - Maneja el **estado** de la aplicación (cursos, carga, mensajes)
> - Expone **métodos** que la UI puede llamar (como sincronizarCursos)
> - Usa **corrutinas** para operaciones asíncronas
> - Se comunica con el **Repository** para obtener datos"

**Mostrar código** (opcional):
```kotlin
fun sincronizarCursos() {
    viewModelScope.launch {
        val result = repository.sincronizarCursos()
        // Actualiza estados
    }
}
```

#### Capa de Datos (Repository)
> "El **Repository** (`CursoRepository.kt`) es la única fuente de verdad para datos:
> 
> - Coordina entre **dos fuentes**: API (Retrofit) y Base de datos local (Room)
> - Implementa la lógica de **sincronización**
> - Abstrae los detalles de dónde vienen los datos"

**Mostrar flujo**:
> "Cuando llamamos a sincronizarCursos():
> 1. Primero elimina datos locales
> 2. Luego descarga desde la API
> 3. Finalmente guarda en Room"

---

### 4. IMPLEMENTACIÓN DE ROOM (2-3 minutos)

#### Entidad de Room
> "Para la persistencia local, usamos **Room Database**.
> 
> La entidad `CursoEntity` representa cómo se almacenan los cursos:
> - Tiene los mismos campos que el modelo de API
> - Usa anotaciones de Room como `@Entity` y `@PrimaryKey`
> - Se mapea automáticamente a una tabla SQLite"

**Mostrar código**:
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

#### DAO (Data Access Object)
> "El `CursoDao` define las operaciones de base de datos:
> 
> - `insertAll()`: Inserta o actualiza cursos
> - `getAll()`: Obtiene todos los cursos
> - `deleteAll()`: Elimina todos los cursos
> 
> Estas operaciones son **suspend functions** que se ejecutan en corrutinas."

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

#### Base de Datos
> "`CursoDatabase` es la clase que gestiona la base de datos:
> - Usa patrón **Singleton** para una única instancia
> - Se crea automáticamente la primera vez que se usa
> - Room genera el código SQLite automáticamente"

---

### 5. IMPLEMENTACIÓN DE RETROFIT (2-3 minutos)

#### Servidor HTTP Local
> "Para este proyecto, implementé un **servidor HTTP local** usando NanoHTTPD.
> 
> ¿Por qué un servidor local?
> - No requiere conexión a internet externa
> - Los datos están en el archivo `cursos.json` en assets
> - Funciona completamente offline"

**Explicar funcionamiento**:
> "El servidor:
> - Se inicia automáticamente al abrir la app
> - Escucha en el puerto 8080
> - Responde a peticiones GET en `/cursos`
> - Lee el archivo JSON desde assets y lo sirve"

#### Interfaz de Retrofit
> "La interfaz `CursoApiService` define el endpoint:
> 
> ```kotlin
> interface CursoApiService {
>     @GET("cursos")
>     suspend fun getCursos(): List<Curso>
> }
> ```
> 
> Retrofit automáticamente:
> - Hace la petición HTTP GET
> - Deserializa el JSON usando Gson
> - Retorna una lista de objetos Curso"

#### Cliente Retrofit
> "`RetrofitClient` configura el cliente:
> - URL base: `http://127.0.0.1:8080/`
> - Converter: Gson para deserialización
> - Interceptor: Para logging de peticiones
> - Timeouts: 30 segundos
> 
> **Importante**: Para que funcione el servidor local HTTP, necesitamos configurar la seguridad de red en Android, ya que desde Android 9+ se bloquea HTTP por defecto. Esto se hace mediante `network_security_config.xml` que permite comunicación HTTP con localhost."

---

### 6. FLUJO COMPLETO DE SINCRONIZACIÓN (2 minutos)

#### Explicación del Flujo
> "Déjame explicar el flujo completo cuando el usuario presiona 'Sincronizar':

**Paso 1**: Usuario presiona botón
> La UI llama a `viewModel.sincronizarCursos()`

**Paso 2**: ViewModel procesa
> El ViewModel actualiza `isLoading = true` y llama al Repository

**Paso 3**: Repository sincroniza
> - Elimina datos locales: `dao.deleteAll()`
> - Descarga desde API: `apiService.getCursos()`
> - El servidor local lee `cursos.json` y retorna JSON
> - Retrofit deserializa JSON a `List<Curso>`
> - Mapper convierte a `List<CursoEntity>`
> - Guarda en Room: `dao.insertAll()`

**Paso 4**: Actualización de UI
> - ViewModel carga cursos desde Room
> - Actualiza `cursos` StateFlow
> - UI observa el cambio y muestra la lista"

**Diagrama visual** (opcional):
```
Usuario → UI → ViewModel → Repository → API/Room
                                    ↓
                              Datos actualizados
                                    ↓
                        ViewModel ← Repository
                              ↓
                        UI actualizada
```

---

### 7. CARACTERÍSTICAS DESTACADAS (1-2 minutos)

#### Persistencia Offline
> "Una característica importante es la **persistencia offline**:
> 
> - Después de la primera sincronización, los datos se guardan en Room
> - Si cerramos y abrimos la app, los cursos se cargan automáticamente desde Room
> - No necesitamos conexión a internet para ver los cursos guardados"

**Demostración**:
- Cerrar la app
- Volver a abrirla
- Mostrar que los cursos se cargan automáticamente

#### Manejo de Estados
> "La aplicación maneja diferentes estados:
> - **Cargando**: Muestra indicador mientras sincroniza
> - **Éxito**: Muestra mensaje de confirmación y lista de cursos
> - **Error**: Muestra mensaje de error si algo falla
> - **Vacío**: Muestra mensaje cuando no hay cursos"

#### Arquitectura Limpia
> "La arquitectura MVVM proporciona:
> - **Separación de responsabilidades**: Cada capa tiene su función
> - **Testabilidad**: Fácil de probar cada componente
> - **Mantenibilidad**: Código organizado y fácil de entender
> - **Escalabilidad**: Fácil agregar nuevas funcionalidades

#### Diseño y UX
> "La aplicación implementa un diseño moderno siguiendo Material Design 3:
> - **Header con gradiente**: Impacto visual y contador dinámico
> - **Tarjetas mejoradas**: Elevación, sombras y organización clara
> - **Iconos**: Mejoran la comprensión visual de la información
> - **Badges destacados**: Para información importante (ID, créditos)
> - **Estados claros**: Cargando, vacío y con datos bien diferenciados
> - **Todos los campos visibles**: ID, nombre, docente, créditos y ciclo según requisitos"

---

### 8. CUMPLIMIENTO DE REQUISITOS (1 minuto)

#### Revisión de Requisitos
> "La aplicación cumple con todos los requisitos del examen:

✅ **Pantalla Principal**: Lista de cursos desde API usando Retrofit
✅ **Base de Datos Room**: Entidad CursoEntity con DAO completo
✅ **API Retrofit**: Interfaz CursoApiService con endpoint `/cursos`
✅ **ViewModel MVVM**: Descarga, guarda y muestra datos
✅ **Interfaz Compose**: LazyColumn con botón Sincronizar
✅ **Arquitectura MVVM**: Separación clara de capas"

---

### 9. PREGUNTAS Y RESPUESTAS (2-3 minutos)

#### Preguntas Frecuentes Preparadas

**P: ¿Por qué usar un servidor local en lugar de MockAPI?**
> R: "El servidor local permite que la aplicación funcione completamente offline, sin depender de servicios externos. Además, los datos están controlados localmente y es más fácil para desarrollo y pruebas. Sin embargo, requiere configuración de seguridad de red para permitir HTTP local."

**P: ¿Cómo se manejan los errores?**
> R: "Los errores se manejan en múltiples niveles:
> - En el Repository, las funciones retornan `Result<T>` que puede ser éxito o fallo
> - El ViewModel captura excepciones y actualiza el estado de error
> - La UI muestra mensajes de error al usuario"

**P: ¿Por qué usar StateFlow en lugar de LiveData?**
> R: "StateFlow es parte de Kotlin Coroutines y funciona mejor con Compose. Además, es más moderno y ofrece mejor integración con el ecosistema de Kotlin."

**P: ¿Cómo se podría mejorar esta aplicación?**
> R: "Algunas mejoras posibles:
> - Agregar paginación para listas grandes
> - Implementar caché inteligente
> - Agregar funcionalidad de búsqueda y filtros
> - Implementar actualización automática periódica
> - Agregar animaciones y transiciones
> - Implementar modo oscuro/claro
> - Agregar detalles adicionales al hacer clic en un curso"

**P: ¿Cómo se resolvió el problema de seguridad de red HTTP?**
> R: "Android bloquea comunicación HTTP por defecto desde Android 9+. Para resolverlo, creamos `network_security_config.xml` que permite tráfico HTTP con localhost y 127.0.0.1. Este archivo se referencia en el AndroidManifest.xml mediante `android:networkSecurityConfig`."

---

### 10. CIERRE (30 segundos)

#### Resumen Final
> "En resumen, he desarrollado una aplicación completa que:
> - Implementa arquitectura MVVM correctamente
> - Integra Room para persistencia local
> - Usa Retrofit para consumo de API
> - Tiene un servidor HTTP local funcional con configuración de seguridad
> - Proporciona una interfaz moderna y profesional con Jetpack Compose
> - Muestra todos los campos requeridos (ID, nombre, docente, créditos, ciclo)
> - Diseño mejorado con gradientes, iconos y organización clara
> - Cumple con todos los requisitos del examen"

#### Agradecimiento
> "Gracias por su atención. ¿Hay alguna pregunta?"

---

## 🎤 CONSEJOS PARA LA EXPOSICIÓN

### Antes de Empezar
- ✅ Verificar que la aplicación funciona correctamente
- ✅ Tener el código abierto en Android Studio para mostrar si es necesario
- ✅ Preparar capturas de pantalla o video como respaldo
- ✅ Practicar el flujo de demostración varias veces

### Durante la Exposición
- ✅ Hablar claro y pausado
- ✅ Hacer contacto visual con la audiencia
- ✅ Explicar conceptos técnicos de manera simple
- ✅ Mostrar el código cuando sea relevante
- ✅ Demostrar la aplicación en tiempo real

### Manejo de Errores
- Si algo falla durante la demo:
  - Mantener la calma
  - Explicar qué debería pasar
  - Mostrar capturas de pantalla como respaldo
  - Continuar con la explicación teórica

### Tiempo
- Mantener el tiempo: 10-15 minutos máximo
- Dejar tiempo para preguntas
- Si se queda sin tiempo, resumir rápidamente los puntos clave

---

## 📊 DIAGRAMA DE FLUJO PARA REFERENCIA

```
┌─────────────────────────────────────────────────┐
│              USUARIO PRESIONA                    │
│            BOTÓN "SINCRONIZAR"                   │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│         CursosScreen (UI - Compose)             │
│    - Observa estados del ViewModel              │
│    - Muestra indicador de carga                │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│         CursoViewModel (Lógica)                 │
│    - Actualiza isLoading = true                  │
│    - Llama a repository.sincronizarCursos()      │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│         CursoRepository (Datos)                 │
│    1. deleteAllCursos() → CursoDao              │
│    2. getCursosFromApi() → Retrofit             │
│    3. saveCursos() → CursoDao                   │
└──────┬──────────────────────────┬───────────────┘
       │                          │
┌──────▼──────────┐    ┌─────────▼──────────────┐
│  LocalApiServer │    │   Room Database        │
│  - Lee JSON     │    │   - Almacena datos     │
│  - Sirve HTTP   │    │   - Persistencia       │
└─────────────────┘    └───────────────────────┘
```

---

## 📝 NOTAS ADICIONALES

### Puntos Clave a Destacar
1. **Arquitectura MVVM**: Separación clara de responsabilidades
2. **Persistencia Offline**: Room permite funcionar sin internet
3. **Servidor Local**: Solución innovadora para datos locales
4. **Código Limpio**: Buenas prácticas y organización
5. **Funcionalidad Completa**: Todos los requisitos cumplidos

### Palabras Clave para Mencionar
- Arquitectura MVVM
- Jetpack Compose
- Room Database
- Retrofit
- Coroutines
- StateFlow
- Repository Pattern
- Inyección de Dependencias
- Persistencia Offline
- Servidor HTTP Local

---

**¡Buena suerte con tu exposición!** 🚀

