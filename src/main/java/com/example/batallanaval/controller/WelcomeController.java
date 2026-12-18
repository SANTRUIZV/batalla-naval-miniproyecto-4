package com.example.batallanaval.controller;

import com.example.batallanaval.model.game.Game;
import com.example.batallanaval.model.game.IGame;
import com.example.batallanaval.model.persistence.GameState;
import com.example.batallanaval.model.persistence.PlayerInfo;
import com.example.batallanaval.model.persistence.SaveManager;
import com.example.batallanaval.view.BattleStage;
import com.example.batallanaval.view.PlacementStage;
import com.example.batallanaval.view.alert.AlertBox;
import com.example.batallanaval.view.alert.IAlertBox;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de la ventana de inicio.
 * <p>
 * Mantiene el botón "Jugar" deshabilitado mientras el campo del nickname
 * esté vacío o solo tenga espacios, revisa si hay una partida guardada sin
 * terminar (HU-6) y crea la partida nueva que se le pasa a la ventana de
 * colocación.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class WelcomeController {

    /** Campo donde el jugador escribe su nickname. */
    @FXML
    private TextField nicknameField;

    /** Botón para empezar a jugar. */
    @FXML
    private Button playButton;

    /** Administrador de los archivos de guardado. */
    private final SaveManager saveManager = new SaveManager();

    /** Caja de alertas para preguntar o mostrar errores. */
    private final IAlertBox alertBox = new AlertBox();

    /** Nickname confirmado por el jugador; null hasta que pulse "Jugar". */
    private String nickname;

    /**
     * Se ejecuta cuando JavaFX termina de cargar el FXML.
     * Deshabilita el botón "Jugar" si el nickname está vacío.
     */
    @FXML
    private void initialize() {
        playButton.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> nicknameField.getText() == null
                                || nicknameField.getText().trim().isEmpty(),
                        nicknameField.textProperty()));
    }

    /**
     * Revisa si hay una partida sin terminar. Si la hay, pregunta si quiere
     * continuarla o empezar un juego nuevo. Si elige continuar, carga los
     * archivos, restaura el juego y abre directamente la ventana de batalla.
     *
     * @param welcomeStage ventana de inicio que se oculta al continuar
     */
    public void checkUnfinishedGame(Stage welcomeStage) {
        if (!saveManager.hasUnfinishedGame()) {
            return;
        }
        try {
            PlayerInfo info = saveManager.loadPlayerInfo();
            boolean continueGame = alertBox.showConfirmation(
                    "Continuar partida de " + info.getNickname(),
                    "Aceptar: continuar la partida de " + info.getNickname()
                            + "\nCancelar: juego nuevo");

            if (!continueGame) {
                return;
            }

            GameState state = saveManager.loadState();
            IGame game = new Game();
            game.loadGame(state, info);
            new BattleStage(game).show();
            welcomeStage.hide();
        } catch (IOException | ClassNotFoundException e) {
            alertBox.showError("Partida guardada",
                    "No se pudo cargar la partida guardada: " + e.getMessage());
        }
    }

    /**
     * Se ejecuta al pulsar "Jugar": guarda el nickname, crea una partida
     * nueva y abre la ventana de colocación de la flota.
     */
    @FXML
    private void onPlay() {
        nickname = nicknameField.getText().trim();
        IGame game = new Game();
        try {
            game.newGame(nickname);
        } catch (IllegalArgumentException e) {
            alertBox.showError("Nickname inválido", e.getMessage());
            return;
        }
        new PlacementStage(game).show();
        playButton.getScene().getWindow().hide();
    }

    /**
     * @return nickname confirmado por el jugador, o null si todavía no ha pulsado "Jugar"
     */
    public String getNickname() {
        return nickname;
    }
}
