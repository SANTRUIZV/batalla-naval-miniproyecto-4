package com.example.batallanaval.controller;

import com.example.batallanaval.view.alert.AlertBox;
import com.example.batallanaval.view.alert.IAlertBox;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

/**
 * Controlador de la ventana de inicio.
 * <p>
 * Mantiene el botón "Jugar" deshabilitado mientras el campo del nickname
 * esté vacío o solo tenga espacios, y guarda el nickname cuando el jugador
 * empieza la partida.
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

    /** Caja de alertas para avisarle al jugador. */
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
     * Se ejecuta al pulsar "Jugar". Por ahora valida el nickname y muestra
     * un saludo; la transición a la siguiente ventana se agrega en J5.
     */
    @FXML
    private void onPlay() {
        nickname = nicknameField.getText().trim();
        alertBox.showInfo("Batalla Naval", "¡Bienvenido, " + nickname + "!");
    }

    /**
     * @return nickname confirmado por el jugador, o null si todavía no ha pulsado "Jugar"
     */
    public String getNickname() {
        return nickname;
    }
}
