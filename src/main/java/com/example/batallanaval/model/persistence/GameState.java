
package com.example.batallanaval.model.persistence;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.machine.IShotStrategy;
import java.io.Serializable;

/**
 * Representa el estado serializable de una partida.
 * Permite conservar los tableros, la estrategia
 * de disparo y el turno actual.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Board playerBoard;
    private final Board machineBoard;
    private final IShotStrategy shotStrategy;
    private final boolean playerTurn;
    private final boolean finished;

    /**
     * Construye el estado de una partida para su guardado.
     *
     * @param playerBoard tablero del humano
     * @param machineBoard tablero de la máquina
     * @param shotStrategy estrategia de disparo
     * @param playerTurn indica si es el turno del humano
     * @param finished indica si terminó la partida
     */
    public GameState(Board playerBoard, Board machineBoard,
                     IShotStrategy shotStrategy,
                     boolean playerTurn, boolean finished) {

        this.playerBoard = playerBoard;
        this.machineBoard = machineBoard;
        this.shotStrategy = shotStrategy;
        this.playerTurn = playerTurn;
        this.finished = finished;
    }

    /**
     * @return tablero del jugador humano
     */
    public Board getPlayerBoard() {
        return playerBoard;
    }

    /**
     * @return tablero de la máquina
     */
    public Board getMachineBoard() {
        return machineBoard;
    }

    /**
     * @return estrategia de disparo de la máquina
     */
    public IShotStrategy getShotStrategy() {
        return shotStrategy;
    }

    /**
     * @return true si es el turno del humano
     */
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    /**
     * @return true si terminó la partida
     */
    public boolean isFinished() {
        return finished;
    }
}
