package com.example.batallanaval.view;

import com.example.batallanaval.model.board.Board;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

/**
 * Ventana de verificación de la flota enemiga (HU-3).
 * <p>
 * Muestra un {@link BoardView} con {@code showShips = true} para que el
 * jugador pueda ver la flota de la máquina antes de iniciar la batalla.
 * Tiene icono y no se puede redimensionar.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class EnemyFleetStage extends Stage {

    private static final String CSS_PATH = "/com/example/batallanaval/styles.css";
    private static final String ICON_PATH = "/com/example/batallanaval/images/favicon.png";

    /**
     * Crea la ventana con el tablero de la flota enemiga.
     *
     * @param machineBoard tablero de la máquina que se quiere mostrar
     */
    public EnemyFleetStage(Board machineBoard) {
        Objects.requireNonNull(machineBoard, "El tablero de la máquina no puede ser null");
        setTitle("Batalla Naval - Flota enemiga");
        setResizable(false);

        BoardView boardView = new BoardView();
        boardView.render(machineBoard, true);

        Label title = new Label("Flota enemiga");
        title.getStyleClass().add("panel-title");

        VBox root = new VBox(12, title, boardView);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("enemy-fleet-root");

        Scene scene = new Scene(root);
        URL cssUrl = getClass().getResource(CSS_PATH);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        setScene(scene);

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
}
