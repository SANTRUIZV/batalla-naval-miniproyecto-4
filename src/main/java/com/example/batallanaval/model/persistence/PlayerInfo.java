
package com.example.batallanaval.model.persistence;

public class PlayerInfo {

    private final String nickname;
    private final int playerSunkCount;
    private final int machineSunkCount;
    private final boolean finished;

    public PlayerInfo(String nickname, int playerSunkCount,
                      int machineSunkCount, boolean finished) {

        this.nickname = nickname;
        this.playerSunkCount = playerSunkCount;
        this.machineSunkCount = machineSunkCount;
        this.finished = finished;
    }

    public String getNickname() {
        return nickname;
    }

    public int getPlayerSunkCount() {
        return playerSunkCount;
    }

    public int getMachineSunkCount() {
        return machineSunkCount;
    }

    public boolean isFinished() {
        return finished;
    }
}
