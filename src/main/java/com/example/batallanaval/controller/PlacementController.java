package com.example.batallanaval.controller;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Orientation;
import com.example.batallanaval.model.board.Ship;
import com.example.batallanaval.model.board.ShipType;
import com.example.batallanaval.model.exceptions.InvalidPlacementException;
import com.example.batallanaval.model.game.IGame;
import com.example.batallanaval.view.BattleStage;
import com.example.batallanaval.view.BoardView;
import com.example.batallanaval.view.EnemyFleetStage;
import com.example.batallanaval.view.alert.AlertBox;
import com.example.batallanaval.view.alert.IAlertBox;
import com.example.batallanaval.view.shapes.ShipShape;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controlador de la ventana de colocación de la flota (HU-1).
 * <p>
 * Permite arrastrar los barcos pendientes al tablero, resaltar en verde o rojo
 * las casillas donde caben o no, retirar barcos ya colocados con un clic y
 * rotar la orientación con el botón o con la tecla R.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class PlacementController {

    /** Formato del contenido que se arrastra desde la lista al tablero. */
    private static final DataFormat SHIP_DATA = new DataFormat("application/x-batallanaval-ship");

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

    /** Partida en curso; se asigna cuando la ventana recibe el juego. */
    private IGame game;

    /** Ventana de verificación de la flota enemiga, si está abierta. */
    private EnemyFleetStage enemyFleetStage;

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
        installBoardHandlers();
        refreshView();
        showMessage("Arrastra los barcos al tablero o pulsa Aleatorio.", false);
    }

    /**
     * Asocia la ventana con la partida en curso y usa el tablero del jugador
     * de esa partida.
     *
     * @param game partida en curso
     */
    public void setGame(IGame game) {
        this.game = game;
        if (game != null) {
            this.board = game.getPlayerBoard();
            if (boardView != null) {
                refreshView();
            }
        }
    }

    /**
     * Configura los eventos de arrastre y clic de cada casilla del tablero.
     */
    private void installBoardHandlers() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                final int r = row;
                final int c = col;
                StackPane cell = boardView.getCell(r, c);
                cell.setOnDragOver(event -> onDragOver(event, r, c));
                cell.setOnDragExited(event -> boardView.clearHighlights());
                cell.setOnDragDropped(event -> onDrop(event, r, c));
                cell.setOnDragDetected(event -> onCellDragDetected(event, r, c));
                cell.setOnMouseClicked(event -> onCellClicked(r, c));
            }
        }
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
     * El dibujo usa la orientación actual para que el jugador vea cómo quedará.
     */
    private void populatePendingShips() {
        pendingShipsBox.getChildren().clear();
        List<ShipType> pending = board.getPendingShips();
        for (ShipType type : pending) {
            HBox item = new HBox(10);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("pending-item");

            ShipShape shape = new ShipShape(type, currentOrientation, PENDING_CELL_SIZE);
            shape.setMouseTransparent(true);

            Label name = new Label(type.getDisplayName());
            name.getStyleClass().add("pending-name");

            item.getChildren().addAll(shape, name);
            item.setOnDragDetected(event -> startDrag(event, item, type, currentOrientation));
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
     * Inicia el arrastre de un barco pendiente o de uno ya colocado.
     *
     * @param event       evento de mouse que inició el arrastre
     * @param source      nodo desde el que se arrastra
     * @param type        tipo de barco
     * @param orientation orientación con la que se va a colocar
     */
    private void startDrag(MouseEvent event, Node source, ShipType type, Orientation orientation) {
        Dragboard dragboard = source.startDragAndDrop(TransferMode.MOVE);
        ClipboardContent content = new ClipboardContent();
        content.put(SHIP_DATA, type.name() + ";" + orientation.name());
        dragboard.setContent(content);
        dragboard.setDragView(source.snapshot(null, null));
        source.setOnDragDone(done -> boardView.clearHighlights());
        event.consume();
    }

    /**
     * Lee el barco que se está arrastrando desde el dragboard.
     *
     * @param dragboard contenido del arrastre
     * @return los datos del barco, o null si el contenido no es válido
     */
    private ShipDragData readDragData(Dragboard dragboard) {
        if (dragboard == null || !dragboard.hasContent(SHIP_DATA)) {
            return null;
        }
        Object content = dragboard.getContent(SHIP_DATA);
        if (!(content instanceof String payload)) {
            return null;
        }
        String[] parts = payload.split(";");
        if (parts.length != 2) {
            return null;
        }
        try {
            return new ShipDragData(ShipType.valueOf(parts[0]), Orientation.valueOf(parts[1]));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Resalta las casillas que ocuparía el barco al pasar sobre una casilla.
     *
     * @param event evento de arrastre
     * @param row   fila de la casilla
     * @param col   columna de la casilla
     */
    private void onDragOver(DragEvent event, int row, int col) {
        ShipDragData data = readDragData(event.getDragboard());
        if (data == null) {
            return;
        }
        event.acceptTransferModes(TransferMode.MOVE);
        highlightPlacement(data.type(), data.orientation(), row, col);
        event.consume();
    }

    /**
     * Pinta en verde o rojo las casillas que ocuparía el barco.
     *
     * @param type        tipo de barco
     * @param orientation orientación con la que se arrastra
     * @param row         fila de la primera casilla
     * @param col         columna de la primera casilla
     */
    private void highlightPlacement(ShipType type, Orientation orientation, int row, int col) {
        boardView.clearHighlights();
        boolean valid = board.canPlace(type, row, col, orientation);
        for (int i = 0; i < type.getSize(); i++) {
            int cellRow = row + (orientation == Orientation.VERTICAL ? i : 0);
            int cellCol = col + (orientation == Orientation.HORIZONTAL ? i : 0);
            boardView.highlightCell(cellRow, cellCol, valid);
        }
    }

    /**
     * Suelta el barco arrastrado en una casilla e intenta colocarlo.
     *
     * @param event evento de soltar
     * @param row   fila de la casilla
     * @param col   columna de la casilla
     */
    private void onDrop(DragEvent event, int row, int col) {
        ShipDragData data = readDragData(event.getDragboard());
        boolean success = false;
        if (data != null) {
            try {
                board.placeShip(data.type(), row, col, data.orientation());
                showMessage("", false);
                success = true;
            } catch (InvalidPlacementException e) {
                showMessage(e.getMessage(), true);
            }
        }
        boardView.clearHighlights();
        refreshView();
        event.setDropCompleted(success);
        event.consume();
    }

    /**
     * Inicia el arrastre de un barco ya colocado, retirándolo del tablero para
     * que el jugador lo pueda volver a ubicar.
     *
     * @param event evento de mouse
     * @param row   fila de la casilla pulsada
     * @param col   columna de la casilla pulsada
     */
    private void onCellDragDetected(MouseEvent event, int row, int col) {
        Ship ship = board.getShipAt(row, col);
        if (ship == null) {
            return;
        }
        ShipType type = ship.getType();
        Orientation orientation = ship.getOrientation();
        board.removeShip(ship);
        refreshView();
        boardView.clearHighlights();
        showMessage("Barco retirado; suéltalo en una casilla válida.", false);
        startDrag(event, boardView.getCell(row, col), type, orientation);
    }

    /**
     * Retira un barco colocado cuando el jugador hace clic sobre él.
     *
     * @param row fila de la casilla pulsada
     * @param col columna de la casilla pulsada
     */
    private void onCellClicked(int row, int col) {
        Ship ship = board.getShipAt(row, col);
        if (ship == null) {
            return;
        }
        board.removeShip(ship);
        boardView.clearHighlights();
        refreshView();
        showMessage("Barco retirado. Vuelve a colocarlo.", false);
    }

    /**
     * Alterna la orientación actual y actualiza el dibujo de los pendientes.
     */
    public void rotate() {
        currentOrientation = currentOrientation.toggle();
        boardView.clearHighlights();
        populatePendingShips();
        showMessage("Orientación: "
                + (currentOrientation == Orientation.HORIZONTAL ? "horizontal" : "vertical"), false);
    }

    /**
     * Handler del botón "Rotar (R)".
     */
    @FXML
    private void onRotate() {
        rotate();
    }

    /**
     * Handler del botón "Aleatorio": limpia el tablero y coloca toda la flota al azar.
     */
    @FXML
    private void onRandom() {
        board.clear();
        board.placeFleetRandomly();
        boardView.clearHighlights();
        refreshView();
        showMessage("Flota colocada al azar.", false);
    }

    /**
     * Handler del botón "Ver flota enemiga": abre la ventana de verificación
     * con el tablero de la máquina (HU-3).
     */
    @FXML
    private void onEnemyFleet() {
        if (game == null) {
            alertBox.showError("Flota enemiga", "No hay una partida activa.");
            return;
        }
        if (enemyFleetStage != null && enemyFleetStage.isShowing()) {
            enemyFleetStage.close();
        }
        enemyFleetStage = new EnemyFleetStage(game.getMachineBoard());
        enemyFleetStage.show();
    }

    /**
     * Handler del botón "Iniciar batalla": inicia la batalla en el juego,
     * cierra la verificación de flota si quedó abierta y abre la ventana
     * de batalla.
     */
    @FXML
    private void onStartBattle() {
        if (!board.isFleetComplete()) {
            showMessage("Debes colocar los 10 barcos antes de iniciar.", true);
            return;
        }
        if (game == null) {
            alertBox.showError("Batalla Naval", "No hay una partida activa.");
            return;
        }
        try {
            game.startBattle();
        } catch (IllegalStateException e) {
            showMessage(e.getMessage(), true);
            return;
        }
        if (enemyFleetStage != null && enemyFleetStage.isShowing()) {
            enemyFleetStage.close();
        }
        new BattleStage(game).show();
        startBattleButton.getScene().getWindow().hide();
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

    /**
     * Datos del barco que se está arrastrando.
     *
     * @param type        tipo de barco
     * @param orientation orientación con la que se coloca
     */
    private record ShipDragData(ShipType type, Orientation orientation) {
    }
}
