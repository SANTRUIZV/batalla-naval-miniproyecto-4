package com.example.batallanaval.view;

import com.example.batallanaval.controller.PlacementController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Ventana de colocación de la flota (HU-1).
 * <p>
 * Carga {@code placement-view.fxml}, aplica la hoja de estilos, agrega el
 * icono si existe y no se puede redimensionar.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class PlacementStage extends Stage {

    private static final String VIEW_PATH = "/com/example/batallanaval/placement-view.fxml";
    private static final String CSS_PATH = "/com/example/batallanaval/styles.css";
    private static final String ICON_PATH = "/com/example/batallanaval/images/favicon.png";

    private final PlacementController controller;

    /**
     * Crea la ventana de colocación y carga su vista.
     */
    public PlacementStage() {
        setTitle("Batalla Naval - Colocación de flota");
        setResizable(false);
        setOnCloseRequest(event -> Platform.exit());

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
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.R) {
                    controller.rotate();
                    event.consume();
                }
            });
            setScene(scene);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la ventana de colocación", e);
        }

        loadIcon();
        sizeToScene();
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

    /**
     * @return controlador de la ventana de colocación
     */
    public PlacementController getController() {
        return controller;
    }
}
