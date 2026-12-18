
package com.example.batallanaval.model.persistence;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.example.batallanaval.model.board.ShipType;

/**
 * Gestiona el almacenamiento y la recuperación de partidas
 * mediante archivos planos y serialización de objetos.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public class SaveManager {

    private final Path savesDirectory = Paths.get("saves");
    private final Path stateFile = savesDirectory.resolve("game.ser");
    private final Path playerFile = savesDirectory.resolve("player.txt");

    /**
     * Guarda el estado serializable de la partida.
     *
     * @param state estado actual del juego
     * @throws IOException si ocurre un error de escritura
     */
    public void saveState(GameState state) throws IOException {

        Files.createDirectories(savesDirectory);

        try (ObjectOutputStream output = new ObjectOutputStream(
                Files.newOutputStream(stateFile))) {

            output.writeObject(state);
        }
    }

    /**
     * Recupera el estado serializado de la partida.
     *
     * @return estado de la partida guardada
     * @throws IOException si ocurre un error de lectura
     * @throws ClassNotFoundException si no se encuentra
     *         una clase durante la deserialización
     */
    public GameState loadState()
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(stateFile))) {

            Object object = input.readObject();

            if (!(object instanceof GameState state)) {
                throw new IOException("El archivo no contiene una partida válida.");
            }

            if (state.getPlayerBoard() == null
                    || state.getMachineBoard() == null
                    || state.getShotStrategy() == null) {
                throw new IOException("El estado de la partida está incompleto.");
            }

            return state;
        }
    }

    /**
     * Guarda la información del jugador en un archivo plano.
     *
     * @param info información del jugador
     * @throws IOException si ocurre un error de escritura
     */
    public void savePlayerInfo(PlayerInfo info) throws IOException {

        Files.createDirectories(savesDirectory);

        try (BufferedWriter writer = Files.newBufferedWriter(playerFile)) {

            writer.write(info.getNickname() + ";"
                    + info.getPlayerSunkCount() + ";"
                    + info.getMachineSunkCount() + ";"
                    + info.isFinished());
        }
    }

    /**
     * Recupera la información del jugador desde el archivo plano.
     *
     * @return información del jugador
     * @throws IOException si ocurre un error de lectura
     *         o los datos tienen un formato incorrecto
     */
    public PlayerInfo loadPlayerInfo() throws IOException {

        try (BufferedReader reader = Files.newBufferedReader(playerFile)) {

            String line = reader.readLine();

            if (line == null) {
                throw new IOException("El archivo está vacío.");
            }

            String[] data = line.split(";", -1);

            if (data.length != 4) {
                throw new IOException("Formato de archivo incorrecto.");
            }

            int playerSunk = Integer.parseInt(data[1]);
            int machineSunk = Integer.parseInt(data[2]);
            int totalShips = ShipType.totalShips();

            if (data[0].isBlank()
                    || playerSunk < 0 || playerSunk > totalShips
                    || machineSunk < 0 || machineSunk > totalShips
                    || (!data[3].equals("true") && !data[3].equals("false"))) {
                throw new IOException("Datos del jugador inválidos.");
            }

            return new PlayerInfo(
                    data[0], playerSunk, machineSunk,
                    Boolean.parseBoolean(data[3])
            );

        } catch (NumberFormatException e) {
            throw new IOException("Datos del jugador inválidos.", e);
        }
    }


    /**
     * Comprueba si existe una partida sin terminar y verifica
     * la consistencia de los archivos de guardado.
     *
     * @return true si existe una partida válida para continuar
     */
    public boolean hasUnfinishedGame() {

        if (!Files.exists(stateFile) || !Files.exists(playerFile)) {
            return false;
        }

        try {

            PlayerInfo info = loadPlayerInfo();

            if (info.isFinished()) {
                return false;
            }

            GameState state = loadState();

            return !state.isFinished()
                    && state.getPlayerBoard().isFleetComplete()
                    && state.getMachineBoard().isFleetComplete()
                    && !state.getPlayerBoard().allSunk()
                    && !state.getMachineBoard().allSunk()
                    && info.getPlayerSunkCount() == state.getMachineBoard().getSunkCount()
                    && info.getMachineSunkCount() == state.getPlayerBoard().getSunkCount();

        } catch (IOException | ClassNotFoundException e) {
            return false;
        }
    }

}
