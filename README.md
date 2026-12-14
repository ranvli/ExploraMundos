# ExploraMundos

Juego de exploración en Java Swing. Cada pulsación se aplica directamente al tablero mientras se dibujan los sprites originales.

## Jugar

Abre **Archivo → Jugar mundo aleatorio** para iniciar a pantalla completa. El ancho del tablero se adapta al monitor y puedes alcanzar todos los diamantes caminando.

Para jugar un nivel clásico, abre **Archivo → Administrador de Datos → Cargar mapa**, elige un mundo dentro de `Mundos` (por ejemplo, `5x5`), y después selecciona **Archivo → Jugar**.

| Tecla | Acción |
| --- | --- |
| Flechas | Caminar una casilla |
| Espacio | Saltar dos casillas en la dirección actual |
| E | Escarbar en la casilla actual |
| Esc | Volver al menú principal |

Si escarbas una bomba, verás la explosión y perderás una vida. Tras el aviso reapareces en el punto de partida. Perder la última vida termina la partida.

## Ejecutar desde el código fuente

Con un JDK 11 o posterior y Apache Ant, ejecuta estos comandos desde la raíz del repositorio.

```text
cd ExploraMundos-final/ExploraMundos-final
ant run
```

También puedes compilar y abrir el juego sin Ant desde PowerShell.

```powershell
cd ExploraMundos-final/ExploraMundos-final
New-Item -ItemType Directory -Force out/classes | Out-Null
$fuentes = Get-ChildItem src -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName
javac --release 11 -encoding UTF-8 -cp dist/lib/AbsoluteLayout.jar -d out/classes @fuentes
if ($LASTEXITCODE -eq 0) { java -cp 'out/classes;src;dist/lib/AbsoluteLayout.jar' capaInterfaz.Principal }
```

El JAR histórico en `dist` corresponde a la entrega universitaria. Compila desde `src` para jugar con el teclado.
