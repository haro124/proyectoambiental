# Orellana 360

App Android de turismo para la provincia de Orellana (Amazonía ecuatoriana). Muestra los sitios turísticos, la biodiversidad y las comunidades de los cuatro cantones: Francisco de Orellana, Aguarico, La Joya de los Sachas y Loreto.

- **Público:** turista nacional. Los textos están en español en `strings.xml`, listos para traducir.
- **Offline-first:** todos los datos vienen dentro de la app y no hay backend. Solo el mapa necesita internet para cargar zonas nuevas.
- **Datos del usuario:** los favoritos y las evaluaciones se guardan solo en el teléfono.

## Cómo compilar

Requisitos:
- JDK 17 o 21. El JDK del sistema no sirve si es más nuevo: AGP 8.2.2 no lo admite.
- Android SDK 34.

En **Android Studio**: abrir la carpeta del proyecto y ejecutar la configuración `app`.

Desde la terminal, con Gradle 8.5:

```bash
export JAVA_HOME=/ruta/al/jdk-21
gradle assembleDebug     # APK de prueba: app/build/outputs/apk/debug/
gradle lintDebug         # informe: app/build/reports/lint-results-debug.txt
gradle assembleRelease   # release con R8 (minify + shrinkResources), sin firmar
```

El repo no incluye el script `gradlew`, solo `gradle/wrapper/gradle-wrapper.properties`. Hay que usar Gradle 8.5 instalado o el de Android Studio.

## Arquitectura

Una sola Activity con Navigation Component y barra inferior (Inicio, Mapa, Atractivos, Biodiversidad, Perfil). Cada pantalla es un Fragment con ViewBinding y su ViewModel, que expone un `StateFlow`.

```
app/src/main/
├── assets/
│   ├── data/            attractions.json, species.json, communities.json  ← contenido editable
│   └── sitios/<sitio>/  fotos de cada atractivo (01.jpg, 02.jpg, …)
├── java/com/orellana360/app/
│   ├── OrellanaApp.kt   inicializa favoritos y evaluaciones
│   ├── MainActivity.kt  NavHost + barra inferior + onboarding la primera vez
│   ├── data/            TourismRepository (lee los JSON), Cantons (cantones con sus recursos)
│   ├── model/           Attraction, Category, Canton, Community, Species
│   ├── ui/              home, canton, tourism, map, biodiversity, favorites, profile, onboarding
│   └── util/            FavoritesManager, RatingsManager, SiteImages, NetworkStatus, OnboardingPrefs, FlowExt
└── res/                 layouts, navigation/nav_graph.xml, strings.xml, values-v31 (splash)
```

```mermaid
flowchart LR
  JSON[(assets/data/*.json)] --> Repo[TourismRepository]
  Prefs[(SharedPreferences)] --> Fav[FavoritesManager] & Rat[RatingsManager]
  Repo --> VM[ViewModels] --> UI[Fragments]
  Fav --> VM
  Rat --> VM
```

### Flujo de usuario
- Onboarding, solo la primera vez.
- **Inicio** → cantón → sus sitios y comunidades → ficha del sitio.
- **Atractivos:** búsqueda y filtro por categoría → ficha.
- **Mapa:** pin → ficha.
- **Biodiversidad** → ficha de la especie → "Dónde verla" → ficha del sitio.
- **Perfil** → Mis favoritos → ficha, más evaluaciones y ajustes ("Borrar mis datos").
- En la ficha: ♥ favorito, compartir y evaluar con estrellas y comentario.

## Cómo cargar contenido

El contenido se edita en los JSON de `assets/data/`, sin tocar código.

| Archivo | Campos clave |
|---|---|
| `attractions.json` | `cantonId` (`francisco_orellana`, `aguarico`, `sacha`, `loreto`), `category` (`AGUA`, `CAVERNAS`, `RECREACION`), `imageFolder` (carpeta en `assets/sitios/`), `latitude`/`longitude` y `coordinatesVerified` |
| `species.json` | `attractionIds`: ids de los sitios donde se observa la especie |
| `communities.json` | `cantonId`, o `null` si aún no está verificado |

**Fotos:** las originales se dejan en `sitiosturisticos/`, que no se versiona. Después se ejecuta `tools/convertir_fotos_sitios.sh`, que las reduce y las copia a `assets/sitios/`.

Lo que falta completar o verificar está en [`PENDIENTES_CONTENIDO.md`](PENDIENTES_CONTENIDO.md). No se debe inventar contenido.

Cuando un sitio tenga coordenadas tomadas en campo, se pone `coordinatesVerified: true`. Desde ese momento la ficha deja de mostrar "Ubicación aproximada" y vuelve a activar "Abrir en el mapa".

## Verificación sin conexión (modo avión)

**Decisión sobre el mapa:** no se precargan tiles. La política de uso de OpenStreetMap prohíbe descargarlos en bloque, así que el mapa solo guarda en caché las zonas que el usuario ya vio con internet. Si en el futuro se consigue un archivo `.mbtiles` con licencia para uso offline, se puede empaquetar y usar con osmdroid.

Solo los mapas del Mapa usan internet (OpenStreetMap, vía osmdroid). Todo lo demás es local. Para probar:

1. Abrir la app con internet y entrar al Mapa una vez, para que guarde la zona en caché.
2. Activar el modo avión y reiniciar la app.
3. Revisar que funcione lo siguiente:
   - Inicio, los 4 cantones y las fichas con sus fotos.
   - Búsqueda y filtros en Atractivos.
   - Biodiversidad y la ficha de cada especie.
   - Perfil, favoritos y evaluaciones (que se mantengan después de cerrar la app).
   - El Mapa muestra el aviso amarillo "Sin conexión" y la zona ya vista.

## Tests

Son tests unitarios de JVM: JUnit 4 y `org.json`. No necesitan emulador.

```bash
gradle testDebugUnitTest   # resultados: app/build/reports/tests/testDebugUnitTest/index.html
```

Qué prueban:
- **Lectura de los JSON** (`TourismRepositoryTest`). Además valida los datos reales de `assets/data/`:
  - que no haya ids repetidos;
  - que los `cantonId` existan y que exista la carpeta de fotos de cada sitio;
  - que las especies apunten a atractivos existentes.
- **Filtros** de Atractivos y Biodiversidad.
- **Guardado de evaluaciones** (codificar y decodificar), incluido el caso de datos dañados.
- **La regla de "Distancia por definir".**

Conviene correrlos después de editar los JSON: detectan errores de datos antes de compilar la app.
