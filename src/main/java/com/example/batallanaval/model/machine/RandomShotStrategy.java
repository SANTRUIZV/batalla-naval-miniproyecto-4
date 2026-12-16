
package com.example.batallanaval.model.machine;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Coordinate;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;

public class RandomShotStrategy implements IShotStrategy {

    private static final long serialVersionUID = 1L;

    private final ArrayDeque<Coordinate> pendingShots;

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
