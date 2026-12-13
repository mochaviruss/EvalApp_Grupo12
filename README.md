# EvalApp

Proyecto del grupo 12 para el ramo Desarrollo de Aplicaciones Móviles (Evaluación Final Transversal).

Integrantes:
- Ian Villalobos
- George Castillo

La app es para evaluar alumnos con rúbricas desde el teléfono, también en terreno y sin conexión. Se elige el curso, el alumno (o varios si es un trabajo en grupo) y la rúbrica. En cada criterio se marca el nivel y la nota cambia al tiro. Si no hay internet la evaluación se guarda en el celular y se sube sola cuando vuelve la conexión.

## Funcionalidades

- evaluar a un alumno o a un grupo con una rúbrica, con la nota al tiro (1.0 a 7.0 con 60% de exigencia)
- comentario en cada criterio y un comentario general; no deja enviar hasta evaluar todos los criterios
- **modo sin conexión**: los alumnos, rúbricas y evaluaciones quedan guardados en el celular (SQLite). Si se evalúa sin conexión, la evaluación queda pendiente y WorkManager la sube sola cuando vuelve internet
- en la misma pantalla de Evaluar se puede usar como rúbrica un PDF o Word de **Mis documentos**, **subir uno nuevo**, verlo mientras se evalúa, o **crear una rúbrica nueva**
- historial con buscador, detalle, editar y eliminar evaluaciones
- crear, editar y eliminar rúbricas con sus criterios y niveles
- registrar, editar y eliminar alumnos por curso
- **4 roles** con permisos distintos: Administrador, Coordinador, Evaluador y Estudiante
- registro, inicio de sesión, **recuperar contraseña** y editar mis datos con **foto de perfil (cámara o galería)**
- documentos PDF y Word, llamar a soporte y cerrar sesión
- clima actual en el inicio (API externa)

| Rol | Qué puede hacer |
|---|---|
| Administrador | Todo, y además cambia roles y elimina usuarios (pantalla Usuarios) |
| Coordinador | Evaluar, crear y editar rúbricas, subir el PDF de la rúbrica, registrar alumnos y eliminar evaluaciones |
| Evaluador | Evaluar y editar evaluaciones, ver rúbricas e historial |
| Estudiante | Solo ve sus asignaturas con su promedio y sus notas (Inicio, Historial y detalle). No ve rúbricas, alumnos ni documentos |

Al registrarse solo se puede elegir Evaluador o Estudiante. Coordinador y Administrador los asigna un administrador.

## Cómo está hecha

Kotlin con Jetpack Compose, Material 3 y MVVM. Los alumnos, las rúbricas y las evaluaciones se guardan en el microservicio (Kotlin con Spring Boot) y la base de datos del microservicio está en la nube en **Neon (PostgreSQL)**. La app los lee con Retrofit.

| Dónde | Qué se guarda | Por qué |
|---|---|---|
| Neon (PostgreSQL en la nube), a través del microservicio | alumnos, rúbricas y evaluaciones | se comparten entre todos los celulares |
| SQLite en el celular | usuarios, documentos, copia de alumnos, rúbricas y evaluaciones, y evaluaciones pendientes de subir | para poder trabajar sin conexión |

Todos los datos son de prueba.

Código fuente:
- App: https://github.com/mochaviruss/EvalApp_Grupo12
- Microservicio: https://github.com/mochaviruss/EvalApp_Microservicio_Grupo12

## Endpoints

Microservicio propio (desde el emulador es http://10.0.2.2:8080):
- /api/alumnos
- /api/rubricas
- /api/evaluaciones

Cada uno tiene GET para listar, GET /{id}, POST para crear, PUT /{id} para editar y DELETE /{id} para eliminar.

API externa del clima (Open-Meteo, no necesita clave):
- GET https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,wind_speed_10m,weather_code

## Cómo ejecutarla

1. Abrir el microservicio en Android Studio. Para usar Neon, copiar `neon.properties.example` como `neon.properties` y poner los datos de conexión de Neon (sin ese archivo usa H2 local). En la terminal escribir `.\gradlew bootRun` (en Linux `./gradlew bootRun`).
2. Abrir esta app en otra ventana de Android Studio, esperar que cargue y darle a Run. Si pide elegir el Gradle JDK, usar jdk-21.
3. Entrar con uno de estos usuarios (contraseña `demo123`):
   - admin@demo.cl (Administrador)
   - coordinador@demo.cl (Coordinador)
   - evaluador@demo.cl (Evaluador)
   - estudiante@demo.cl (Estudiante)

Para probar sin conexión: poner el emulador en modo avión, evaluar y enviar. Sale "Sin conexión: la evaluación quedó guardada en el celular" y en Inicio aparece la tarjeta de pendientes. Al quitar el modo avión la evaluación se sube sola y aparece en el historial.

Para subir un PDF en el emulador hay que arrastrar el archivo a la ventana del emulador y después buscarlo en Descargas.

## Pruebas unitarias

Clic derecho en `app/src/test/java` > Run 'Tests in ...'. Prueban los ViewModel, los Repository, los roles, el modo sin conexión y el cálculo de la nota.

## APK firmado

El APK firmado está en `app/release/app-release.apk` y la llave en `app/evalapp.jks` (alias evalapp, clave evalapp123). La firma está configurada en `app/build.gradle.kts`.

![APK firmado](docs/capturas/apk-firmado.png)

![Llave jks](docs/capturas/llave-jks.png)

## Trabajo en equipo

Trello: https://trello.com/b/KUqkCuum

Commits por integrante: https://github.com/mochaviruss/EvalApp_Grupo12/graphs/contributors

Más detalle de cómo está hecha en [docs/DOCUMENTACION.md](docs/DOCUMENTACION.md).
