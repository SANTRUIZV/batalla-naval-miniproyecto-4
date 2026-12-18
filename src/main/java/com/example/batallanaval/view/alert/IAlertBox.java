package com.example.batallanaval.view.alert;

/**
 * Contrato para mostrar avisos al jugador: información, error y confirmación.
 * <p>
 * La vista y los controladores dependen de esta interfaz para no quedar
 * atados directamente a {@code javafx.scene.control.Alert}, lo que permite
 * cambiar la forma de mostrar los mensajes sin tocar el resto del código.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public interface IAlertBox {

    /**
     * Muestra un aviso informativo con un título y un mensaje.
     *
     * @param title   título de la ventana
     * @param message texto que se le muestra al jugador
     */
    void showInfo(String title, String message);

    /**
     * Muestra un aviso de error con un título y un mensaje.
     *
     * @param title   título de la ventana
     * @param message explicación del error
     */
    void showError(String title, String message);

    /**
     * Muestra una pregunta de confirmación con las opciones Aceptar y Cancelar.
     *
     * @param title   título de la ventana
     * @param message pregunta que se le hace al jugador
     * @return true si el jugador eligió Aceptar; false si eligió Cancelar o cerró la ventana
     */
    boolean showConfirmation(String title, String message);

    /**
     * Muestra la alerta de fin de partida con las opciones "Jugar de nuevo"
     * y "Salir".
     *
     * @param title   título de la ventana
     * @param message resultado de la partida que se le muestra al jugador
     * @return true si el jugador eligió "Jugar de nuevo"; false si eligió
     *         "Salir" o cerró la ventana
     */
    boolean showGameOver(String title, String message);
}
