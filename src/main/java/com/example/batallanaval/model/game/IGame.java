
package com.example.batallanaval.model.game;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.ShotResult;
import com.example.batallanaval.model.persistence.GameState;
import com.example.batallanaval.model.persistence.PlayerInfo;

/**
 * Define las operaciones principales de una partida
 * de Batalla Naval.
 *
 * Permite la comunicación entre los controladores
 * y la lógica del juego.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public interface IGame {

    /**
     * Crea una nueva partida.
     *
     * @param nickname nombre del jugador
     */
    void newGame(String nickname);

    /**
     * Recupera una partida guardada.
     *
     * @param state estado de los tableros y turnos
     * @param info información del jugador
     */
    void loadGame(GameState state, PlayerInfo info);

    /**
     * @return tablero del jugador humano
     */
    Board getPlayerBoard();

    /**
     * @return tablero de la máquina
     */
    Board getMachineBoard();

    /**
     * @return nombre del jugador
     */
    String getNickname();

    /**
     * Inicia la batalla después de colocar la flota.
     *
     * @throws IllegalStateException si no se puede iniciar
     */
    void startBattle();

    /**
     * @return true si la batalla ha comenzado
     */
    boolean isBattleStarted();

    /**
     * Procesa un disparo del jugador humano.
     *
     * @param row fila del disparo
     * @param col columna del disparo
     * @return resultado del disparo
     * @throws IllegalStateException si no puede disparar
     */
    ShotResult playerShoot(int row, int col);

    /**
     * @return true si es el turno del humano
     */
    boolean isPlayerTurn();

    /**
     * @return true si la partida ha terminado
     */
    boolean isGameOver();

    /**
     * @return true si el humano ganó la partida
     */
    boolean playerWon();

    /**
     * Registra un observador de la partida.
     *
     * @param observer observador registrado
     */
    void addObserver(IGameObserver observer);

    /**
     * Detiene el hilo de disparos de la máquina.
     */
    void stop();
}
