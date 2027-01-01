<h1 align="center">Adivinar el número</h1>

<p align="center">
  <a href="https://github.com/DerivadaDX/adivinar-el-numero/releases/latest">
    <img src="https://img.shields.io/github/v/release/DerivadaDX/adivinar-el-numero" alt="Última versión">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/license-GPL--3.0--only-blue" alt="Licencia GPL-3.0-only">
  </a>
</p>

Adivinar el número es un juego para Android que consiste en adivinar un número de cuatro cifras distintas que no empieza
con 0. Después de cada intento, el juego responde con dos indicadores:

- **Aciertos**: cantidad de cifras que están en el número y en la misma posición.
- **Regulares**: cantidad de cifras que están en el número, pero en otra posición.

Por ejemplo, si el número a adivinar es 5904 y se propone 4951, el resultado es 1 acierto (el 9) y 2 regulares (el 4 y
el 5).

<p align="center">
  <img src="docs/adivinar-el-numero.webp" width="320" alt="Partida con cuatro intentos en la que 4951 tiene 1 acierto y 2 regulares">
</p>

## Instalación

Adivinar el número está disponible en
[Google Play](https://play.google.com/store/apps/details?id=derivadadx.juegodelnumero) para Android 6.0 o posterior.

También se puede descargar el archivo `adivinar-el-numero-vX.Y.Z.apk` de la sección **Assets** de la
[última versión publicada](https://github.com/DerivadaDX/adivinar-el-numero/releases/latest) e instalarlo manualmente.

## Desarrollo local

Se necesitan Docker y `make`. El JDK, el SDK de Android y el emulador se instalan dentro de las imágenes de Docker.
Construir las imágenes implica aceptar las
[licencias del SDK de Android](https://developer.android.com/studio/terms).

```sh
make build
```

Compila la app y corre las verificaciones de `./gradlew build`, incluidos los tests. El APK de debug queda en
`app/build/outputs/apk/debug/`. Para correr solo los tests, ejecutar `make test`.

Para probar la app en un emulador con Android 16:

```sh
make emulator   # abre el emulador y ocupa la terminal hasta cerrarlo
make install    # en otra terminal: compila, instala y abre la app
```

El emulador necesita Linux con KVM y un escritorio con X11, y su imagen ocupa varios GB. El dispositivo virtual y las
cachés de Gradle y Maven se guardan en los volúmenes `adivinar-el-numero-avd`, `adivinar-el-numero-gradle` y
`adivinar-el-numero-maven`.

`make clean` borra los archivos generados por la compilación.

## Licencia

Copyright (c) 2017-2026 Iván Fernández (DerivadaDX)

Se permite redistribuir y modificar Adivinar el número bajo los términos de la
[Licencia Pública General de GNU](LICENSE), exclusivamente en su versión 3 (`GPL-3.0-only`).
