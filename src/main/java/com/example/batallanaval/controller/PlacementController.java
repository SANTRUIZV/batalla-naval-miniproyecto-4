package com.example.batallanaval.controller;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Orientation;
import com.example.batallanaval.model.board.ShipType;
import com.example.batallanaval.view.BoardView;
import com.example.batallanaval.view.alert.AlertBox;
import com.example.batallanaval.view.alert.IAlertBox;
import com.example.batallanaval.view.shapes.ShipShape;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controlador de la ventana de colocación de la flota (HU-1).
 * <p>
 * Muestra los barcos que faltan por colocar y el tablero del humano. En este
 * commit los botones tienen el comportamiento base; el arrastre, el resaltado
 * verde/rojo y la rotación con la tecla R se completan en J3.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class PlacementController {

    /** Tamaño de las casillas pequeñas de la lista de barcos pendientes. */
    private static final double PENDING_CELL_SIZE = 22;

    /** Lista donde se muestran los barcos que faltan por colocar. */
    @FXML
    private VBox pendingShipsBox;

    /** Contenedor donde se ubica el tablero del humano. */
    @FXML
    private StackPane boardContainer;

    /** Botón para rotar el barco seleccionado. */
    @FXML
    private Button rotateButton;

    /** Botón para colocar la flota al azar. */
    @FXML
    private Button randomButton;

    /** Botón para ver la flota de la máquina antes de la batalla. */
    @FXML
    private Button enemyFleetButton;

    /** Botón para pasar a la batalla. */
    @FXML
    private Button startBattleButton;

    /** Etiqueta para mensajes y errores de colocación. */
    @FXML
    private Label messageLabel;

    /** Caja de alertas para avisarle al jugador. */
    private final IAlertBox alertBox = new AlertBox();

    /** Tablero del humano que se está armando. */
    private Board board = new Board();

    /** Tablero visual reutilizable. */
    private BoardView boardView;

    /** Orientación que se usará al colocar un barco. */
    private Orientation currentOrientation = Orientation.HORIZONTAL;

    /**
     * Se ejecuta cuando JavaFX termina de cargar el FXML.
     */
    @FXML
    private void initialize() {
        boardView = new BoardView();
        boardContainer.getChildren().setAll(boardView);
        refreshView();
        showMessage("Arrastra los barcos al tablero o pulsa Aleatorio.", false);
    }

    /**
     * Vuelve a dibujar los barcos, la lista de pendientes y el estado del botón
     * "Iniciar batalla".
     */
    private void refreshView() {
        boardView.drawShips(board);
        populatePendingShips();
        startBattleButton.setDisable(!board.isFleetComplete());
    }

    /**
     * Llena la columna izquierda con un {@link ShipShape} por cada barco pendiente.
     */
    private void populatePendingShips() {
        pendingShipsBox.getChildren().clear();
        List<ShipType> pending = board.getPendingShips();
        for (ShipType type : pending) {
            HBox item = new HBox(10);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("pending-item");

            ShipShape shape = new ShipShape(type, Orientation.HORIZONTAL, PENDING_CELL_SIZE);
            shape.setMouseTransparent(true);

            Label name = new Label(type.getDisplayName());
            name.getStyleClass().add("pending-name");

            item.getChildren().addAll(shape, name);
            pendingShipsBox.getChildren().add(item);
        }
    }

    /**
     * Muestra un mensaje en la etiqueta inferior.
     *
     * @param text  texto del mensaje
     * @param error true si se pinta como error; false como mensaje normal
     */
    private void showMessage(String text, boolean error) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("message-ok", "message-error");
        messageLabel.getStyleClass().add(error ? "message-error" : "message-ok");
    }

    /**
     * Handler base del botón "Rotar (R)": cambia la orientación actual.
     * En J3 se completa con la tecla R y el resaltado al arrastrar.
     */
    @FXML
    private void onRotate() {
        currentOrientation = currentOrientation.toggle();
        showMessage("Orientación: " + currentOrientation.name().toLowerCase(), false);
    }

    /**
     * Handler base del botón "Aleatorio": coloca toda la flota al azar.
     */
    @FXML
    private void onRandom() {
        board.placeFleetRandomly();
        refreshView();
        showMessage("Flota colocada al azar.", false);
    }

    /**
     * Handler base del botón "Ver flota enemiga". La ventana de verificación
     * se agrega en J5.
     */
    @FXML
    private void onEnemyFleet() {
        alertBox.showInfo("Flota enemiga",
                "La verificación de la flota enemiga estará disponible próximamente.");
    }

    /**
     * Handler base del botón "Iniciar batalla". La transición a la batalla
     * se conecta en J4.
     */
    @FXML
    private void onStartBattle() {
        if (!board.isFleetComplete()) {
            showMessage("Debes colocar los 10 barcos antes de iniciar.", true);
            return;
        }
        alertBox.showInfo("Batalla Naval", "¡Flota lista! La batalla estará disponible próximamente.");
    }

    /**
     * @return tablero del humano que se está armando
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Reemplaza el tablero del humano y refresca la vista.
     *
     * @param board nuevo tablero
     */
    public void setBoard(Board board) {
        this.board = board;
        if (boardView != null) {
            refreshView();
        }
    }

    /**
     * @return orientación actual usada al colocar barcos
     */
    public Orientation getCurrentOrientation() {
        return currentOrientation;
    }

    /**
     * @return tablero visual del humano
     */
    public BoardView getBoardView() {
        return boardView;
    }
}
