package com.example.batallanaval.model.board;

import java.io.Serializable;
import java.util.List;

/**
 * Barco colocado en el tablero.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class Ship implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @return tipo del barco
     */
    public ShipType getType() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return orientación del barco
     */
    public Orientation getOrientation() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return casillas que ocupa el barco
     */
    public List<Coordinate> getCells() {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return true si todas sus casillas fueron tocadas
     */
    public boolean isSunk() {
        throw new UnsupportedOperationException("Pendiente");
    }
}
