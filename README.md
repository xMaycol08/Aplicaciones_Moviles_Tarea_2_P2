# AlertaMovimiento

App Android nativa (Caso 4, Tarea 2.1 – Acceso a Hardware) que usa el **acelerómetro** para detectar movimientos bruscos y posibles caídas. Lee X, Y, Z de forma continua y calcula `intensidad = sqrt(x² + y² + z²)`:

- `intensidad < UMBRAL_FUERTE` → se ignora.
- `UMBRAL_FUERTE <= intensidad < UMBRAL_CAIDA` → evento **ALERTA**.
- `intensidad >= UMBRAL_CAIDA` → evento **POSIBLE_CAIDA**.

Cada evento guarda fecha, hora y X, Y, Z. El monitoreo solo empieza al presionar *Iniciar*, se puede detener, y no se registran eventos duplicados del mismo movimiento (cooldown).

## Stack
Android nativo · **Java + XML** (sin Kotlin/Flutter/Compose) · ViewBinding · Navigation Component + `BottomNavigationView` (Inicio | Sensor | Eventos) · ViewModel/LiveData · SharedPreferences + Gson · Material 3.
`minSdk 24`, `compileSdk/targetSdk 36`, Java 17, AGP 9.1.0, Gradle 9.3.1 (wrapper incluido).

## Cómo abrir y ejecutar
1. Android Studio → **Open** → seleccionar esta carpeta.
2. Esperar el **Sync** de Gradle (se crea `local.properties` solo; no se versiona).
3. **Run ▶** en un emulador o dispositivo (para probar el sensor en emulador: *Extended controls → Virtual sensors*).

Por consola: `.\gradlew.bat assembleDebug`.

## Responsables por archivo

| Responsable | Archivos |
|---|---|
| **Maycol** | Base del proyecto (Gradle, manifest, tema, `nav_graph`, menú), `MainActivity`, `model/*`, `data/EventoRepository`, `util/Constantes`, `viewmodel/MonitorViewModel`, `ui/inicio/InicioFragment` + `fragment_inicio.xml`, `strings.xml` |
| **Gabriel** | `sensor/AcelerometroManager.java`, `sensor/DetectorMovimiento.java`, `ui/sensor/SensorFragment.java`, `fragment_sensor.xml`, `values/strings_sensor.xml` |
| **Erika** | `ui/eventos/EventosFragment.java`, `EventoAdapter.java`, `fragment_eventos.xml`, `item_evento.xml`, `values/strings_eventos.xml` + informe |

`SensorFragment` y `EventosFragment` (y sus layouts) son **stubs** que se reemplazan por completo.

## Contratos (no cambiar sin avisar al equipo)

```java
// util/Constantes.java  (todo public static final)
float  UMBRAL_FUERTE = 15f;    // m/s²: >= esto y < UMBRAL_CAIDA => ALERTA
float  UMBRAL_CAIDA  = 25f;    // m/s²: >= esto => POSIBLE_CAIDA
long   COOLDOWN_MS   = 1500L;  // mínimo entre eventos
String FORMATO_FECHA = "dd/MM/yyyy";
String FORMATO_HORA  = "HH:mm:ss";

// model/TipoEvento.java
enum TipoEvento { ALERTA, POSIBLE_CAIDA }   // getEtiqueta(): "Alerta" / "Posible caída"

// model/EventoMovimiento.java  (getters públicos)
long id; String fecha; String hora; float x, y, z, intensidad; TipoEvento tipo;
static EventoMovimiento crear(float x, float y, float z, float intensidad, TipoEvento tipo)

// data/EventoRepository.java  (singleton)
static EventoRepository getInstance(Context context)
void guardar(EventoMovimiento evento)               // agrega al inicio, persiste y notifica
LiveData<List<EventoMovimiento>> getEventos()       // más reciente primero; nunca null
void limpiar()

// viewmodel/MonitorViewModel.java  (ViewModelProvider(requireActivity()))
LiveData<Boolean> getMonitoreoActivo()              // inicial false
void setMonitoreoActivo(boolean activo)             // postValue, seguro desde cualquier hilo
```

IDs de navegación (menú y `nav_graph` coinciden): `inicioFragment`, `sensorFragment`, `eventosFragment`.

## Reglas de colaboración
- Cada quien edita **solo sus archivos** (tabla de arriba).
- Una **rama por persona** (`maycol-base`, `gabriel-sensor`, `erika-eventos`); integrar a `main` por pull request.
- Los **strings van en archivos propios** (`strings_sensor.xml`, `strings_eventos.xml`) para evitar conflictos de merge en `strings.xml`.
- No versionar `local.properties`, `build/`, `.idea/` ni llaves (`*.jks`, `*.keystore`).
