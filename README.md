# Charadas

Juego de charadas para Android. Todas las palabras están en la carpeta [`categorias/`](categorias/).

## Agregar palabras

Abre un archivo de `categorias/` y escribe una palabra por línea. Si pones algo entre
paréntesis al final, como `Sombras (Julio Jaramillo)`, sale en pequeño debajo de la palabra.

## Agregar una categoría

Crea un archivo `.txt` en `categorias/`, dentro de la carpeta que quieras. Cada carpeta es un
grupo (una pestaña en la pantalla de inicio) y cada archivo una categoría. Una carpeta nueva crea
un grupo nuevo. Los archivos sueltos aparecen en "Generales".

El nombre sale del archivo: `deportes/juegos_de_mesa.txt` se ve como "Juegos de mesa". Para
ponerle tildes, emoji u otro nombre, escribe un título en la primera línea del archivo:

```
# ⚽ Fútbol
```

Para quitar una categoría, borra su archivo.

## Cómo se juega

Elige una o varias categorías y toca "Empezar". Toca la pantalla, ponte el teléfono en la frente
con la pantalla hacia los demás y, tras 5 segundos, empieza el turno. Inclínalo hacia adelante si
adivinaste o hacia atrás para pasar; levántalo para ver la siguiente palabra.

## Generar el APK

Después de cualquier cambio:

```bash
./gradlew apk
```

Crea `charadas.apk` en esta carpeta. Instálalo encima del anterior.
Requiere JDK 17 y el SDK de Android (plataforma 34).

También puedes descargar el APK más reciente desde
[Releases](https://github.com/christianzunalargo2/charade-game/releases/latest).
