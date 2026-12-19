package com.example.batallanaval.view;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Crea escenas que se pueden redimensionar sin deformar la vista.
 * <p>
 * La vista se arma con su tamaño preferido y se escala de forma uniforme para
 * que quepa en la ventana; el espacio que sobra queda con el fondo de la vista.
 * Si la pantalla es más pequeña que la vista, la ventana arranca reducida.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public final class ScalableScene {

    /** Margen que se deja para bordes de la ventana y barra de tareas. */
    private static final double SCREEN_MARGIN_X = 40;
    private static final double SCREEN_MARGIN_Y = 80;

    /** Escala mínima a la que se permite reducir la ventana. */
    private static final double MIN_SCALE = 0.5;

    private ScalableScene() {
    }

    /**
     * Pone la vista en la ventana dentro de una escena escalable.
     *
     * @param stage  ventana que recibe la escena
     * @param root   vista diseñada a tamaño fijo
     * @param cssUrl hoja de estilos, o null si no hay
     * @return la escena creada
     */
    public static Scene install(Stage stage, Parent root, URL cssUrl) {
        StackPane wrapper = new StackPane(new Group(root));
        wrapper.getStyleClass().addAll(root.getStyleClass());

        Scene scene = new Scene(wrapper);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        root.applyCss();
        double designWidth = root.prefWidth(-1);
        double designHeight = root.prefHeight(designWidth);
        root.resize(designWidth, designHeight);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double initialScale = Math.min(1, Math.min(
                (screen.getWidth() - SCREEN_MARGIN_X) / designWidth,
                (screen.getHeight() - SCREEN_MARGIN_Y) / designHeight));
        wrapper.setPrefSize(designWidth * initialScale, designHeight * initialScale);

        Runnable rescale = () -> {
            double scale = Math.min(
                    wrapper.getWidth() / designWidth,
                    wrapper.getHeight() / designHeight);
            if (scale > 0) {
                root.setScaleX(scale);
                root.setScaleY(scale);
            }
        };
        wrapper.widthProperty().addListener((obs, oldValue, newValue) -> rescale.run());
        wrapper.heightProperty().addListener((obs, oldValue, newValue) -> rescale.run());

        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(designWidth * MIN_SCALE);
        stage.setMinHeight(designHeight * MIN_SCALE);
        stage.sizeToScene();
        return scene;
    }
}
