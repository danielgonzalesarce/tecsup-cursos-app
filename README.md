# Cursos TECSUP - Aplicación Android

Aplicación móvil desarrollada con Kotlin, Jetpack Compose, Room y Retrofit para registrar y visualizar cursos disponibles en el portal académico de TECSUP.

## Características

- ✅ Arquitectura MVVM
- ✅ Persistencia local con Room
- ✅ Integración con API usando Retrofit
- ✅ Interfaz moderna con Jetpack Compose
- ✅ Sincronización de datos offline/online

## Estructura del Proyecto

```
app/src/main/java/com/tecsup/evaluacion06gonzales/
├── data/
│   ├── local/              # Room Database y Servidor HTTP Local
│   │   ├── CursoEntity.kt
│   │   ├── CursoDao.kt
│   │   ├── CursoDatabase.kt
│   │   └── LocalApiServer.kt
│   ├── remote/             # Retrofit API
│   │   ├── CursoApiService.kt
│   │   └── RetrofitClient.kt
│   ├── model/              # Modelos de datos
│   │   └── Curso.kt
│   ├── mapper/             # Conversión entre modelos
│   │   └── CursoMapper.kt
│   └── repository/         # Lógica de datos
│       └── CursoRepository.kt
├── ui/
│   ├── screen/             # Pantallas Compose
│   │   └── CursosScreen.kt
│   └── viewmodel/          # ViewModels
│       ├── CursoViewModel.kt
│       └── CursoViewModelFactory.kt
├── di/                     # Inyección de dependencias
│   └── AppModule.kt
└── MainActivity.kt
```

## Configuración de la API

La aplicación utiliza un **servidor HTTP local** que sirve el archivo JSON desde los assets de la aplicación. Esto significa que:

- ✅ **No requiere conexión a internet externa**
- ✅ **Funciona completamente offline**
- ✅ **Usa el archivo `app/src/main/assets/cursos.json`**

El servidor se inicia automáticamente cuando la aplicación se ejecuta y se detiene cuando se cierra.

### Archivo de datos

Los cursos se cargan desde `app/src/main/assets/cursos.json`. Puedes modificar este archivo para agregar, editar o eliminar cursos. El formato debe ser:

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

### Cómo funciona

1. Al iniciar la app, se inicia un servidor HTTP local en el puerto 8080
2. El servidor sirve el archivo JSON desde assets en el endpoint `/cursos`
3. Retrofit consume este endpoint local usando `http://127.0.0.1:8080/cursos`
4. Los datos se sincronizan y se guardan en Room para persistencia offline

## Funcionalidades Implementadas

### 1. Pantalla Principal
- Lista de cursos obtenidos desde la API usando Retrofit
- Cada curso muestra: id, nombre, docente, créditos y ciclo
- Interfaz moderna con Material Design 3

### 2. Base de Datos Local (Room)
- Entidad `CursoEntity` con todas las columnas requeridas
- DAO con operaciones:
  - `insertAll(cursos: List<CursoEntity>)`
  - `getAll(): List<CursoEntity>`
  - `deleteAll()`

### 3. API (Retrofit)
- Interfaz `CursoApiService` con endpoint `/cursos`
- Cliente Retrofit configurado con logging
- Manejo de errores

### 4. ViewModel (MVVM)
- Descarga datos desde Retrofit
- Guarda datos en Room
- Muestra lista actualizada en Compose
- Maneja estados de carga y errores

### 5. Interfaz con Jetpack Compose
- Lista de cursos en `LazyColumn`
- Botón "Sincronizar" que:
  - Borra los datos locales
  - Descarga nuevos cursos de la API
  - Muestra mensaje de confirmación de actualización

## Cómo Usar

1. **Compilar y ejecutar**: 
   ```bash
   ./gradlew build
   ```

2. **Ejecutar la aplicación**: 
   - El servidor HTTP local se inicia automáticamente
   - La app mostrará una lista vacía inicialmente
   - Presiona el botón "Sincronizar" para cargar los cursos desde el servidor local
   - Los cursos se guardarán en Room para acceso offline

3. **Modificar los datos**: 
   - Edita el archivo `app/src/main/assets/cursos.json` para cambiar los cursos disponibles
   - Reinicia la app y sincroniza nuevamente para ver los cambios

## Tecnologías Utilizadas

- **Kotlin**: Lenguaje de programación
- **Jetpack Compose**: Framework de UI declarativa
- **Room**: Base de datos local
- **Retrofit**: Cliente HTTP para APIs REST
- **Coroutines**: Programación asíncrona
- **ViewModel**: Gestión del estado de la UI
- **Material Design 3**: Sistema de diseño

## Requisitos del Examen

✅ **Pantalla Principal**: Muestra lista de cursos desde API (Retrofit)  
✅ **Base de Datos Local (Room)**: Entidad CursoEntity con DAO completo  
✅ **API (Retrofit)**: Interfaz CursoApiService con endpoint `/cursos`  
✅ **ViewModel (MVVM)**: Descarga, guarda y muestra datos  
✅ **Interfaz Compose**: LazyColumn con botón Sincronizar  
✅ **Arquitectura MVVM**: Separación clara de capas  

## Notas

- ✅ La aplicación **NO requiere conexión a internet** - usa un servidor HTTP local
- ✅ Los datos se almacenan localmente después de la sincronización en Room
- ✅ La aplicación funciona completamente offline después de la primera sincronización
- ✅ El servidor HTTP local se ejecuta en el puerto 8080 dentro de la aplicación
- ✅ Puedes modificar `cursos.json` en assets para cambiar los datos disponibles

## Autor

Desarrollado para el examen práctico de laboratorio - TECSUP

