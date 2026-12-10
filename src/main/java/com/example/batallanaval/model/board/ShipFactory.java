package com.example.batallanaval.model.board;

import java.util.ArrayList;
import java.util.List;

/**
 * Crea los barcos de la flota (patrón creacional <b>Factory Method</b>).
 * <p>
 * Todo barco del juego sale de aquí: nadie hace {@code new Ship(...)} en otra
 * parte. Si se quiere agregar un tipo de barco nuevo, basta con agregarlo en
 * {@link ShipType} y esta clase lo incluye sola en la flota.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public final class ShipFactory {

    /** Clase de utilidad: no se crean objetos de ella. */
    private ShipFactory() {
    }

    /**
     * Crea un barco en la posición indicada. No revisa si cabe en el
     * tablero; eso lo hace {@link Board#placeShip}.
     *
     * @param type        tipo del barco
     * @param start       primera casilla del barco
     * @param orientation hacia dónde crece
     * @return el barco nuevo
     */
    public static Ship createShip(ShipType type, Coordinate start, Orientation orientation) {
        return new Ship(type, start, orientation);
    }

    /**
     * Arma la lista de barcos que forman una flota: un elemento por barco.
     * <p>
     * Recorre {@link ShipType} y agrega cada tipo tantas veces como diga
     * {@link ShipType#getCount()}. El resultado es: 1 portaaviones,
     * 2 submarinos, 3 destructores y 4 fragatas (10 en total), del más
     * grande al más pequeño.
     *
     * @return los 10 tipos de barco que hay que colocar
     */
    public static List<ShipType> createFleet() {
        List<ShipType> fleet = new ArrayList<>();
        for (ShipType type : ShipType.values()) {
            for (int i = 0; i < type.getCount(); i++) {
                fleet.add(type);
            }
        }
        return fleet;
    }
}
