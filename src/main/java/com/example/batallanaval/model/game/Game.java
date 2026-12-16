
package com.example.batallanaval.model.game;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.ShotResult;
import com.example.batallanaval.model.machine.IShotStrategy;
import com.example.batallanaval.model.machine.RandomShotStrategy;
import com.example.batallanaval.model.persistence.GameState;
import com.example.batallanaval.model.persistence.PlayerInfo;
import com.example.batallanaval.model.board.Coordinate;
import com.example.batallanaval.model.persistence.SaveManager;
import java.io.IOException;

import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;

public class Game implements IGame {

    private Board playerBoard;
    private Board machineBoard;
    private String nickname;

    private boolean playerTurn;
    private boolean battleStarted;
    private boolean gameOver;

    private IShotStrategy shotStrategy;
    private MachineTurnThread machineThread;

    private final SaveManager saveManager = new SaveManager();

    private final List<IGameObserver> observers = new ArrayList<>();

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

    @Override
    public Board getPlayerBoard() {
        return playerBoard;
    }

    @Override
    public Board getMachineBoard() {
        return machineBoard;
    }

    @Override
    public String getNickname() {
        return nickname;
    }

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

    @Override
    public boolean isBattleStarted() {
        return battleStarted;
    }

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


    @Override
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public boolean playerWon() {
        return gameOver && machineBoard.allSunk();
    }

    @Override
    public void addObserver(IGameObserver observer) {
        observers.add(observer);
    }

    @Override
    public void stop() {

        if (machineThread != null) {
            machineThread.cancelTurn();
            machineThread = null;
        }
    }

    private void startMachineTurn() {

        if (!battleStarted || gameOver || playerTurn) {
            return;
        }

        stop();

        machineThread = new MachineTurnThread(this);
        machineThread.start();
    }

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

        }
        catch (IOException e) {

            String message = "Error al guardar la partida: "
                    + e.getMessage();

            System.err.println(message);

            for (IGameObserver observer : observers) {
                Platform.runLater(() ->
                        observer.onSaveError(message));

        }

    }
    }

}
