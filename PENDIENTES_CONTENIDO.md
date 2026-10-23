# Pendientes de contenido

Información que la app **no tiene** o que **falta verificar**. No se debe inventar: se completa con el levantamiento de campo o con fuentes oficiales.

## Atractivos turísticos (`app/src/main/assets/data/attractions.json`)

| Sitio | Qué falta |
|---|---|
| Todos (ILA KUCHA, ISHPINGO PAKCHA, Cavernas de Guami, Complejo turístico El Cristal) | Actividades, biodiversidad, cultura, cómo llegar, servicios, distancia y calificación base. Hoy dicen "Información pendiente de validación en campo." |
| Todos | **Coordenadas GPS reales.** Las actuales son provisionales (`coordinatesVerified = false`), y la app muestra "Ubicación aproximada". |
| Todos | Confirmar la categoría asignada: Ila Kucha (laguna) e Ishpingo Pakcha (cascada) → Agua; Cavernas de Guami → Cavernas; El Cristal (complejo turístico) → Recreación. |
| Complejo turístico El Cristal | Confirmar el cantón (`cantonId = francisco_orellana`). La suposición es Francisco de Orellana (Comunidad El Cristal, parroquia García Moreno), pero no se encontró una fuente sobre el complejo en sí. |

## Comunidades (`app/src/main/assets/data/communities.json`)

| Comunidad | Qué falta |
|---|---|
| Todas (Waorani, Shuar, Kichwa) | **Asignar el cantón** (`cantonId` en `communities.json`). Hoy es `null` porque los datos solo dicen "Yasuní", "Vía Auca" y "Río Napo", que abarcan más de un cantón. Hasta que se asigne, no aparecen en ninguna pantalla de cantón. |
| Comunidad Shuar | **Verificar la ubicación "Vía Auca"**. Está marcada en la app como "(por verificar)". |
| Comunidad Shuar | Se **quitó** la mención "el arte de la reducción de cabezas (tsantsa)" por su tono folclórico. Si se quiere hablar de la tsantsa, hay que redactarla con la comunidad y con contexto cultural respetuoso. |
| Comunidad Shuar | Revisar con la comunidad la frase "tradición guerrera", que puede leerse como estereotipo. |
| Todas (Waorani, Shuar, Kichwa) | Validar con cada comunidad la descripción, las distancias, las etiquetas y las actividades. Hoy no hay una fuente registrada. |

## Biodiversidad (`app/src/main/assets/data/species.json`)

| Especie | Qué falta |
|---|---|
| Loro Amazónico, Jaguar, Ceibo | Fuente de los datos de avistamientos, altitud y estado de conservación. |
| Loro Amazónico, Jaguar, Ceibo | **En qué sitios turísticos se observan** (`attractionIds` en `species.json`). Hoy está vacío; la ficha de la especie dice "Aún no se ha registrado en qué sitios turísticos se puede observar." |
