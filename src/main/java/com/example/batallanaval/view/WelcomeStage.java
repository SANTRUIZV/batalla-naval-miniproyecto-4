package com.example.batallanaval.view;

import com.example.batallanaval.controller.WelcomeController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Ventana de inicio del juego.
 * <p>
 * Usa el patrón <b>Holder</b> para que solo exista una instancia de la ventana.
 * No se puede redimensionar y carga el icono de la aplicación si el archivo
 * {@code images/favicon.png} está presente.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class WelcomeStage extends Stage {

    private static final String VIEW_PATH = "/com/example/batallanaval/welcome-view.fxml";
    private static final String CSS_PATH = "/com/example/batallanaval/styles.css";
    private static final String ICON_PATH = "/com/example/batallanaval/images/favicon.png";

    /** Controlador de la ventana de inicio. */
    private WelcomeController controller;

    /**
     * Guarda la única instancia de la ventana; se crea la primera vez que se pide.
     */
    private static class Holder {
        private static final WelcomeStage INSTANCE = new WelcomeStage();
    }

    /**
     * @return la única instancia de la ventana de inicio
     */
    public static WelcomeStage getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Carga la vista, los estilos, el icono y configura la ventana.
     */
    private WelcomeStage() {
        setTitle("Batalla Naval");
        setResizable(false);
        loadView();
        loadIcon();
        sizeToScene();
        setOnShown(event -> controller.checkUnfinishedGame(this));
    }

    /**
     * Carga el FXML y la hoja de estilos de la ventana de inicio.
     */
    private void loadView() {
        try {
            URL viewUrl = Objects.requireNonNull(
                    getClass().getResource(VIEW_PATH),
                    "No se encontró " + VIEW_PATH);
            FXMLLoader loader = new FXMLLoader(viewUrl);
            Parent root = loader.load();
            controller = loader.getController();
            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource(CSS_PATH);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            setScene(scene);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la ventana de inicio", e);
        }
    }

    /**
     * Agrega el icono de la aplicación si {@code favicon.png} existe en los recursos.
     */
    private void loadIcon() {
        URL iconUrl = getClass().getResource(ICON_PATH);
        if (iconUrl != null) {
            getIcons().add(new Image(iconUrl.toExternalForm()));
        }
    }
}
