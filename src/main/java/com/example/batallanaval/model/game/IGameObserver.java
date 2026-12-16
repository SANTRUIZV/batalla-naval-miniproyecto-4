
package com.example.batallanaval.model.game;

import com.example.batallanaval.model.board.ShotResult;

public interface IGameObserver {

    void onPlayerBoardShot(int row, int col, ShotResult result);

    void onMachineBoardShot(int row, int col, ShotResult result);

    void onTurnChanged(boolean playerTurn);

    void onGameOver(boolean playerWon);

    default void onSaveError(String message) {
    }

}

