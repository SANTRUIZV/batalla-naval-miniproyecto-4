
package com.example.batallanaval.model.game;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.ShotResult;
import com.example.batallanaval.model.persistence.GameState;
import com.example.batallanaval.model.persistence.PlayerInfo;

public interface IGame {

    void newGame(String nickname);

    void loadGame(GameState state, PlayerInfo info);

    Board getPlayerBoard();

    Board getMachineBoard();

    String getNickname();

    void startBattle();

    boolean isBattleStarted();

    ShotResult playerShoot(int row, int col);

    boolean isPlayerTurn();

    boolean isGameOver();

    boolean playerWon();

    void addObserver(IGameObserver observer);

    void stop();

}
