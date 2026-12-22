# MapUPP (Android — Kotlin)

Aplicación móvil nativa para Android desarrollada en **Kotlin y Jetpack Compose** que integra **Mapbox Maps SDK v11** y consumo de una API REST en **Flask** ([MapUPP](https://github.com/ADanicode/MapUPP)) para que estudiantes consulten su horario y ubiquen aulas dentro del campus de la Universidad Politécnica de Pachuca (UPP).

## Características Verificadas en Código

- **Inicio de sesión de estudiante:** Pantalla `LoginScreen` conectada vía Retrofit al endpoint `POST api/login` (matrícula y contraseña).
- **Mapa interactivo con Mapbox v11:** Renderizado de `MapView` con estilo personalizado, configuración `lightPreset` nocturno y efecto visual `showRain`.
- **Marcadores agrupados por coordenadas:** Consulta de clases por grupo (`GET api/horarios/{grupo}`), agrupación de aulas por ubicación y ventana de detalle con materia, aula, horario y día.
- **Filtro rápido de horario:** Alternancia entre clases del día actual (*"Hoy: ..."*) y horario completo.
- **Arquitectura modular simple:** Separación entre capa `data` (`model`, `network`) y capa `ui` (`login`, `map`, `theme`) usando `ViewModel` y `StateFlow`.

## Stack Tecnológico

- **Lenguaje & Build:** Kotlin `2.0.21`, Android Gradle Plugin `8.13.2`, Java 11
- **Android SDK:** `minSdk 26`, `targetSdk 36`, `compileSdk 36`
- **UI:** Jetpack Compose (BOM `2024.09.00`), Material 3
- **Mapas:** Mapbox Maps SDK for Android `11.0.0`
- **Red / Serialización:** Retrofit `2.9.0` + `converter-gson`
- **Testing:** JUnit `4.13.2`, AndroidX Test / Espresso *(plantilla base)*

## Estructura del Proyecto

```text
app/src/main/java/com/example/mapupp/
├── MainActivity.kt                # Punto de entrada y navegación login -> mapa
├── data/
│   ├── model/
│   │   └── Models.kt              # LoginRequest, LoginResponse, AlumnoDTO, HorarioDTO
│   └── network/
│       └── ApiService.kt          # Interfaz Retrofit (login y horarios por grupo)
└── ui/
    ├── login/
    │   ├── LoginScreen.kt         # Pantalla de inicio de sesión
    │   └── LoginViewModel.kt      # Consumo de POST api/login
    ├── map/
    │   ├── MapScreen.kt           # Mapa Mapbox, marcadores y modal de clases
    │   └── MapViewModel.kt        # Consumo de GET api/horarios/{grupo}
    └── theme/                     # Color.kt, Theme.kt, Type.kt
```

## Configuración y Ejecución

> **Nota de seguridad:** No publiques tokens secretos de descarga (`sk.*`) de Mapbox ni llaves privadas en Git. Para compilar localmente, configura tu token de Mapbox mediante `local.properties`, `gradle.properties` o variables de entorno fuera del control de versiones.

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Configura tus tokens de Mapbox (token de descarga para Maven en tu entorno Gradle y token público para `AndroidManifest.xml` / recursos).
3. Asegúrate de que el backend [MapUPP](https://github.com/ADanicode/MapUPP) esté disponible en la URL configurada en `LoginViewModel.kt` y `MapViewModel.kt`.
4. Sincroniza Gradle y ejecuta la app en un emulador o dispositivo físico con **Android 8.0 (API 26)** o superior.

## Repositorio Relacionado

- Backend REST en Flask + MongoDB: **[ADanicode/MapUPP](https://github.com/ADanicode/MapUPP)**

## Autor

**Angel Daniel Meneses Castilleja** · [admc.systems](https://admc.systems) · [LinkedIn](https://www.linkedin.com/in/a-d-m-c) · [GitHub](https://github.com/ADanicode)
