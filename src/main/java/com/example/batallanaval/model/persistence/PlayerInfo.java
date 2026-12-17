
package com.example.batallanaval.model.persistence;

/**
 * Almacena la información del jugador y los resultados
 * de la partida que se guardan en el archivo plano.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public class PlayerInfo {

    private final String nickname;
    private final int playerSunkCount;
    private final int machineSunkCount;
    private final boolean finished;

    /**
     * Construye un objeto con la información de la partida.
     *
     * @param nickname nombre del jugador
     * @param playerSunkCount barcos hundidos por el humano
     * @param machineSunkCount barcos hundidos por la máquina
     * @param finished indica si terminó la partida
     */
    public PlayerInfo(String nickname, int playerSunkCount,
                      int machineSunkCount, boolean finished) {

        this.nickname = nickname;
        this.playerSunkCount = playerSunkCount;
        this.machineSunkCount = machineSunkCount;
        this.finished = finished;
    }

    /**
     * @return nombre del jugador
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @return cantidad de barcos hundidos por el humano
     */
    public int getPlayerSunkCount() {
        return playerSunkCount;
    }

    /**
     * @return cantidad de barcos hundidos por la máquina
     */
    public int getMachineSunkCount() {
        return machineSunkCount;
    }

    /**
     * @return true si terminó la partida
     */
    public boolean isFinished() {
        return finished;
    }
}
