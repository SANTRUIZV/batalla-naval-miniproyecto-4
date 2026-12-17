
package com.example.batallanaval.model.machine;




import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Coordinate;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;

/**
 * Implementa una estrategia de disparos aleatorios
 * mediante una cola de coordenadas.
 *
 * Evita que la máquina dispare repetidamente
 * sobre una misma casilla.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public class RandomShotStrategy implements IShotStrategy {

    private static final long serialVersionUID = 1L;

    private final ArrayDeque<Coordinate> pendingShots;

    /**
     * Genera todas las coordenadas del tablero,
     * las mezcla aleatoriamente y las almacena en una cola.
     */
    public RandomShotStrategy() {

        List<Coordinate> coordinates = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                coordinates.add(new Coordinate(row, col));
            }
        }

        Collections.shuffle(coordinates);

        pendingShots = new ArrayDeque<>(coordinates);
    }

    /**
     * Extrae de la cola una coordenada que todavía
     * no ha recibido un disparo.
     *
     * @param enemyBoard tablero del oponente
     * @return siguiente coordenada disponible
     * @throws IllegalStateException si no quedan casillas
     */
    @Override
    public Coordinate nextShot(Board enemyBoard) {

        while (!pendingShots.isEmpty()) {

            Coordinate coordinate = pendingShots.poll();

            if (!enemyBoard.wasShot(coordinate.row(), coordinate.col())) {
                return coordinate;
            }
        }

        throw new IllegalStateException(
                "No quedan casillas disponibles para disparar.");
    }
}
