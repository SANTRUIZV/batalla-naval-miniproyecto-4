package com.example.batallanaval.model.board;

import com.example.batallanaval.model.exceptions.InvalidPlacementException;

import java.io.Serializable;
import java.util.List;

/**
 * Tablero de 10x10 de un jugador: su flota y los disparos que ha recibido.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class Board implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Cantidad de filas y de columnas. */
    public static final int SIZE = 10;

    /**
     * @return true si el barco cabe sin salirse ni quedar encima de otro
     */
    public boolean canPlace(ShipType type, int row, int col, Orientation orientation) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * Coloca un barco.
     *
     * @return el barco colocado
     * @throws InvalidPlacementException si no cabe
     */
    public Ship placeShip(ShipType type, int row, int col, Orientation orientation)
            throws InvalidPlacementException {
        throw new UnsupportedOperationException("Pendiente");
    }

    /** Quita un barco del tablero. */
    public void removeShip(Ship ship) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /** Pone la flota completa al azar. */
    public void placeFleetRandomly() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return true si están los 10 barcos
     */
    public boolean isFleetComplete() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return tipos de barco que faltan por colocar
     */
    public List<ShipType> getPendingShips() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * Recibe un disparo.
     *
     * @return agua, tocado o hundido
     */
    public ShotResult receiveShot(int row, int col) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return true si ya se disparó en esa casilla
     */
    public boolean wasShot(int row, int col) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return estado de la casilla
     */
    public CellState getCellState(int row, int col) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return el barco en esa casilla, o null si no hay
     */
    public Ship getShipAt(int row, int col) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return barcos colocados
     */
    public List<Ship> getShips() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return cantidad de barcos hundidos
     */
    public int getSunkCount() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return true si toda la flota está hundida
     */
    public boolean allSunk() {
        throw new UnsupportedOperationException("Pendiente");
    }
}
