# Batalla Naval

Mini proyecto 4 del curso **750014C Fundamentos de Programación Orientada a Eventos**, Universidad del Valle.

Juego de estrategia hecho en Java con JavaFX. El jugador humano se enfrenta a la máquina: cada uno coloca su flota de 10 barcos en un tablero de 10x10 y luego dispara al tablero del otro para hundir sus barcos. Gana el primero que hunda toda la flota enemiga.

<!-- Agregar la captura cuando la ventana de batalla esté lista: -->
<!-- ![Captura del juego](docs/captura.png) -->

## Integrantes

- Santiago Ruiz Vanegas
- Jose Luis Valencia
- Juan Manuel Cadena

## Reglas

**Flota de cada jugador**

| Barco | Casillas | Cantidad |
|---|---|---|
| Portaaviones | 4 | 1 |
| Submarino | 3 | 2 |
| Destructor | 2 | 3 |
| Fragata | 1 | 4 |

**Cómo se juega**

1. El jugador arrastra sus barcos al **tablero de posición**, en horizontal o en vertical. No se pueden montar unos sobre otros ni salirse del tablero. La máquina coloca los suyos al azar.
2. Antes de empezar se puede ver la flota de la máquina, solo para verificar que el juego funciona bien.
3. En la batalla, el jugador dispara en el **tablero principal** (el territorio de la máquina):
   - **Agua** (X): no había barco. Pasa el turno.
   - **Tocado** (bomba): le dio a un barco que aún tiene casillas sanas. Vuelve a disparar.
   - **Hundido** (llama): le dio a la última casilla sana del barco. Se marca el barco completo y vuelve a disparar.
4. La máquina dispara al azar sin repetir casillas, con las mismas reglas.
5. Después de cada disparo la partida se guarda sola. Al abrir el juego otra vez se puede continuar la partida o empezar una nueva.

## Cómo ejecutarlo

Requisitos: JDK 17 o superior y Maven (IntelliJ IDEA ya trae Maven).

- **IntelliJ IDEA:** abrir la carpeta del proyecto y ejecutar la clase `Launcher`.
- **Terminal:**

  ```bash
  mvn clean javafx:run
  ```

Para generar la documentación Javadoc en IntelliJ: **Tools → Generate JavaDoc...**, elegir la carpeta de salida `javadoc/` (está en el `.gitignore`) y en *Other command line arguments* poner `-encoding UTF-8`.

## Estructura (Modelo-Vista-Controlador)

```
src/main/java/com/example/batallanaval/
├── Main.java, Launcher.java           Inicio de la aplicación
├── model/
│   ├── board/
│   │   ├── Coordinate.java            Casilla (fila, columna) y su nombre, ej. "C7"
│   │   ├── ShipType.java              Tipos de barco: tamaño y cantidad
│   │   ├── Orientation.java           Horizontal o vertical
│   │   ├── Ship.java                  Barco: casillas que ocupa y cuáles están tocadas
│   │   ├── ShipFactory.java           Crea los barcos y arma la flota (Factory Method)
│   │   ├── CellState.java             Estado de una casilla
│   │   ├── ShotResult.java            Agua, tocado o hundido
│   │   └── Board.java                 Tablero 10x10: colocación y disparos
│   ├── exceptions/
│   │   ├── InvalidPlacementException  Marcada: el barco no cabe ahí
│   │   └── CellAlreadyShotException   No marcada: ya se disparó en esa casilla
│   ├── game/                          Lógica del juego (Facade), Observer e hilo de la máquina
│   ├── machine/                       Estrategia de disparo de la máquina (Strategy)
│   └── persistence/                   Guardado en archivo plano y serializable
├── view/
│   ├── shapes/
│   │   ├── ShipShape.java             Barco hecho con figuras 2D
│   │   └── MarkerShapes.java          X de agua, bomba de tocado y llama de hundido
│   └── alert/                         Alertas
└── controller/                        Controladores y adaptador de mouse
```

## Requisitos del enunciado

| Requisito | Dónde está |
|---|---|
| Interfaz gráfica con UX/UI | Ventanas de inicio, colocación y batalla, con `styles.css` |
| Arquitectura MVC | Paquetes `model`, `view` y `controller` |
| Javadoc | Clases y métodos documentados en español, con `package-info.java` por paquete |
| Git y GitHub | Ramas `SRV`, `JLV` y `JMC`, con Pull Requests hacia `main` |
| Estructuras de datos | Matriz `CellState[10][10]` y `ArrayList<Ship>` en `Board`; `HashSet` de casillas tocadas en `Ship`; cola con los disparos pendientes de la máquina |
| Excepción marcada propia | `InvalidPlacementException extends Exception`, la lanza `Board.placeShip` |
| Excepción no marcada propia | `CellAlreadyShotException extends RuntimeException`, la lanza `Board.receiveShot` |
| Excepciones de Java | `IllegalArgumentException` en `Board.receiveShot` (casilla fuera del tablero); `IOException` y `ClassNotFoundException` al guardar y cargar |
| Archivo plano | Nickname y barcos hundidos |
| Archivo serializable | Los tableros (`Board`, `Ship` y `Coordinate` son `Serializable`) |
| Figuras 2D | `ShipShape` (`Rectangle`, `Polygon`, `Circle`) y `MarkerShapes` (`Line`, `Circle`, `QuadCurve`, `Path`) |

## Patrones de diseño

| Patrón | Tipo | Clase | Para qué |
|---|---|---|---|
| Factory Method | Creacional | `ShipFactory` | Es el único lugar donde se crean barcos. El constructor de `Ship` no es público. `createFleet()` arma la flota a partir de `ShipType`. |
| Adapter | Estructural | `CellMouseAdapter` | Clase adaptadora de eventos de mouse: se hereda solo el método que se usa. |
| Facade | Estructural | `Game` | El controlador solo habla con `Game`, no con los tableros, la máquina y el guardado por separado. |
| Strategy | Comportamiento | `IShotStrategy` | Define cómo escoge casilla la máquina. |
| Observer | Comportamiento | `IGameObserver` | El modelo avisa los disparos y el controlador redibuja la vista. |

## Cómo funciona el tablero

- **Casillas:** `Board` guarda una matriz `CellState[10][10]`. Cada casilla puede ser `EMPTY` (agua), `SHIP` (barco sano), `WATER` (disparo al agua), `HIT` (tocado) o `SUNK` (hundido). Filas y columnas van de 0 a 9; `Coordinate.toLabel()` las convierte a la forma que ve el jugador (`A1` a `J10`).
- **Colocar un barco:** `Ship.cellsFor` calcula las casillas que ocuparía. `canPlace` revisa que todas estén dentro del tablero y vacías. `placeShip` hace lo mismo pero lanza `InvalidPlacementException` con el motivo: se sale, choca con otro barco o ya están todos los de ese tipo.
- **Flota al azar:** `placeFleetRandomly` recorre la lista de `ShipFactory.createFleet()` y, para cada barco, prueba fila, columna y orientación al azar hasta que quepa.
- **Disparo:** `receiveShot` marca agua si no hay barco. Si hay barco, le registra el golpe: si todas sus casillas están tocadas devuelve `SUNK` y marca el barco completo como hundido; si no, devuelve `HIT`.
- **Tamaño del tablero:** está en la constante `Board.SIZE`. Si se quiere cambiar, se cambia solo ahí.

## Cómo se dibujan las figuras

- **Barcos (`ShipShape`):** casco con un `Rectangle` de esquinas redondeadas, proa con un `Polygon` de tres puntos, una escotilla (`Circle`) por casilla y una torre (`Rectangle`) en el portaaviones y los submarinos. Cada tipo tiene un color. Las medidas se calculan como si el barco fuera horizontal; si es vertical se intercambian x e y, en lugar de rotarlo.
- **Agua:** X roja con dos `Line`.
- **Tocado:** bomba con un `Circle`, mecha con una `QuadCurve` y chispa con otro `Circle`.
- **Hundido:** llama con un `Path` de cuatro `QuadCurveTo`, con una llama más pequeña adentro.
