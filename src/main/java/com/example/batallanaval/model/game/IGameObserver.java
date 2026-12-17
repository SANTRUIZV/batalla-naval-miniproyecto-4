
package com.example.batallanaval.model.game;

import com.example.batallanaval.model.board.ShotResult;

/**
 * Interfaz del patrón Observer que permite notificar
 * los acontecimientos de una partida a los observadores.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public interface IGameObserver {

    /**
     * Notifica un disparo realizado por la máquina.
     *
     * @param row fila del disparo
     * @param col columna del disparo
     * @param result resultado del disparo
     */
    void onPlayerBoardShot(int row, int col, ShotResult result);

    /**
     * Notifica un disparo realizado por el jugador humano.
     *
     * @param row fila del disparo
     * @param col columna del disparo
     * @param result resultado del disparo
     */
    void onMachineBoardShot(int row, int col, ShotResult result);

    /**
     * Notifica un cambio de turno.
     *
     * @param playerTurn true si es el turno del humano
     */
    void onTurnChanged(boolean playerTurn);

    /**
     * Notifica la finalización de la partida.
     *
     * @param playerWon true si el jugador humano ganó
     */
    void onGameOver(boolean playerWon);

    /**
     * Notifica un error durante el guardado de la partida.
     *
     * @param message descripción del error
     */
    default void onSaveError(String message) {
    }
}
