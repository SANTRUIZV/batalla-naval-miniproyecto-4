
package com.example.batallanaval.model.persistence;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.machine.IShotStrategy;
import java.io.Serializable;

public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Board playerBoard;
    private final Board machineBoard;
    private final IShotStrategy shotStrategy;
    private final boolean playerTurn;
    private final boolean finished;

    public GameState(Board playerBoard, Board machineBoard,
                     IShotStrategy shotStrategy,
                     boolean playerTurn, boolean finished) {

        this.playerBoard = playerBoard;
        this.machineBoard = machineBoard;
        this.shotStrategy = shotStrategy;
        this.playerTurn = playerTurn;
        this.finished = finished;
    }

    public Board getPlayerBoard() {
        return playerBoard;
    }

    public Board getMachineBoard() {
        return machineBoard;
    }

    public IShotStrategy getShotStrategy() {
        return shotStrategy;
    }

    public boolean isPlayerTurn() {
        return playerTurn;
    }

    public boolean isFinished() {
        return finished;
    }
}
