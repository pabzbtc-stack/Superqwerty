# Superqwerty

Teclado para Android en español e inglés, con tres sugerencias de texto predictivo, emojis y la tecla Intro abajo a la derecha.

## Funciones

- Aspecto oscuro y plano con acento turquesa: teclas sin recuadro, números pequeños sobre la fila de arriba, y emojis e Intro en botones redondos.
- Teclado QWERTY en español (con ñ) y en inglés. Se cambia con el botón ES/EN a la derecha de las sugerencias.
- Mantén pulsada una tecla de la fila de arriba para escribir su número.
- Tres sugerencias arriba. La mejor va en el centro, y el teclado aprende las palabras que más usas.
- Botón de emojis a la izquierda de la barra espaciadora, con una pestaña de recientes.
- Intro abajo a la derecha: salta de línea en los chats y en las notas.
- Mantén pulsado el espacio para abrir el selector de teclados y volver a FlorisBoard u otro.
- Mantén pulsada una vocal y elige la tilde en la barra de arriba (á, é, ü…).
- Doble espacio escribe un punto. Toca ⇧ dos veces para bloquear las mayúsculas.

## Privacidad

- No pide el permiso de Internet, así que Android no le deja enviar nada fuera del móvil.
- No usa ninguna librería externa: todo el código está en `app/src/main/java`.
- Las palabras aprendidas se guardan solo en el almacenamiento privado de la app y nunca se copian a la nube (`allowBackup=false`).
- En los campos de contraseña no muestra sugerencias ni guarda nada.
- Tampoco guarda nada cuando la app está en modo incógnito, por ejemplo en una pestaña privada del navegador.
- Desde la app puedes desactivar el aprendizaje o borrar todo lo aprendido.

## Compilar el APK sin ordenador (GitHub)

1. Crea una cuenta en github.com y un repositorio nuevo (puede ser privado).
2. Descomprime el zip en un ordenador y arrastra todo el contenido de la carpeta a la página del repositorio («Add file → Upload files»), con la carpeta `.github` incluida. Desde el móvil las carpetas no se suben bien.
3. Ve a la pestaña **Actions**. La compilación empieza sola y tarda unos 3 o 4 minutos.
4. Cuando termine, ve a **Releases** y descarga `Superqwerty.apk` desde el móvil.
5. Ábrelo y permite «instalar apps desconocidas» si Android te lo pide.
6. Abre Superqwerty y sigue los pasos: «Activar teclado» y luego «Elegir teclado».

Cada vez que subas un cambio, GitHub compila una versión nueva.

## Compilar con Android Studio

Abre la carpeta y pulsa Run, o ejecuta `./gradlew assembleDebug`.
