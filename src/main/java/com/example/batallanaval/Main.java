package com.example.batallanaval;

import com.example.batallanaval.view.WelcomeStage;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación JavaFX de la Batalla Naval.
 *
 * @author Santiago Ruiz Vanegas
 * @author Jose Luis Valencia
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class Main extends Application {

    /**
     * Abre la ventana de inicio del juego.
     *
     * @param stage ventana que entrega JavaFX
     */
    @Override
    public void start(Stage stage) {
        WelcomeStage.getInstance().show();
    }
}
