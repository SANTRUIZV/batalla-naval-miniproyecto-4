package com.example.batallanaval.model.board;

import java.io.Serializable;

/**
 * Casilla del tablero, identificada por su fila y su columna.
 * <p>
 * Las filas y columnas van de 0 a 9 en todo el código. Las letras (A-J)
 * y los números (1-10) solo se usan para mostrarle la casilla al jugador,
 * con {@link #toLabel()}.
 *
 * @param row fila, de 0 a 9
 * @param col columna, de 0 a 9
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public record Coordinate(int row, int col) implements Serializable {

    /**
     * Devuelve la casilla como la ve el jugador, por ejemplo {@code "C7"}
     * para la fila 6 y la columna 2.
     *
     * @return letra de la columna seguida del número de la fila
     */
    public String toLabel() {
        char letter = (char) ('A' + col);
        return letter + String.valueOf(row + 1);
    }
}
