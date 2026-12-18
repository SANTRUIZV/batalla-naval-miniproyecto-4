package com.example.batallanaval.view;

import com.example.batallanaval.controller.BattleController;
import com.example.batallanaval.model.game.IGame;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Ventana de batalla (HU-2).
 * <p>
 * Carga {@code battle-view.fxml}, aplica la hoja de estilos, agrega el icono
 * si existe y no se puede redimensionar. Al cerrarse detiene el hilo de la
 * máquina mediante {@link IGame#stop()}.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class BattleStage extends Stage {

    private static final String VIEW_PATH = "/com/example/batallanaval/battle-view.fxml";
    private static final String CSS_PATH = "/com/example/batallanaval/styles.css";
    private static final String ICON_PATH = "/com/example/batallanaval/images/favicon.png";

    private final BattleController controller;

    /**
     * Crea la ventana de batalla conectada al juego indicado.
     *
     * @param game juego en curso
     */
    public BattleStage(IGame game) {
        Objects.requireNonNull(game, "El juego no puede ser null");
        setTitle("Batalla Naval - Batalla");
        setResizable(false);
        setOnCloseRequest(event -> {
            game.stop();
            Platform.exit();
        });

        try {
            URL viewUrl = Objects.requireNonNull(
                    getClass().getResource(VIEW_PATH),
                    "No se encontró " + VIEW_PATH);
            FXMLLoader loader = new FXMLLoader(viewUrl);
            Parent root = loader.load();
            controller = loader.getController();
            controller.setGame(game);

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource(CSS_PATH);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            setScene(scene);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la ventana de batalla", e);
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
     * @return controlador de la ventana de batalla
     */
    public BattleController getController() {
        return controller;
    }
}
