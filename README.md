<p align="center">
  <img src="docs/banner.svg" alt="MyPrompter · Tu guion, junto a la cámara" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/versi%C3%B3n-1.4.0-FF6B57?style=flat-square&labelColor=121214" alt="Versión 1.4.0">
  <img src="https://img.shields.io/badge/Android-8%2B-FF6B57?style=flat-square&labelColor=121214" alt="Android 8 o posterior">
  <img src="https://img.shields.io/badge/Kotlin-2.0-FF6B57?style=flat-square&labelColor=121214" alt="Kotlin 2.0">
  <img src="https://img.shields.io/badge/licencia-GPL--3.0-FF6B57?style=flat-square&labelColor=121214" alt="Licencia GPL-3.0">
</p>

<p align="center">
  <b>Un teleprompter para Android que te graba mientras lees.</b><br>
  Escribe el guion, elige la duración y pulsa <b>Grabar</b>.<br>
  El texto sube solo junto a la cámara y no sale en el vídeo.
</p>

<p align="center">
  <img src="docs/capturas/guiones.png" alt="Lista de guiones" width="200">
  <img src="docs/capturas/editar.png" alt="Escribir un guion y elegir la duración" width="200">
  <img src="docs/capturas/grabar.png" alt="Pantalla de grabar, con el guion junto a la cámara" width="200">
  <img src="docs/capturas/menu.png" alt="Menú al mantener pulsado un guion" width="200">
</p>

<p align="center"><sub>En la pantalla de grabar, la persona es un dibujo de ejemplo.</sub></p>

---

## Índice

- [Por qué existe](#por-qué-existe)
- [Qué hace](#qué-hace)
- [Requisitos](#requisitos)
- [Instalación](#instalación)
- [Cómo se usa](#cómo-se-usa)
- [Cómo funciona por dentro](#cómo-funciona-por-dentro)
- [Permisos y privacidad](#permisos-y-privacidad)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Tecnologías](#tecnologías)
- [Compilar y probar](#compilar-y-probar)
- [Diseño](#diseño)
- [Próximamente](#próximamente)
- [Autor](#autor)
- [Licencia](#licencia)

---

## Por qué existe

Grabar un vídeo hablando a cámara obliga a elegir: o te aprendes el texto, o lo lees de otro sitio y se te va la mirada. MyPrompter pone el guion en la misma pantalla con la que te grabas, pegado a la cámara, y lo sube solo a un ritmo cómodo.

## Qué hace

| | |
|---|---|
| **Tus guiones** | Dos pestañas, **Por grabar** y **Hechos**. Se cambia tocando o deslizando. Al guardar un vídeo, su guion pasa solo a Hechos, y al tocarlo puedes editarlo o volver a grabarlo. |
| **Texto junto a la cámara** | Se ven 3 líneas arriba, cerca del objetivo, para no desviar la mirada ni tapar la cara. No sale en el vídeo. |
| **Velocidad constante** | El texto sube siempre igual, a unas 150 palabras por minuto, sea corto o largo. |
| **Duración** | 1, 2, 5 minutos, el tiempo que quieras (icono del reloj) o **sin límite**. |
| **Aviso de tiempo** | Al escribir ves cuánto dura el guion, y te avisa si se pasa del tiempo elegido. |
| **Reloj con color** | Lo que dura ya el vídeo, con un punto: verde si vas a tiempo, rojo si te has pasado y gris si no hay límite. |
| **Cuenta atrás** | 3, 2, 1. Empieza a grabar en el 1, para dejar un segundo de aire al principio. |
| **Grabación** | Vertical, con la cámara frontal, sonido y hasta Full HD. |
| **Revisión** | Ves la toma y decides: **Repetir** o **Guardar** en la galería. |
| **Pegar de un toque** | Un icono mete en el guion el texto que tengas copiado. |
| **Menús al mantener pulsado** | En un guion: editar, copiar su texto, eliminarlo o devolverlo a Por grabar. En el texto: copiarlo entero, seleccionar un trozo o eliminarlo. |
| **Deslizar para eliminar** | Desliza una tarjeta a la izquierda y aparece la papelera. Para cambiar de pestaña con el dedo, desliza por la zona libre. |
| **Deshacer** | Al eliminar algo tienes unos segundos para recuperarlo. |
| **Guion de ejemplo** | Con la lista vacía, toca el logo y se carga uno de un minuto para probar la app. |

## Requisitos

- **Android 8 o posterior**
- Cámara y micrófono

## Instalación

1. Desde el móvil, abre la última versión en **[Releases](../../releases)** y descarga `MyPrompter.apk`.
2. Ábrela y permite instalar aplicaciones de esta fuente cuando Android lo pida.
3. La primera vez que grabes, acepta los permisos.

Para actualizar, instala la APK nueva encima: los guiones se conservan.

## Cómo se usa

1. **01 · Guion**: pulsa **Nuevo vídeo**, ponle un nombre y escribe el texto, o toca el icono de pegar si ya lo tienes copiado.
2. **02 · Duración**: elige el tiempo. Debajo verás cuánto dura el texto.
3. **03 · Grabar**: pulsa el botón redondo. Tras el 3, 2, 1, lee la línea que señala la marca roja.
4. Vuelve a pulsar el botón para parar. Si te pasas del tiempo, el punto del reloj se pone rojo, pero la grabación no se corta sola.
5. **04 · Guardar**: mira la toma y guárdala, o repítela. Los vídeos van a `Movies/MyPrompter`, con el nombre del guion, la fecha y la hora.

En **Hechos**, toca un guion para editarlo o **volver a grabarlo**. Para eliminar uno, desliza su tarjeta a la izquierda.

> [!TIP]
> No grabes la pantalla a la vez que usas MyPrompter: las dos aplicaciones piden el micrófono y una puede quedarse sin sonido.

## Cómo funciona por dentro

| | |
|---|---|
| **El texto no sale en el vídeo** | Es una capa de la pantalla. La cámara graba por su cuenta, sin pasar por ella. |
| **Velocidad** | 1,2 líneas por segundo. Se calcula en cada fotograma con el tiempo real, así que no se retrasa aunque el móvil vaya justo. |
| **Arranque** | El reloj empieza cuando la cámara avisa de que ya está grabando. El texto, un segundo después. |
| **Tomas** | Se graban en una carpeta privada. Solo llegan a la galería si pulsas Guardar; al repetir se borran. |
| **Si te llaman** | La toma se corta, pero la app intenta conservarla para que decidas. |
| **Guiones** | En una base de datos SQLite. Se guardan solos al salir de la pantalla. |

## Permisos y privacidad

| Permiso | Para qué |
|---|---|
| **Cámara y micrófono** | Grabar el vídeo |
| **Almacenamiento** | Guardar en la galería. Solo se pide en Android 9 o anterior |

MyPrompter no usa internet ni pide cuenta: los guiones y los vídeos se quedan en el móvil. El icono de pegar solo lee el texto copiado cuando lo tocas.

## Estructura del proyecto

```
MYPROMPTER
├── .github/
│   ├── workflows/apk.yml         Prueba, fabrica y publica la APK
│   ├── workflows/pruebas.yml     Pruebas en un móvil virtual
│   └── probar.sh                 Instala la app, la prueba y hace capturas
├── app/
│   ├── build.gradle.kts          Versión y dependencias
│   └── src/
│       ├── main/
│       │   ├── java/…/myprompter/
│       │   │   ├── ListaActivity.kt    Pestañas y guiones
│       │   │   ├── EditarActivity.kt   Texto y duración
│       │   │   ├── GrabarActivity.kt   Cámara, texto y revisión
│       │   │   ├── Avisos.kt           Menús y avisos con «Deshacer»
│       │   │   ├── FilaDeslizable.kt   Tarjeta que se desliza para eliminar
│       │   │   ├── BaseDatos.kt        Guiones en SQLite
│       │   │   ├── Galeria.kt          Guarda el vídeo
│       │   │   └── Guion.kt            Datos y cálculo del tiempo
│       │   └── res/              Pantallas, colores, textos e iconos
│       └── androidTest/          Pruebas automáticas
├── docs/                         Banner y capturas
├── firma/                        Firma de pruebas de la APK
├── README.md
├── CHANGELOG.md
└── LICENSE
```

## Tecnologías

| | |
|---|---|
| **Kotlin** | Lenguaje de la aplicación, con vistas nativas de Android |
| **CameraX** | Cámara y grabación de vídeo |
| **ViewPager2** | Pestañas que se deslizan |
| **SQLite** | Base de datos de los guiones |
| **UI Automator** | Pruebas que tocan la app como una persona |
| **GitHub Actions** | Prueba la app, compila la APK y la publica en Releases |

## Compilar y probar

Cada cambio en `main` pasa primero por un móvil virtual con Android 10 y pantalla de 1080 × 2340. Si algo falla, la APK no se publica. Las pruebas recorren la app entera:

- Escribir, pegar, vaciar, deshacer y guardar un guion.
- Los menús al mantener pulsado, también con la lista llena, y el cambio de pestaña deslizando.
- Deslizar una tarjeta para eliminarla, en las dos pestañas.
- Grabar una toma, comprobar que lleva imagen y sonido, y que llega a la galería.

Las capturas de la última prueba quedan en la rama [`capturas`](../../tree/capturas).

Para compilarla en tu equipo hacen falta JDK 17, el SDK de Android 35 y Gradle 8.9:

```bash
gradle :app:assembleDebug
```

La APK sale en `app/build/outputs/apk/debug/`. La versión se cambia en `app/build.gradle.kts`, junto con `CHANGELOG.md`.

> [!NOTE]
> La firma de `firma/` es pública y solo sirve para pruebas. Para publicar la aplicación en una tienda haría falta una firma privada.

## Diseño

Fondo oscuro y un solo color de señal, el rojo coral. Sigue la misma idea que mis otros programas: [VideoFetch](https://github.com/juangalisteo/videofetch), [StreamFetch](https://github.com/juangalisteo/streamfetch) y [Project Manager](https://github.com/juangalisteo/projectmanager).

| Color | Uso |
|---|---|
| ![#121417](https://img.shields.io/badge/%20-121417-121417?style=flat-square) `#121417` | Fondo |
| ![#1E2126](https://img.shields.io/badge/%20-1E2126-1E2126?style=flat-square) `#1E2126` | Tarjetas |
| ![#F5F6F7](https://img.shields.io/badge/%20-F5F6F7-F5F6F7?style=flat-square) `#F5F6F7` | Texto |
| ![#A6ADB8](https://img.shields.io/badge/%20-A6ADB8-A6ADB8?style=flat-square) `#A6ADB8` | Texto secundario |
| ![#FF6B57](https://img.shields.io/badge/%20-FF6B57-FF6B57?style=flat-square) `#FF6B57` | Acento: botón *Grabar*, marca de lectura y opciones elegidas |

## Próximamente

- [ ] Grabación en horizontal, con el texto pegado al lado de la cámara (v2.0.0)
- [ ] Tamaño de letra y pausa
- [ ] Cámara trasera
- [ ] Envío del vídeo al ordenador por wifi

## Autor

| | Papel | GitHub |
|---|---|---|
| **Juan Bautista Galisteo Marqués** | Autor y responsable del proyecto | [@juangalisteo](https://github.com/juangalisteo) |

## Licencia

Distribuido bajo la **Licencia Pública General de GNU v3.0** (GPL-3.0 o posterior). Consulta el archivo [LICENSE](LICENSE).

Puedes usar, estudiar, compartir y modificar MyPrompter. Si repartes una versión modificada, también tiene que publicarse bajo la GPL y con su código fuente.

Copyright © 2026 Juan Bautista Galisteo Marqués.

<p align="center"><sub>MyPrompter v1.4.0 · Juan Bautista Galisteo Marqués</sub></p>
