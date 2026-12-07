# E-Sports League Manager

Aplicación de escritorio en **Java Swing** para organizar una liga de e-sports "todos contra todos":
registras equipos, anotas o simulas los resultados y la tabla de posiciones se actualiza sola.
Al jugarse el último cruce el programa anuncia al campeón.

Trabajo final del curso **Lenguajes de Programación III**, Universidad Católica de Santa María.

## Integrantes

| Integrante | Aportes principales |
|---|---|
| Octavio Peña | Comandos (Command) con deshacer/rehacer, botones de historial, ordenar la tabla |
| Walter Figueroa | Eliminar equipo, aviso de campeón con aplausos, pestaña de estadísticas |
| Gabriel Cruz | Proyecto base (modelo, vistas, SQLite), estrategia «Por racha», `PersistenciaException`, ventana de equipo |

## Capturas

| Posiciones | Estadísticas |
|---|---|
| ![Posiciones](docs/capturas/01-posiciones.png) | ![Estadísticas](docs/capturas/03-estadisticas.png) |
| **Partidas** | **Campeón** |
| ![Partidas](docs/capturas/02-partidas.png) | ![Campeón](docs/capturas/04-campeon.png) |

Ventana para agregar un equipo:

![Agregar equipo](docs/capturas/05-dialogo-equipo.png)

## Cómo ejecutarlo

Necesitas **JDK 17 o superior**. El driver de SQLite ya viene en `lib/sqlite-jdbc.jar`.

**Opción 1: IntelliJ IDEA.** *File > Open* y elige la carpeta del proyecto (detecta el `pom.xml`).
Ejecuta `app.Main`.

**Opción 2: Eclipse.** *File > Import > Maven > Existing Maven Projects* y elige la carpeta.
Ejecuta `app.Main` como *Java Application*.

**Opción 3: Windows sin IDE.** Doble clic en `compilar.bat` y luego en `ejecutar.bat`.

**Opción 4: terminal (cualquier sistema).**

```bash
javac --release 17 -encoding UTF-8 -cp lib/sqlite-jdbc.jar -d out $(find src/main/java -name "*.java")
java -cp "out:lib/sqlite-jdbc.jar" app.Main        # en Windows usa ; en vez de :
```

Ejecútalo desde la carpeta del proyecto para que encuentre `sonidos/aplausos.wav`.
El torneo se guarda en `torneo.db`, en esa misma carpeta.

## Qué se puede hacer

| Acción | Atajo |
|---|---|
| Agregar equipo (nombre y nivel 1–100) | Ctrl+N |
| Eliminar el equipo seleccionado (con sus partidas) | Ctrl+Supr |
| Registrar un resultado / corregirlo en la pestaña Partidas | Ctrl+R |
| Simular todos los cruces pendientes con la estrategia elegida | Ctrl+M |
| Deshacer / Rehacer (también con los botones de la derecha) | Ctrl+Z / Ctrl+Y |
| Guardar / Cargar el torneo en SQLite | Ctrl+S / Ctrl+O |

Puntos: victoria 3, empate 1, derrota 0. Desempate: diferencia, victorias y nombre.
Haz clic en la cabecera de la tabla para ordenarla por cualquier columna.

## Estructura (MVC)

```
src/main/java
├── app/           Main: crea modelo, DAO, controlador y ventana dentro del EDT
├── modelo/        Torneo, Equipo, Partida, estrategias, TorneoListener, TorneoException
│                  (no usa Swing ni System.out)
├── controlador/   TorneoController, comandos, HistorialComandos, SimulacionWorker
├── persistencia/  TorneoDAO (SQLite/JDBC), PersistenciaException
└── vista/         VentanaPrincipal, PanelPosiciones, PanelPartidos, PanelEstadisticas,
                   TablaPosicionesModel, Dialogos
```

- **Modelo:** `Torneo.Estado` es inmutable y se valida solo: no deja equipos repetidos ni dos resultados del mismo cruce.
- **Vista:** solo muestra datos y llama al controlador. No crea clases del modelo (las estrategias se las da el controlador).
- **Controlador:** convierte lo que escribe el usuario, crea los comandos y lanza los `SwingWorker`.

## Patrones de diseño

| Patrón | Clases | Para qué lo usamos |
|---|---|---|
| **Observer** | `TorneoListener`, `Torneo.addListener/removeListener` | Cuando cambia el torneo se actualizan solas 4 partes: Posiciones, Partidas, Estadísticas y el aviso de campeón (un método de la ventana usado como observador). El modelo no conoce a ninguna. Al cerrar la ventana se dan de baja. |
| **Strategy** | `EstrategiaSimulacion`, `SimulacionAleatoria`, `SimulacionPorNivel`, `SimulacionPorRacha` | La forma de simular un partido se elige en el combo mientras corre el programa, sin `if` ni `switch`. Agregar otra estrategia es crear una clase nueva. |
| **Command** | `Comando`, `AgregarEquipoCmd`, `EliminarEquipoCmd`, `AgregarPartidasCmd`, `CorregirResultadoCmd`, `CambiarTorneoCmd`, `HistorialComandos` | Cada acción guarda lo justo para revertirse. Dos pilas: deshacer y rehacer. Una acción nueva vacía la pila de rehacer. |

## Swing

- **Básico:** `JFrame`, ventana "Agregar equipo" (`JDialog` propio en `Dialogos`), diálogos con `JOptionPane`, layouts `BorderLayout`, `FlowLayout`, `GridLayout` y `GridBagLayout`, `JLabel`, `JTextField`, `JButton`, `JComboBox`, `JList`, `JSlider`.
- **Avanzado:** `JTable` con `TablaPosicionesModel` (`AbstractTableModel`), renderer propio (líder y campeón) y ordenamiento; `JMenuBar` con atajos; `JTabbedPane`; `SwingWorker` con `JProgressBar` para simular, guardar y cargar; `SwingUtilities.invokeLater` en `Main`.

## Pruebas

`src/test/java/VerificarLiga.java` prueba validaciones, Observer, comandos, estrategias, `SwingWorker` y SQLite:

```bash
javac --release 17 -encoding UTF-8 -cp out -d out src/test/java/VerificarLiga.java
java -cp "out:lib/sqlite-jdbc.jar" VerificarLiga
```

## Uso de inteligencia artificial

Usamos **Claude** (IA de Anthropic) como apoyo para revisar el proyecto contra la rúbrica,
proponer mejoras y sugerir código para ellas. Cada integrante revisó, probó y subió su parte,
y podemos explicar y modificar todo el código.
