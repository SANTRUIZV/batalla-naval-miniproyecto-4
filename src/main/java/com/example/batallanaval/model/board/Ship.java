package com.example.batallanaval.model.board;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Barco colocado en el tablero.
 * <p>
 * Guarda las casillas que ocupa y cuáles de ellas ya fueron tocadas.
 * Un barco se hunde cuando todas sus casillas están tocadas.
 * <p>
 * No se crea con {@code new} desde afuera del paquete: se usa
 * {@link ShipFactory#createShip(ShipType, Coordinate, Orientation)}.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class Ship implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Tipo del barco. */
    private final ShipType type;
    /** Horizontal o vertical. */
    private final Orientation orientation;
    /** Casillas que ocupa, desde la primera. */
    private final List<Coordinate> cells;
    /** Casillas que ya recibieron un disparo (un Set no guarda repetidos). */
    private final Set<Coordinate> hitCells;

    /**
     * Crea un barco que empieza en {@code start} y crece según su orientación.
     *
     * @param type        tipo del barco (define cuántas casillas ocupa)
     * @param start       primera casilla (la de más arriba o la de más a la izquierda)
     * @param orientation hacia dónde crece el barco
     */
    Ship(ShipType type, Coordinate start, Orientation orientation) {
        this.type = type;
        this.orientation = orientation;
        this.cells = cellsFor(type, start.row(), start.col(), orientation);
        this.hitCells = new HashSet<>();
    }

    /**
     * Calcula las casillas que ocuparía un barco, sin revisar si caben en el tablero.
     * <p>
     * Ejemplo: un submarino (3 casillas) horizontal en la fila 2, columna 4
     * ocupa (2,4), (2,5) y (2,6).
     *
     * @param type        tipo del barco
     * @param row         fila de la primera casilla
     * @param col         columna de la primera casilla
     * @param orientation hacia dónde crece el barco
     * @return lista con una coordenada por cada casilla del barco
     */
    static List<Coordinate> cellsFor(ShipType type, int row, int col, Orientation orientation) {
        List<Coordinate> result = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            if (orientation == Orientation.HORIZONTAL) {
                result.add(new Coordinate(row, col + i));
            } else {
                result.add(new Coordinate(row + i, col));
            }
        }
        return result;
    }

    /**
     * @return tipo del barco
     */
    public ShipType getType() {
        return type;
    }

    /**
     * @return orientación del barco
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * @return primera casilla del barco (la de más arriba o la de más a la izquierda)
     */
    public Coordinate getStart() {
        return cells.get(0);
    }

    /**
     * @return casillas que ocupa el barco; la lista no se puede modificar
     */
    public List<Coordinate> getCells() {
        return Collections.unmodifiableList(cells);
    }

    /**
     * Indica si el barco ocupa una casilla.
     *
     * @param row fila
     * @param col columna
     * @return true si alguna de sus casillas es (row, col)
     */
    public boolean occupies(int row, int col) {
        return cells.contains(new Coordinate(row, col));
    }

    /**
     * Marca como tocada una casilla del barco.
     *
     * @param row fila del disparo
     * @param col columna del disparo
     */
    void registerHit(int row, int col) {
        Coordinate shot = new Coordinate(row, col);
        if (cells.contains(shot)) {
            hitCells.add(shot);
        }
    }

    /**
     * @return true si todas sus casillas fueron tocadas
     */
    public boolean isSunk() {
        return hitCells.size() == cells.size();
    }
}
