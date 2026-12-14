package com.example.batallanaval.view;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.CellState;
import com.example.batallanaval.model.board.Orientation;
import com.example.batallanaval.model.board.Ship;
import com.example.batallanaval.model.board.ShotResult;
import com.example.batallanaval.view.shapes.MarkerShapes;
import com.example.batallanaval.view.shapes.ShipShape;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

/**
 * Tablero reutilizable de 11x11 hecho con un {@link GridPane}.
 * <p>
 * La fila 0 muestra las letras A-J, la columna 0 muestra los números 1-10 y
 * el resto es la cuadrícula de juego de 10x10. Cada casilla es un
 * {@link StackPane} con estilo de agua. La misma clase sirve para el tablero
 * del humano, el de la máquina y el de verificación de la flota enemiga:
 * solo cambia si se dibujan o no los barcos y qué marcas se agregan.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class BoardView extends GridPane {

    /** Lado de una casilla, en píxeles. */
    public static final double DEFAULT_CELL_SIZE = 44;

    /** Estilo de una casilla donde el barco cabe. */
    private static final String VALID_CLASS = "cell-valid";
    /** Estilo de una casilla donde el barco no cabe. */
    private static final String INVALID_CLASS = "cell-invalid";

    private final double cellSize;
    private final StackPane[][] cells = new StackPane[Board.SIZE][Board.SIZE];
    private final List<Node> shipNodes = new ArrayList<>();

    /**
     * Crea un tablero con el tamaño de casilla por defecto.
     */
    public BoardView() {
        this(DEFAULT_CELL_SIZE);
    }

    /**
     * Crea un tablero con el tamaño de casilla indicado.
     *
     * @param cellSize lado de cada casilla, en píxeles
     */
    public BoardView(double cellSize) {
        this.cellSize = cellSize;
        setHgap(1);
        setVgap(1);
        getStyleClass().add("board-grid");
        buildGrid();
    }

    /**
     * Arma las etiquetas de coordenadas y las 100 casillas de agua.
     */
    private void buildGrid() {
        StackPane corner = new StackPane();
        corner.setPrefSize(cellSize, cellSize);
        corner.getStyleClass().add("board-corner");
        add(corner, 0, 0);

        for (int col = 0; col < Board.SIZE; col++) {
            Label letter = coordinateLabel(String.valueOf((char) ('A' + col)));
            add(letter, col + 1, 0);
        }

        for (int row = 0; row < Board.SIZE; row++) {
            Label number = coordinateLabel(String.valueOf(row + 1));
            add(number, 0, row + 1);
        }

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(cellSize, cellSize);
                cell.setMinSize(cellSize, cellSize);
                cell.setMaxSize(cellSize, cellSize);
                cell.getStyleClass().add("board-cell");
                add(cell, col + 1, row + 1);
                cells[row][col] = cell;
            }
        }
    }

    /**
     * Crea una etiqueta de coordenada (letra o número) del tamaño de una casilla.
     *
     * @param text texto de la etiqueta
     * @return la etiqueta configurada
     */
    private Label coordinateLabel(String text) {
        Label label = new Label(text);
        label.setPrefSize(cellSize, cellSize);
        label.setMinSize(cellSize, cellSize);
        label.setMaxSize(cellSize, cellSize);
        label.setAlignment(Pos.CENTER);
        label.getStyleClass().add("board-coordinate");
        return label;
    }

    /**
     * Dibuja los barcos del tablero indicado usando {@link ShipShape}.
     * Si el barco es horizontal se ocupa un {@code columnSpan} igual a su
     * tamaño; si es vertical se ocupa un {@code rowSpan} igual a su tamaño.
     *
     * @param board tablero cuyos barcos se quieren dibujar
     */
    public void drawShips(Board board) {
        clearShips();
        for (Ship ship : board.getShips()) {
            ShipShape shape = new ShipShape(ship.getType(), ship.getOrientation(), cellSize);
            shape.setMouseTransparent(true);
            int colSpan = ship.getOrientation() == Orientation.HORIZONTAL
                    ? ship.getType().getSize() : 1;
            int rowSpan = ship.getOrientation() == Orientation.VERTICAL
                    ? ship.getType().getSize() : 1;
            add(shape,
                    ship.getStart().col() + 1,
                    ship.getStart().row() + 1,
                    colSpan,
                    rowSpan);
            shipNodes.add(shape);
        }
    }

    /**
     * Quita los dibujos de barcos que se hayan agregado al tablero.
     */
    public void clearShips() {
        getChildren().removeAll(shipNodes);
        shipNodes.clear();
    }

    /**
     * Dibuja una marca de disparo en una casilla usando {@link MarkerShapes}.
     *
     * @param row    fila de la casilla (0 a 9)
     * @param col    columna de la casilla (0 a 9)
     * @param result resultado del disparo: agua, tocado o hundido
     */
    public void drawMarker(int row, int col, ShotResult result) {
        Node marker = MarkerShapes.forResult(result, cellSize);
        marker.setMouseTransparent(true);
        getCell(row, col).getChildren().add(marker);
    }

    /**
     * Quita todas las marcas de disparo de las casillas.
     */
    public void clearMarkers() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                cells[row][col].getChildren().clear();
            }
        }
    }

    /**
     * Dibuja un tablero completo: opcionalmente sus barcos y las marcas de
     * todos los disparos que ya recibió.
     *
     * @param board     tablero a dibujar
     * @param showShips true para dibujar también los barcos
     */
    public void render(Board board, boolean showShips) {
        clearShips();
        clearMarkers();
        if (showShips) {
            drawShips(board);
        }
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                CellState state = board.getCellState(row, col);
                if (state == CellState.WATER) {
                    drawMarker(row, col, ShotResult.WATER);
                } else if (state == CellState.HIT) {
                    drawMarker(row, col, ShotResult.HIT);
                } else if (state == CellState.SUNK) {
                    drawMarker(row, col, ShotResult.SUNK);
                }
            }
        }
    }

    /**
     * Pinta una casilla como válida o inválida mientras se arrastra un barco.
     * Las coordenadas fuera del tablero se ignoran.
     *
     * @param row   fila (0 a 9)
     * @param col   columna (0 a 9)
     * @param valid true para verde; false para rojo
     */
    public void highlightCell(int row, int col, boolean valid) {
        if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE) {
            return;
        }
        StackPane cell = cells[row][col];
        cell.getStyleClass().removeAll(VALID_CLASS, INVALID_CLASS);
        cell.getStyleClass().add(valid ? VALID_CLASS : INVALID_CLASS);
    }

    /**
     * Quita el resaltado de todas las casillas.
     */
    public void clearHighlights() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                cells[row][col].getStyleClass().removeAll(VALID_CLASS, INVALID_CLASS);
            }
        }
    }

    /**
     * Devuelve la casilla visual de una posición del tablero.
     *
     * @param row fila (0 a 9)
     * @param col columna (0 a 9)
     * @return el {@link StackPane} de esa casilla
     */
    public StackPane getCell(int row, int col) {
        return cells[row][col];
    }

    /**
     * @return lado de una casilla, en píxeles
     */
    public double getCellSize() {
        return cellSize;
    }
}
