package com.example.batallanaval.view.alert;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Implementación de {@link IAlertBox} usando las ventanas de alerta de JavaFX.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class AlertBox implements IAlertBox {

    /**
     * Crea una caja de alertas lista para usarse.
     */
    public AlertBox() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showInfo(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showError(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean showConfirmation(String title, String message) {
        Alert alert = build(Alert.AlertType.CONFIRMATION, title, message);
        alert.getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Construye y muestra una alerta sin opciones de respuesta.
     *
     * @param type    tipo de alerta (información, error, etc.)
     * @param title   título de la ventana
     * @param message contenido de la alerta
     */
    private void show(Alert.AlertType type, String title, String message) {
        build(type, title, message).showAndWait();
    }

    /**
     * Arma una alerta con el título y el mensaje indicados.
     *
     * @param type    tipo de alerta
     * @param title   título de la ventana
     * @param message contenido de la alerta
     * @return la alerta configurada, sin mostrar todavía
     */
    private Alert build(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        return alert;
    }
}
