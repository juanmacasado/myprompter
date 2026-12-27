# Changelog · MyPrompter

Cambios importantes, de la versión más nueva a la más antigua. Versiones según [Semantic Versioning](https://semver.org/lang/es/).

## [1.4.0] · 2026-12-27

### Añadido

- Logo en la pantalla principal cuando no hay guiones: al tocarlo se carga el guion de ejemplo, **#MyPrompter**.
- Al mantener pulsado un guion de la lista: editar, copiar su texto o eliminarlo.
- Al mantener pulsado el texto dentro de un guion: copiarlo entero, seleccionar un trozo o eliminarlo.
- Cambio entre **Por grabar** y **Hechos** deslizando con el dedo.
- Al deslizar una tarjeta a la izquierda aparece la papelera; si se desliza hasta más de la mitad, se elimina.
- Pruebas automáticas en un móvil virtual antes de publicar cada APK.
- Aviso con **Deshacer** al eliminar un guion o su texto, en vez de preguntar cada vez.

### Cambiado

- El botón principal pasa a llamarse **Nuevo vídeo** y lleva icono.
- Hechos muestra el logo cuando está vacío.
- Volver y borrar son iconos redondos, como en la pantalla de grabar. La papelera deja el guion en blanco sin salir de la pantalla.
- Al guardar sin texto, la app avisa en vez de salir.
- Tarjetas más pequeñas, con solo el nombre del guion. En Hechos, al tocarlas se puede editar o volver a grabar.
- El guion de ejemplo ya no aparece solo al instalar la app.

### Corregido

- El menú de una tarjeta de abajo salía cortado: ahora se abre hacia arriba.
- Al revisar la toma, la barra del móvil podía tapar los botones.

## [1.3.0] · 2026-12-27

### Añadido

- Icono para pegar dentro del recuadro del guion: mete de un toque el texto copiado. Se ve mientras el recuadro está vacío.
- Guion de prueba de un minuto, que viene con la app.

### Cambiado

- El texto sube siempre a la misma velocidad, unas 150 palabras por minuto. Antes, un guion corto iba más lento para llenar el tiempo elegido.
- El tiempo elegido ya no cambia la velocidad: sirve para el punto verde o rojo del reloj.
- Al escribir, la app dice cuánto dura el guion y avisa si se pasa del tiempo.
- Con la lista vacía pone solo «Aún no tienes guiones».

## [1.2.2] · 2026-12-27

### Cambiado

- Cuenta atrás **3, 2, 1**, sin GO!. La cámara empieza a grabar en el 1 y el texto arranca un segundo después.
- El reloj cuenta desde que empieza a grabar, así marca lo que dura el vídeo.
- El texto descuenta ese segundo, para que el vídeo entero dure lo elegido.

## [1.2.1] · 2026-12-27

### Cambiado

- El botón para poner otra duración es un icono de reloj. Al elegir un tiempo, el botón se marca y lo muestra.

## [1.2.0] · 2026-12-27

### Cambiado

- Cuenta atrás **3, 2, 1, GO!**. La cámara empieza a grabar en el 2 y el texto arranca en el GO!, así el vídeo tiene unos dos segundos de aire al principio.
- Si paras antes del GO!, la toma se descarta y vuelves a empezar.

## [1.1.0] · 2026-12-27

### Añadido

- Botón redondo para volver atrás, a la derecha del de grabar. Se esconde mientras se graba.
- Duración **Sin límite**: el guion sube a un ritmo cómodo, unas 150 palabras por minuto.

### Cambiado

- El reloj muestra solo el tiempo que llevas, con un punto de color: verde a tiempo, rojo si te pasas y gris sin límite.
- Duraciones: 1, 2, 5 minutos, otra y sin límite.

## [1.0.2] · 2026-12-27

### Cambiado

- Al grabar, el guion empieza justo donde empieza la imagen, sin pisar la franja negra de arriba, y se ven 3 líneas.

## [1.0.1] · 2026-12-27

### Cambiado

- El nombre con el que se guarda el guion y el vídeo tiene su propio recuadro, con el borde en rojo coral.

## [1.0.0] · 2026-12-27

Primera versión.

### Añadido

- Lista de guiones con dos pestañas: **Por grabar** y **Hechos**.
- Editor con título, texto y duración (1, 2, 3, 5 minutos u otra). Guarda solo al salir.
- Aviso cuando el texto es demasiado largo para el tiempo elegido, con una duración recomendada.
- Grabación en vertical con la cámara frontal, hasta Full HD, con cuenta atrás de 3 segundos.
- El guion sube solo, a la velocidad justa para la duración elegida. Se ven 4 líneas para no tapar la cara, y el texto no sale en el vídeo.
- Revisión de la toma: verla, repetirla o guardarla en la galería (`Movies/MyPrompter`).
- La APK se fabrica y se publica sola con GitHub Actions.
