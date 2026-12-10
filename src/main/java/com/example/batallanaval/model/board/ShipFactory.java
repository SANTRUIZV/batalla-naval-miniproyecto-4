package com.example.batallanaval.model.board;

import java.util.List;

/**
 * Crea los barcos de la flota (patrón Factory Method).
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public final class ShipFactory {

    private ShipFactory() {
    }

    /**
     * Crea un barco en la posición indicada.
     *
     * @param type        tipo del barco
     * @param start       primera casilla del barco
     * @param orientation hacia dónde crece
     * @return el barco nuevo
     */
    public static Ship createShip(ShipType type, Coordinate start, Orientation orientation) {
        throw new UnsupportedOperationException("Pendiente");
    }

    /**
     * @return los 10 tipos de barco que hay que colocar, del más grande al más pequeño
     */
    public static List<ShipType> createFleet() {
        throw new UnsupportedOperationException("Pendiente");
    }
}
