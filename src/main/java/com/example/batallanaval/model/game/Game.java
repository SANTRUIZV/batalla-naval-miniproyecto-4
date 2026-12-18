
package com.example.batallanaval.model.game;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Coordinate;
import com.example.batallanaval.model.board.ShotResult;
import com.example.batallanaval.model.machine.IShotStrategy;
import com.example.batallanaval.model.machine.RandomShotStrategy;
import com.example.batallanaval.model.persistence.GameState;
import com.example.batallanaval.model.persistence.PlayerInfo;
import com.example.batallanaval.model.persistence.SaveManager;

import javafx.application.Platform;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Administra la lógica principal de Batalla Naval.
 *
 * Implementa el patrón Facade para facilitar el acceso
 * de los controladores a las operaciones del juego.
 *
 * Gestiona los tableros, los turnos, los disparos,
 * los observadores y el guardado automático.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public class Game implements IGame {

    private Board playerBoard;
    private Board machineBoard;
    private String nickname;

    private boolean playerTurn;
    private boolean battleStarted;
    private boolean gameOver;

    private IShotStrategy shotStrategy;
    private MachineTurnThread machineThread;

    private final List<IGameObserver> observers = new ArrayList<>();
    private final SaveManager saveManager = new SaveManager();

    /**
     * Crea una nueva partida y coloca aleatoriamente
     * la flota de la máquina.
     *
     * @param nickname nombre del jugador
     * @throws IllegalArgumentException si el nombre no es válido
     */
    @Override
    public void newGame(String nickname) {

        if (nickname == null || nickname.isBlank()
                || nickname.contains(";")
                || nickname.contains("\n")
                || nickname.contains("\r")) {

            throw new IllegalArgumentException(
                    "El nickname no es válido.");
        }

        stop();

        this.nickname = nickname.trim();

        playerBoard = new Board();
        machineBoard = new Board();

        machineBoard.placeFleetRandomly();

        shotStrategy = new RandomShotStrategy();

        playerTurn = true;
        battleStarted = false;
        gameOver = false;
    }

    /**
     * Recupera los datos de una partida guardada
     * y reanuda el turno de la máquina si corresponde.
     *
     * @param state estado guardado de la partida
     * @param info información guardada del jugador
     */
    @Override
    public void loadGame(GameState state, PlayerInfo info) {

        stop();

        playerBoard = state.getPlayerBoard();
        machineBoard = state.getMachineBoard();
        shotStrategy = state.getShotStrategy();

        nickname = info.getNickname();

        playerTurn = state.isPlayerTurn();
        gameOver = state.isFinished();
        battleStarted = true;

        if (!gameOver && !playerTurn) {
            startMachineTurn();
        }
    }

    /**
     * @return tablero del jugador humano
     */
    @Override
    public Board getPlayerBoard() {
        return playerBoard;
    }

    /**
     * @return tablero de la máquina
     */
    @Override
    public Board getMachineBoard() {
        return machineBoard;
    }

    /**
     * @return nombre del jugador
     */
    @Override
    public String getNickname() {
        return nickname;
    }

    /**
     * Inicia la batalla y realiza el guardado inicial.
     *
     * @throws IllegalStateException si la flota está incompleta
     *         o la batalla ya comenzó
     */
    @Override
    public void startBattle() {

        if (playerBoard == null || !playerBoard.isFleetComplete()) {
            throw new IllegalStateException(
                    "Debes colocar todos los barcos.");
        }

        if (battleStarted) {
            throw new IllegalStateException(
                    "La batalla ya fue iniciada.");
        }

        battleStarted = true;
        playerTurn = true;

        saveGame();
    }

    /**
     * @return true si la batalla ha comenzado
     */
    @Override
    public boolean isBattleStarted() {
        return battleStarted;
    }

    /**
     * Procesa un disparo del humano, actualiza el turno,
     * guarda la partida y notifica a los observadores.
     *
     * @param row fila del disparo
     * @param col columna del disparo
     * @return resultado del disparo
     * @throws IllegalStateException si no puede disparar
     */
    @Override
    public ShotResult playerShoot(int row, int col) {

        if (!battleStarted || gameOver || !playerTurn) {
            throw new IllegalStateException(
                    "No puedes disparar en este momento.");
        }

        ShotResult result = machineBoard.receiveShot(row, col);

        if (machineBoard.allSunk()) {
            gameOver = true;

        } else if (result == ShotResult.WATER) {
            playerTurn = false;
        }

        saveGame();

        boolean finished = gameOver;
        boolean currentTurn = playerTurn;

        for (IGameObserver observer : observers) {

            Platform.runLater(() -> {

                observer.onMachineBoardShot(row, col, result);

                if (finished) {
                    observer.onGameOver(true);

                } else if (!currentTurn) {
                    observer.onTurnChanged(false);
                }
            });
        }

        if (!gameOver && !playerTurn) {
            startMachineTurn();
        }

        return result;
    }

    /**
     * Ejecuta un disparo de la máquina utilizando
     * la estrategia de disparo configurada.
     *
     * @return true si la máquina debe continuar disparando
     */
    boolean machineShoot() {

        if (!battleStarted || gameOver || playerTurn) {
            return false;
        }

        Coordinate coordinate = shotStrategy.nextShot(playerBoard);

        int row = coordinate.row();
        int col = coordinate.col();

        ShotResult result = playerBoard.receiveShot(row, col);

        if (playerBoard.allSunk()) {
            gameOver = true;

        } else if (result == ShotResult.WATER) {
            playerTurn = true;
        }

        saveGame();

        boolean finished = gameOver;
        boolean currentTurn = playerTurn;

        for (IGameObserver observer : observers) {

            Platform.runLater(() -> {

                observer.onPlayerBoardShot(row, col, result);

                if (finished) {
                    observer.onGameOver(false);

                } else if (currentTurn) {
                    observer.onTurnChanged(true);
                }
            });
        }

        return !gameOver && !playerTurn;
    }

    /**
     * Inicia el hilo de disparos automáticos
     * cuando corresponde el turno de la máquina.
     */
    private void startMachineTurn() {

        if (!battleStarted || gameOver || playerTurn) {
            return;
        }

        stop();

        machineThread = new MachineTurnThread(this);
        machineThread.start();
    }

    /**
     * Guarda el estado actual de la partida mediante
     * archivos planos y serialización.
     *
     * Si ocurre un error de escritura, notifica
     * a los observadores sin finalizar la partida.
     */
    private void saveGame() {

        GameState state = new GameState(
                playerBoard,
                machineBoard,
                shotStrategy,
                playerTurn,
                gameOver
        );

        PlayerInfo info = new PlayerInfo(
                nickname,
                machineBoard.getSunkCount(),
                playerBoard.getSunkCount(),
                gameOver
        );

        try {

            saveManager.saveState(state);
            saveManager.savePlayerInfo(info);

        } catch (IOException e) {

            String message = "Error al guardar la partida: "
                    + e.getMessage();

            System.err.println(message);

            for (IGameObserver observer : observers) {
                Platform.runLater(() ->
                        observer.onSaveError(message));
            }
        }
    }

    /**
     * @return true si es el turno del humano
     */
    @Override
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    /**
     * @return true si la partida ha terminado
     */
    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * @return true si el humano ganó la partida
     */
    @Override
    public boolean playerWon() {
        return gameOver && machineBoard.allSunk();
    }

    /**
     * Registra un observador para recibir notificaciones
     * sobre los acontecimientos de la partida.
     *
     * @param observer observador registrado
     */
    @Override
    public void addObserver(IGameObserver observer) {
        observers.add(observer);
    }

    /**
     * Cancela el hilo correspondiente al turno de la máquina.
     */
    @Override
    public void stop() {

        if (machineThread != null) {
            machineThread.cancelTurn();
            machineThread = null;
        }
    }
}
