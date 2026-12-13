# Documentación técnica – EvalApp

## Contexto

Una escuela de formación (caso anonimizado) evalúa a sus alumnos con rúbricas en papel, muchas veces en terreno. EvalApp permite que el docente o instructor aplique la rúbrica desde el teléfono: elige el curso, el alumno o el grupo, marca el nivel de desempeño de cada criterio y la app calcula la nota. Los alumnos, las rúbricas y las evaluaciones se guardan en un microservicio propio con la base de datos en la nube (Neon). Como en terreno muchas veces no hay señal, la app también funciona sin conexión: guarda todo en el celular y sube lo pendiente cuando vuelve internet.

## Arquitectura

```
                 ┌──────────── Retrofit ────────────┐
                 │                                  │
App Android (Compose + MVVM)                 Microservicio Kotlin + Spring Boot  ──  Neon (PostgreSQL en la nube)
     │                                       (alumnos, rúbricas, evaluaciones)
     ├── SQLite en el teléfono (usuarios, documentos, copia de los datos y evaluaciones pendientes)
     ├── WorkManager: sube las evaluaciones pendientes cuando vuelve la conexión
     └── Retrofit ──> API externa Open-Meteo (clima)
```

### App: MVVM

- **View** (`ui/screens`, `ui/components`): pantallas en Compose. Solo muestran el estado y llaman funciones del ViewModel.
- **ViewModel** (`viewmodel`): guarda el estado en un `MutableStateFlow` y lo muestra como `StateFlow`. Valida los datos y llama al Repository con `viewModelScope.launch`. Se crea con su `Factory` para entregarle el Repository.
- **Repository** (`data`): el ViewModel le pide los datos y el Repository los trae. `AlumnoRepository`, `RubricaRepository` y `EvaluacionRepository` usan `ApiService` (microservicio) y `LocalDao` (copia en SQLite). `UsuarioRepository` usa `UsuarioDao` (SQLite).
- **ApiService / DAO** (`data`): `ApiService` y `ClimaApiService` son las interfaces de Retrofit y `RetrofitClient` las crea. `UsuarioDao` y `LocalDao` son interfaces y `UsuarioDaoSQLite` y `LocalDaoSQLite` las implementan con SQLite.
- **Model** (`model`): data class de los datos y los UiState de cada pantalla.
- **Logic** (`logic`): funciones puras que no dependen de Android (nota, puntaje por nivel, clima y validaciones). Por eso se pueden probar con JUnit.

### Paquetes de la app

| Paquete | Qué tiene |
|---|---|
| `data` | `ApiService`, `ClimaApiService`, `RetrofitClient`, los Repository, `UsuarioDao`, `UsuarioDaoSQLite`, `LocalDao`, `LocalDaoSQLite`, `BaseDatos` (SQLite), `DocumentoRepository`, `SubirPendientesWorker` y `Sincronizacion` (WorkManager) |
| `logic` | `CalculadoraNota`, `DescripcionClima`, `Validaciones` |
| `model` | `Alumno`, `Rubrica`, `Criterio`, `Nivel`, `Evaluacion`, `CriterioEvaluado`, `EvaluacionPendiente`, `Clima`, `Usuario`, `Rol` (y sus 4 subclases) y los UiState |
| `navigation` | `AppNavigation` con todas las rutas y los ViewModel |
| `ui/screens` | Una pantalla por archivo |
| `ui/components` | `MenuApp` (menú lateral, barra de arriba y de abajo), `EvaluacionCard`, `DocumentoCard`, `ImagenPerfil` |
| `utils` | `Archivos` (PDF y Word) y `Fotos` (cámara y galería) |
| `viewmodel` | `AlumnoViewModel`, `RubricaViewModel`, `EvaluarViewModel`, `EvaluacionViewModel`, `ClimaViewModel`, `UsuariosViewModel`, `RecuperarClaveViewModel` y los de usuario y documentos |

### Microservicio

Está en su propio repositorio (`EvalApp_Microservicio_Grupo12`). Está hecho en Kotlin, igual que la app, con Spring Boot 3.5, Spring Data JPA, validación y base de datos PostgreSQL en Neon. Los datos de conexión van en `neon.properties`, que no se sube a GitHub; si no está, usa H2 local. Se construye con Gradle (`build.gradle.kts`, Gradle 8.14) y se abre en Android Studio igual que la app. Se ejecuta con la tarea `bootRun`.

Paquetes del microservicio (`src/main/kotlin/cl/evalapp/microservicio`):

| Paquete | Qué tiene |
|---|---|
| `model` | Entidades JPA `Alumno`, `Rubrica`, `Evaluacion` y las clases `@Embeddable` `Criterio`, `Nivel`, `CriterioEvaluado` |
| `repository` | Interfaces `JpaRepository` de cada entidad |
| `service` | Lógica: listar, buscar, crear, actualizar y eliminar |
| `controller` | `@RestController` con los endpoints `/api/alumnos`, `/api/rubricas` y `/api/evaluaciones` |
| `config` | `DatosIniciales`: crea los datos de ejemplo la primera vez |

Las listas de criterios y niveles se guardan con `@ElementCollection` en tablas aparte (`rubrica_criterios`, `rubrica_niveles`, `evaluacion_criterios`, `evaluacion_niveles`). `@OrderColumn` guarda el orden.

## Navegación

Barra de abajo: Inicio, Evaluar, Historial, Rúbricas, Alumnos (cada rol ve solo lo que puede usar, con `seccionesPara(rol)` en `MenuApp`). En el menú lateral también están Mis documentos, Cargar documento, Usuarios (solo Administrador), Editar mis datos y Cerrar sesión.

Rutas: `bienvenida`, `login`, `registro`, `recuperar_clave`, `inicio`, `evaluar`, `aplicar_rubrica`, `historial`, `detalle_evaluacion`, `rubricas`, `editar_rubrica`, `alumnos`, `usuarios`, `editar_usuario`, `documentos`, `cargar`, `visor`, `cerrar_sesion`.

## Roles (POO: herencia y polimorfismo)

`Rol` (`model/Rol.kt`) es una clase abstracta con los permisos como funciones `open` que por defecto dicen que no. `Administrador`, `Coordinador`, `Evaluador` y `Estudiante` heredan de `Rol` y sobrescriben (`override`) solo lo que cambia. Las pantallas no preguntan "¿es administrador?", solo llaman `usuario.permisos().puedeEditarRubricas()` y cada subclase responde a su manera (polimorfismo). Por ejemplo `evaluacionesVisibles()` devuelve todo, pero `Estudiante` la sobrescribe para dejar solo las suyas.

| Permiso | Administrador | Coordinador | Evaluador | Estudiante |
|---|---|---|---|---|
| Evaluar y editar evaluaciones | sí | sí | sí | no |
| Crear rúbricas y subir su PDF/Word | sí | sí | no | no |
| Registrar alumnos | sí | sí | no | no |
| Eliminar evaluaciones | sí | sí | no | no |
| Cambiar roles y eliminar usuarios | sí | no | no | no |
| Ver rúbricas | sí | sí | sí | no |
| Mis documentos y cargar documentos | sí | sí | sí | no |
| Ve las evaluaciones | todas | todas | todas | solo las suyas |

El Estudiante solo ve Inicio (sus notas y el promedio por asignatura, calculado en `ResumenNotas.porAsignatura`) e Historial con sus evaluaciones. No ve el clima ni la ayuda para evaluar, porque son para evaluar en terreno.

Seguridad: al registrarse solo se puede elegir Evaluador o Estudiante (`Validaciones.validarRol`), en Editar mis datos ya no se puede cambiar el rol, y el administrador no puede cambiar su propio rol ni eliminarse. Si un rol no se reconoce, `Roles.desde()` lo deja como Estudiante (el de menos permisos).

## Cómo se evalúa a un alumno

1. En Inicio se toca **Evaluar alumno**. `EvaluarViewModel.nuevaEvaluacion()` deja el formulario vacío.
2. En **EvaluarScreen** se elige el curso (`seleccionarCurso`), se marcan uno o varios alumnos (`cambiarSeleccionAlumno`) y se elige la rúbrica (`seleccionarRubrica`). Al elegir la rúbrica se copian sus criterios y niveles a la evaluación, todos sin nivel. Ahí mismo el Coordinador o Administrador puede **crear una rúbrica nueva**, **elegir uno de sus documentos** ya cargados en Mis documentos (`DocumentoViewModel.usarDocumentoEnRubrica`) o **subir un PDF o Word nuevo** (`adjuntarARubrica`). En los dos casos queda en la tabla `documento` con `rubrica_id`, así el mismo archivo aparece en Mis documentos con la etiqueta "Usado como rúbrica en Evaluar". Si la rúbrica tiene archivo, se puede ver con el visor desde Evaluar y desde Aplicar rúbrica.
3. **Aplicar rúbrica** revisa con `validarSeleccion()` que haya alumnos y rúbrica, y abre **AplicarRubricaScreen**.
4. En cada criterio se elige un nivel. `cambiarNivel()` calcula los puntos con `CalculadoraNota.calcularPuntajeCriterio(porcentaje, puntajeMaximo)` y `calcularResultado()` suma los puntos y saca la nota al tiro.
5. Cada criterio tiene su comentario (`cambiarComentario`) y abajo está el comentario general (`cambiarRetroalimentacion`).
6. El botón Enviar se activa cuando `criteriosEvaluados` es igual a la cantidad de criterios. `enviar()` valida otra vez y crea una `Evaluacion` por cada alumno elegido. Si es un grupo, el campo `grupo` guarda los nombres de todos.
7. `EvaluacionRepository.guardar()` envía cada evaluación al microservicio: si es nueva (`id = 0`) usa `crearEvaluacion` (POST) y si se está editando usa `actualizarEvaluacion` (PUT).
8. Se muestra un Toast con el resultado y se vuelve al Inicio.
9. **Sin conexión**: si `guardar()` lanza `IOException` (no hay internet o el microservicio no responde), el `catch (e: IOException)` de `EvaluarViewModel.enviar()` guarda las evaluaciones que faltaban con `repository.guardarPendiente()` en la tabla `evaluacion_pendiente`. La pantalla llama `Sincronizacion.programar()`, que deja un trabajo de WorkManager con la condición `NetworkType.CONNECTED`. Cuando vuelve la conexión, `SubirPendientesWorker` llama `subirPendientes()`: manda cada pendiente al microservicio (POST o PUT) y la borra del celular. Si falla, devuelve `Result.retry()` y WorkManager lo vuelve a intentar. Si el error es otro (por ejemplo un error 500), no se guarda como pendiente y se muestra el error.

## Persistencia local y remota

| Dato | Dónde se guarda | Cómo |
|---|---|---|
| Alumnos | Microservicio (Neon) | `ApiService` con Retrofit: GET, POST, PUT y DELETE |
| Rúbricas | Microservicio (Neon) | `ApiService` con Retrofit: GET, POST, PUT y DELETE |
| Evaluaciones | Microservicio (Neon) | `ApiService` con Retrofit: GET, POST, PUT y DELETE |
| Usuarios y documentos | SQLite en el teléfono | `BaseDatos` (`SQLiteOpenHelper`) |
| Copia de alumnos, rúbricas y evaluaciones | SQLite en el teléfono | `LocalDaoSQLite` (las rúbricas y evaluaciones se guardan como JSON con Gson) |
| Evaluaciones hechas sin conexión | SQLite en el teléfono (`evaluacion_pendiente`) | `LocalDaoSQLite`, y las sube `SubirPendientesWorker` |

El microservicio guarda los datos en Neon (PostgreSQL en la nube), así se comparten entre todos los celulares. El celular guarda una copia para poder trabajar sin conexión.

- Cada pantalla pide los datos al entrar (`LaunchedEffect`) y después de crear, editar o eliminar vuelve a pedir la lista, así siempre muestra lo que tiene el microservicio.
- Cada vez que `listar()` funciona, el Repository guarda la lista en el celular (`local.guardarAlumnos(...)`).
- Si no hay conexión, el ViewModel atrapa el error con `try/catch`, pide la copia con `listarGuardados()` y muestra "Sin conexión: se muestran los ... guardados en el celular". Si no hay copia, muestra "Revisa que el microservicio esté encendido".
- Crear, editar o eliminar alumnos y rúbricas necesita conexión. Evaluar no: se puede hacer sin conexión.
- Cada evaluación guarda una copia de los criterios y niveles de la rúbrica. Si después se edita o elimina la rúbrica, las evaluaciones hechas no cambian.

Tablas SQLite (`evalapp.db`, versión 4):

| Tabla | Columnas |
|---|---|
| usuario | id, nombre, correo, clave, rol, foto |
| documento | id, usuario_id, titulo, tipo, uri, rubrica_id |
| alumno | id, nombre, curso |
| rubrica | id, datos (JSON) |
| evaluacion | id, datos (JSON) |
| evaluacion_pendiente | id, datos (JSON) |

## Recursos nativos

| Recurso | Dónde | Permiso |
|---|---|---|
| Cámara | Editar mis datos > Cámara (`ActivityResultContracts.TakePicture` + `FileProvider`) | `CAMERA`, se pide en tiempo de ejecución con `RequestPermission`; si se niega, la app sigue funcionando |
| Galería | Editar mis datos > Galería (`GetContent`) | no necesita permiso |
| Selector de archivos PDF/Word | Cargar documento y Evaluar (`OpenDocument`) | permiso de lectura de ese archivo (`takePersistableUriPermission`) |
| Visor de PDF | `PdfRenderer` en VisorScreen | — |
| Teléfono | Inicio > Llamar a soporte (`ACTION_DIAL`) | no necesita permiso, solo abre el marcador |
| Estado de la red | WorkManager espera conexión para subir pendientes | `ACCESS_NETWORK_STATE` |

## Recuperar contraseña

En Login, "¿Olvidaste tu contraseña?" abre `RecuperarClaveScreen`. Se escribe el correo, el nombre con que se registró y la clave nueva dos veces. `RecuperarClaveViewModel` valida el formulario, busca el usuario por correo y solo cambia la clave si el nombre coincide.

## API externa vs microservicio

| | API externa (Open-Meteo) | Microservicio propio |
|---|---|---|
| Quién la hizo | Otra empresa | Nosotros, en Spring Boot |
| Qué hace la app | Solo lee (GET) | Lee, crea, actualiza y elimina (CRUD) |
| Datos | Clima, no se guardan | Alumnos, rúbricas y evaluaciones en Neon |
| Interfaz Retrofit | `ClimaApiService` | `ApiService` |
| URL | `https://api.open-meteo.com/` | `http://10.0.2.2:8080/` |
| Si falla | La tarjeta del clima muestra el error y Reintentar; el resto de la app sigue igual | Se muestra la copia guardada en el celular y las evaluaciones quedan pendientes hasta que vuelva la conexión |

`RetrofitClient` crea un `Retrofit` para cada URL con `GsonConverterFactory`, que convierte el JSON en objetos Kotlin. Las funciones de las interfaces son `suspend`, por eso se llaman dentro de corrutinas.

## Niveles de desempeño y nota

Cada rúbrica tiene sus niveles. Los de ejemplo:

| Nivel | Porcentaje | Con un criterio de 5 pts |
|---|---|---|
| Muy buen desempeño | 100% | 5 |
| Logrado | 80% | 4 |
| Aceptable | 60% | 3 |
| No logrado | 0% | 0 |

Puntos del criterio = puntaje máximo × porcentaje / 100, redondeado.

Nota de 1.0 a 7.0 con 60% de exigencia (`CalculadoraNota`):
- Si el puntaje es menor al 60% del máximo: `nota = 1 + 3 × puntaje / (0.6 × máximo)`
- Si es igual o mayor: `nota = 4 + 3 × (puntaje − 0.6 × máximo) / (0.4 × máximo)`
- Se redondea a un decimal. Se aprueba con 4.0.

Ejemplo con 20 puntos máximos: 20 pts = 7.0, 17 pts = 5.9, 15 pts = 5.1, 12 pts = 4.0, 10 pts = 3.5.

Reglas al guardar una rúbrica: nombre de 3 letras o más, asignatura, cada criterio con nombre y puntaje mayor a 0, niveles con nombre sin repetir, porcentajes entre 0 y 100 y un nivel con 100%. No se puede quitar un nivel si quedan solo 2.

## Pruebas unitarias

### App (`app/src/test`, JUnit 4)

Qué se simula y cómo: igual que el `FakeProductoDao` del ejemplo de clases, se usan clases falsas que solo existen en `test`. En vez del microservicio se usa `FakeApiService` (guarda todo en mapas, con `servidorApagado = true` lanza `IOException` y con `errorDelServidor = true` simula un error 500), en vez de SQLite `FakeUsuarioDao` y `FakeLocalDao`, y en vez de Open-Meteo `FakeClimaApiService`. Así las pruebas no necesitan Android, internet ni el microservicio. Los ViewModel usan `viewModelScope`, que corre en el hilo principal de Android; en las pruebas ese hilo no existe, por eso se reemplaza con `Dispatchers.setMain(UnconfinedTestDispatcher())`.

| Archivo | Qué prueba |
|---|---|
| EvaluarViewModelTest | elegir curso, alumnos y rúbrica, puntos por nivel, nota en vivo, comentarios, no enviar si faltan criterios, enviar individual y en grupo, sin conexión se guarda como pendiente, corte a mitad de un grupo, error del servidor, editar |
| EvaluacionViewModelTest | cargar, actualizar, error del servidor, sin conexión muestra la copia y las pendientes, detalle y eliminar |
| RubricaViewModelTest | crear y editar, agregar y quitar criterios y niveles, todas las validaciones, eliminar, error del servidor |
| AlumnoViewModelTest | cursos, validaciones, registrar, editar, eliminar, error del servidor y reintentar |
| AlumnoRepositoryTest / RubricaRepositoryTest / EvaluacionRepositoryTest | listar y guardar copia en el celular, POST para nuevos, PUT para existentes, eliminar, error del servidor, guardar pendientes y subirlas |
| LoginViewModelTest / RegistroViewModelTest / EditarUsuarioViewModelTest | validaciones de cada formulario, correo repetido, iniciar sesión, registrar y editar (con foto) |
| RecuperarClaveViewModelTest | validaciones, correo o nombre que no coinciden y cambio de clave |
| UsuariosViewModelTest | cambiar rol, no cambiar el propio rol, rol inválido, eliminar y no eliminarse a sí mismo |
| RolTest | permisos de los 4 roles, el estudiante sin rúbricas ni documentos, polimorfismo de `evaluacionesVisibles` y rol desconocido |
| ResumenNotasTest | asignatura de cada nota y promedio por asignatura del estudiante |
| UsuarioRepositoryTest | correo en minúsculas y sin espacios, buscar, registrar y actualizar |
| ClimaViewModelTest / ClimaRepositoryTest | carga del clima, error y reintento, conversión de la respuesta |
| CalculadoraNotaTest | fórmula de la nota, porcentaje, puntaje por nivel y errores |
| DescripcionClimaTest | códigos del clima y si es apto para terreno |
| ValidacionesTest | reglas de los formularios de usuario y documentos |
| SesionViewModelTest | iniciar, actualizar y cerrar sesión |
| FactoryTest | cada `Factory` crea su ViewModel y rechaza otros |

Cobertura (Run with Coverage): `logic` y los Repository quedan al 100%, y los ViewModel de alumnos, rúbricas, evaluaciones, clima y usuarios sobre el 95%. Lo que no tiene prueba unitaria son las clases que necesitan el teléfono: `BaseDatos`, `UsuarioDaoSQLite`, `LocalDaoSQLite`, `DocumentoRepository`, `RetrofitClient`, `SubirPendientesWorker`, `Fotos`, las pantallas y los ViewModel de documentos (usan archivos de Android). Esas se prueban ejecutando la app.

Por qué ayudan: si alguien cambia la fórmula de la nota, una validación o cómo se envían los datos, la prueba falla antes de que el error llegue al docente. Eso da estabilidad (lo que funcionaba sigue funcionando), confiabilidad (las notas se calculan siempre igual) y seguridad (no se envían evaluaciones incompletas ni datos inválidos).

### Microservicio (`src/test/kotlin`, JUnit 5 + MockK)

`AlumnoServiceTest`, `RubricaServiceTest` y `EvaluacionServiceTest` prueban listar, buscar, crear, actualizar y eliminar. El `JpaRepository` se simula con `mockk<AlumnoRepository>()` y se le dice qué responder con `every { repository.existsById(5L) } returns true`. Con `verify(exactly = 0) { repository.save(any()) }` se revisa que no se guarde ni borre cuando no corresponde.

## Firma del APK

1. Build > Generate Signed App Bundle or APK > APK > Next.
2. Elegir la llave `app/evalapp.jks` (o crear una con Create new). Alias `evalapp`, contraseñas `evalapp123`.
3. Variante `release` > Create. Queda en `app/release/app-release.apk`.
4. La firma también está en `app/build.gradle.kts`, en `signingConfigs` y `buildTypes.release.signingConfig`.
5. Verificar con `apksigner verify --verbose` y ver el certificado con `apksigner verify --verbose --print-certs` (carpeta `Android\Sdk\build-tools\37.0.0`).

La llave y las contraseñas están en el repositorio porque lo pide la evaluación. En una app real no se deberían subir.
