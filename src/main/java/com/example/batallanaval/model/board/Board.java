package com.example.batallanaval.model.board;

import com.example.batallanaval.model.exceptions.CellAlreadyShotException;
import com.example.batallanaval.model.exceptions.InvalidPlacementException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Tablero de 10x10 de un jugador: su flota y los disparos que ha recibido.
 * <p>
 * Estructuras de datos que usa:
 * <ul>
 *   <li>Una matriz {@code CellState[10][10]} con el estado de cada casilla
 *       (agua, barco, X, tocado o hundido).</li>
 *   <li>Un {@code ArrayList<Ship>} con los barcos colocados.</li>
 * </ul>
 * Es {@link Serializable} para poder guardar la partida en un archivo.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class Board implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Cantidad de filas y de columnas. */
    public static final int SIZE = 10;

    /** Estado de cada casilla: grid[fila][columna]. */
    private final CellState[][] grid;

    /** Barcos colocados en el tablero. */
    private final List<Ship> ships;

    /**
     * Crea un tablero vacío: todo es agua y no hay barcos.
     */
    public Board() {
        grid = new CellState[SIZE][SIZE];
        ships = new ArrayList<>();
        clear();
    }

    /**
     * Quita todos los barcos y deja todas las casillas en agua.
     */
    public void clear() {
        ships.clear();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                grid[row][col] = CellState.EMPTY;
            }
        }
    }

    // ------------------------------------------------------------------
    // Colocación de barcos (HU-1 y HU-4)
    // ------------------------------------------------------------------

    /**
     * Indica si un barco cabe en esa posición: todas sus casillas quedan
     * dentro del tablero y ninguna está ocupada por otro barco.
     * <p>
     * La vista lo usa mientras el jugador arrastra un barco, para pintar
     * las casillas de verde o de rojo.
     *
     * @param type        tipo del barco
     * @param row         fila de la primera casilla
     * @param col         columna de la primera casilla
     * @param orientation hacia dónde crece el barco
     * @return true si se puede colocar ahí
     */
    public boolean canPlace(ShipType type, int row, int col, Orientation orientation) {
        for (Coordinate cell : Ship.cellsFor(type, row, col, orientation)) {
            if (!isInside(cell.row(), cell.col())) {
                return false;
            }
            if (grid[cell.row()][cell.col()] != CellState.EMPTY) {
                return false;
            }
        }
        return true;
    }

    /**
     * Coloca un barco en el tablero.
     *
     * @param type        tipo del barco
     * @param row         fila de la primera casilla
     * @param col         columna de la primera casilla
     * @param orientation hacia dónde crece el barco
     * @return el barco colocado
     * @throws InvalidPlacementException si ya están todos los barcos de ese tipo,
     *                                   si el barco se sale del tablero o si
     *                                   queda encima de otro barco
     */
    public Ship placeShip(ShipType type, int row, int col, Orientation orientation)
            throws InvalidPlacementException {
        if (countPlaced(type) >= type.getCount()) {
            throw new InvalidPlacementException(
                    "Ya colocaste todos los barcos de tipo " + type.getDisplayName());
        }
        List<Coordinate> cells = Ship.cellsFor(type, row, col, orientation);
        for (Coordinate cell : cells) {
            if (!isInside(cell.row(), cell.col())) {
                throw new InvalidPlacementException(
                        "El " + type.getDisplayName() + " se sale del tablero");
            }
        }
        for (Coordinate cell : cells) {
            if (grid[cell.row()][cell.col()] != CellState.EMPTY) {
                throw new InvalidPlacementException(
                        "El " + type.getDisplayName() + " queda encima de otro barco");
            }
        }

        Ship ship = ShipFactory.createShip(type, new Coordinate(row, col), orientation);
        for (Coordinate cell : ship.getCells()) {
            grid[cell.row()][cell.col()] = CellState.SHIP;
        }
        ships.add(ship);
        return ship;
    }

    /**
     * Quita un barco del tablero y deja sus casillas en agua.
     * Sirve para mover un barco mientras se arma la flota.
     *
     * @param ship barco a quitar; si no está en el tablero no pasa nada
     */
    public void removeShip(Ship ship) {
        if (ships.remove(ship)) {
            for (Coordinate cell : ship.getCells()) {
                grid[cell.row()][cell.col()] = CellState.EMPTY;
            }
        }
    }

    /**
     * Borra la flota actual y coloca los 10 barcos al azar.
     * <p>
     * Para cada barco prueba una fila, una columna y una orientación al azar,
     * y repite hasta encontrar un lugar donde quepa. Lo usan la máquina
     * (HU-4) y el botón "Aleatorio" de la ventana de colocación.
     */
    public void placeFleetRandomly() {
        clear();
        Random random = new Random();
        for (ShipType type : ShipFactory.createFleet()) {
            boolean placed = false;
            while (!placed) {
                int row = random.nextInt(SIZE);
                int col = random.nextInt(SIZE);
                Orientation orientation = random.nextBoolean()
                        ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                if (canPlace(type, row, col, orientation)) {
                    try {
                        placeShip(type, row, col, orientation);
                        placed = true;
                    } catch (InvalidPlacementException e) {
                        // No debería pasar porque canPlace ya lo revisó;
                        // si pasa, se intenta con otra posición.
                    }
                }
            }
        }
    }

    /**
     * @return true si están colocados los 10 barcos
     */
    public boolean isFleetComplete() {
        return ships.size() == ShipType.totalShips();
    }

    /**
     * Devuelve los barcos que faltan por colocar, uno por elemento.
     * Por ejemplo, si solo falta una fragata y un destructor,
     * devuelve {@code [DESTROYER, FRIGATE]}.
     *
     * @return tipos de barco que faltan, del más grande al más pequeño
     */
    public List<ShipType> getPendingShips() {
        List<ShipType> pending = new ArrayList<>();
        for (ShipType type : ShipType.values()) {
            int missing = type.getCount() - countPlaced(type);
            for (int i = 0; i < missing; i++) {
                pending.add(type);
            }
        }
        return pending;
    }

    /**
     * Cuenta cuántos barcos de un tipo ya están en el tablero.
     *
     * @param type tipo de barco
     * @return cantidad colocada de ese tipo
     */
    public int countPlaced(ShipType type) {
        int count = 0;
        for (Ship ship : ships) {
            if (ship.getType() == type) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------
    // Disparos (HU-2 y HU-4)
    // ------------------------------------------------------------------

    /**
     * Recibe un disparo en una casilla.
     * <ul>
     *   <li>Si no hay barco: la casilla queda como {@code WATER} y devuelve {@code WATER}.</li>
     *   <li>Si hay barco y todavía le quedan casillas sanas: la casilla queda
     *       como {@code HIT} y devuelve {@code HIT}.</li>
     *   <li>Si era la última casilla sana del barco: <b>todas</b> las casillas
     *       del barco quedan como {@code SUNK} y devuelve {@code SUNK}.</li>
     * </ul>
     *
     * @param row fila del disparo
     * @param col columna del disparo
     * @return agua, tocado o hundido
     * @throws IllegalArgumentException si la casilla está fuera del tablero
     * @throws CellAlreadyShotException si ya se había disparado ahí
     */
    public ShotResult receiveShot(int row, int col) {
        if (!isInside(row, col)) {
            throw new IllegalArgumentException(
                    "La casilla (" + row + ", " + col + ") está fuera del tablero");
        }
        if (wasShot(row, col)) {
            throw new CellAlreadyShotException(new Coordinate(row, col));
        }

        if (grid[row][col] == CellState.EMPTY) {
            grid[row][col] = CellState.WATER;
            return ShotResult.WATER;
        }

        Ship ship = getShipAt(row, col);
        ship.registerHit(row, col);
        if (ship.isSunk()) {
            for (Coordinate cell : ship.getCells()) {
                grid[cell.row()][cell.col()] = CellState.SUNK;
            }
            return ShotResult.SUNK;
        }
        grid[row][col] = CellState.HIT;
        return ShotResult.HIT;
    }

    /**
     * @param row fila
     * @param col columna
     * @return true si ya se disparó en esa casilla
     */
    public boolean wasShot(int row, int col) {
        CellState state = grid[row][col];
        return state == CellState.WATER || state == CellState.HIT || state == CellState.SUNK;
    }

    // ------------------------------------------------------------------
    // Consultas para la vista y para el juego
    // ------------------------------------------------------------------

    /**
     * @param row fila
     * @param col columna
     * @return estado de la casilla
     */
    public CellState getCellState(int row, int col) {
        return grid[row][col];
    }

    /**
     * @param row fila
     * @param col columna
     * @return el barco que ocupa esa casilla, o {@code null} si es agua
     */
    public Ship getShipAt(int row, int col) {
        for (Ship ship : ships) {
            if (ship.occupies(row, col)) {
                return ship;
            }
        }
        return null;
    }

    /**
     * @return barcos colocados; la lista no se puede modificar desde afuera
     */
    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    /**
     * @return cantidad de barcos hundidos en este tablero
     */
    public int getSunkCount() {
        int count = 0;
        for (Ship ship : ships) {
            if (ship.isSunk()) {
                count++;
            }
        }
        return count;
    }

    /**
     * @return true si hay barcos y todos están hundidos (el dueño del tablero perdió)
     */
    public boolean allSunk() {
        return !ships.isEmpty() && getSunkCount() == ships.size();
    }

    /**
     * @param row fila
     * @param col columna
     * @return true si la casilla está dentro del tablero (0 a 9)
     */
    private boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }
}
