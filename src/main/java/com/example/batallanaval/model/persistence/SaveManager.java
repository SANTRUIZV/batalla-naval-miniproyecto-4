
package com.example.batallanaval.model.persistence;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SaveManager {

    private final Path savesDirectory = Paths.get("saves");
    private final Path stateFile = savesDirectory.resolve("game.ser");
    private final Path playerFile = savesDirectory.resolve("player.txt");

    public void saveState(GameState state) throws IOException {

        Files.createDirectories(savesDirectory);

        try (ObjectOutputStream output = new ObjectOutputStream(
                Files.newOutputStream(stateFile))) {

            output.writeObject(state);
        }
    }

    public GameState loadState()
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(stateFile))) {

            return (GameState) input.readObject();
        }
    }

    public void savePlayerInfo(PlayerInfo info) throws IOException {

        Files.createDirectories(savesDirectory);

        try (BufferedWriter writer = Files.newBufferedWriter(playerFile)) {

            writer.write(info.getNickname() + ";"
                    + info.getPlayerSunkCount() + ";"
                    + info.getMachineSunkCount() + ";"
                    + info.isFinished());
        }
    }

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

            return new PlayerInfo(
                    data[0],
                    Integer.parseInt(data[1]),
                    Integer.parseInt(data[2]),
                    Boolean.parseBoolean(data[3])
            );

        } catch (NumberFormatException e) {
            throw new IOException("Datos del jugador inválidos.", e);
        }
    }

    public boolean hasUnfinishedGame() {

        if (!Files.exists(stateFile) || !Files.exists(playerFile)) {
            return false;
        }

        try {
            return !loadPlayerInfo().isFinished();

        } catch (IOException e) {
            return false;
        }
    }
}
