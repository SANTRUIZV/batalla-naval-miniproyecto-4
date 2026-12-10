package com.example.batallanaval.model.board;

/**
 * Tipos de barco de la flota, con su tamaño y cuántos tiene cada jugador.
 * <p>
 * Cada jugador tiene 10 barcos: 1 portaaviones de 4 casillas,
 * 2 submarinos de 3, 3 destructores de 2 y 4 fragatas de 1.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public enum ShipType {

    /** Portaaviones: 4 casillas, 1 por jugador. */
    CARRIER(4, 1, "Portaaviones"),
    /** Submarino: 3 casillas, 2 por jugador. */
    SUBMARINE(3, 2, "Submarino"),
    /** Destructor: 2 casillas, 3 por jugador. */
    DESTROYER(2, 3, "Destructor"),
    /** Fragata: 1 casilla, 4 por jugador. */
    FRIGATE(1, 4, "Fragata");

    private final int size;
    private final int count;
    private final String displayName;

    ShipType(int size, int count, String displayName) {
        this.size = size;
        this.count = count;
        this.displayName = displayName;
    }

    /**
     * @return cantidad de casillas que ocupa el barco
     */
    public int getSize() {
        return size;
    }

    /**
     * @return cuántos barcos de este tipo tiene cada jugador
     */
    public int getCount() {
        return count;
    }

    /**
     * @return nombre en español para mostrar en la interfaz
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Suma los barcos de todos los tipos.
     *
     * @return cantidad total de barcos de una flota (10)
     */
    public static int totalShips() {
        int total = 0;
        for (ShipType type : values()) {
            total += type.count;
        }
        return total;
    }
}
