package com.example.batallanaval.controller;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.ShotResult;
import com.example.batallanaval.model.exceptions.CellAlreadyShotException;
import com.example.batallanaval.model.game.Game;
import com.example.batallanaval.model.game.IGame;
import com.example.batallanaval.model.game.IGameObserver;
import com.example.batallanaval.view.BoardView;
import com.example.batallanaval.view.PlacementStage;
import com.example.batallanaval.view.alert.AlertBox;
import com.example.batallanaval.view.alert.IAlertBox;
import com.example.batallanaval.view.shapes.MarkerShapes;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

/**
 * Controlador de la ventana de batalla (HU-2).
 * <p>
 * Implementa {@link IGameObserver}: el modelo le avisa de cada disparo, del
 * cambio de turno y del fin de la partida. También conecta los clics del
 * tablero principal con el juego usando {@link CellMouseAdapter} (patrón
 * Adapter) y bloquea el tablero mientras dispara la máquina.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class BattleController implements IGameObserver {

    /** Lado de las marcas de la leyenda, en píxeles. */
    private static final double LEGEND_MARKER_SIZE = 22;

    /** Clase CSS que resalta la casilla bajo el mouse. */
    private static final String HOVER_CLASS = "cell-hover";

    /** Clase CSS del turno del jugador. */
    private static final String TURN_PLAYER_CLASS = "turn-player";

    /** Clase CSS del turno de la máquina. */
    private static final String TURN_MACHINE_CLASS = "turn-machine";

    /** Clase CSS del resultado de victoria. */
    private static final String GAME_WON_CLASS = "turn-victory";

    /** Clase CSS del resultado de derrota. */
    private static final String GAME_LOST_CLASS = "turn-defeat";

    @FXML
    private Label nicknameLabel;

    @FXML
    private Label turnLabel;

    @FXML
    private StackPane playerBoardContainer;

    @FXML
    private StackPane machineBoardContainer;

    @FXML
    private Label playerSunkLabel;

    @FXML
    private Label machineSunkLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private HBox legendBox;

    private final IAlertBox alertBox = new AlertBox();

    private IGame game;
    private BoardView playerBoardView;
    private BoardView machineBoardView;

    /**
     * Se ejecuta cuando JavaFX termina de cargar el FXML.
     */
    @FXML
    private void initialize() {
        buildLegend();
    }

    /**
     * Conecta el controlador con el juego: crea los dos tableros visuales,
     * instala los eventos del tablero principal y se registra como observador.
     *
     * @param game juego en curso
     */
    public void setGame(IGame game) {
        this.game = game;

        playerBoardView = new BoardView();
        machineBoardView = new BoardView();
        machineBoardView.getStyleClass().add("battle-main-board");

        playerBoardContainer.getChildren().setAll(playerBoardView);
        machineBoardContainer.getChildren().setAll(machineBoardView);

        nicknameLabel.setText(game.getNickname());
        playerBoardView.render(game.getPlayerBoard(), true);
        machineBoardView.render(game.getMachineBoard(), false);

        installMainBoardHandlers();
        updateSunkCounts();
        updateTurn(game.isPlayerTurn());

        game.addObserver(this);

        if (game.isGameOver()) {
            applyGameOverVisual(game.playerWon());
        }
    }

    /**
     * Llena la leyenda inferior con las marcas de agua, tocado y hundido.
     */
    private void buildLegend() {
        legendBox.getChildren().addAll(
                legendItem(MarkerShapes.water(LEGEND_MARKER_SIZE), "Agua"),
                legendItem(MarkerShapes.hit(LEGEND_MARKER_SIZE), "Tocado"),
                legendItem(MarkerShapes.sunk(LEGEND_MARKER_SIZE), "Hundido"));
    }

    /**
     * Crea un elemento de la leyenda con su marca y su texto.
     *
     * @param marker marca que se muestra
     * @param text   nombre del resultado
     * @return el elemento listo para agregar a la leyenda
     */
    private Node legendItem(Node marker, String text) {
        StackPane markerBox = new StackPane(marker);
        markerBox.setMinSize(LEGEND_MARKER_SIZE, LEGEND_MARKER_SIZE);
        markerBox.setPrefSize(LEGEND_MARKER_SIZE, LEGEND_MARKER_SIZE);
        markerBox.setMaxSize(LEGEND_MARKER_SIZE, LEGEND_MARKER_SIZE);
        markerBox.setMouseTransparent(true);

        Label label = new Label(text);
        label.getStyleClass().add("legend-text");

        HBox item = new HBox(6, markerBox, label);
        item.setAlignment(Pos.CENTER_LEFT);
        item.getStyleClass().add("legend-item");
        return item;
    }

    /**
     * Instala el adaptador de mouse en cada casilla del tablero principal.
     */
    private void installMainBoardHandlers() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                StackPane cell = machineBoardView.getCell(row, col);
                CellMouseAdapter adapter = new MainBoardCellAdapter(row, col);
                cell.addEventHandler(MouseEvent.MOUSE_CLICKED, adapter);
                cell.addEventHandler(MouseEvent.MOUSE_ENTERED, adapter);
                cell.addEventHandler(MouseEvent.MOUSE_EXITED, adapter);
            }
        }
    }

    /**
     * Realiza un disparo del jugador en la casilla indicada.
     *
     * @param row fila de la casilla (0 a 9)
     * @param col columna de la casilla (0 a 9)
     */
    private void shoot(int row, int col) {
        if (game == null || game.isGameOver() || !game.isPlayerTurn()) {
            return;
        }
        try {
            game.playerShoot(row, col);
            showMessage("", false);
        } catch (CellAlreadyShotException e) {
            showMessage("Ya disparaste ahí", true);
        } catch (IllegalStateException e) {
            showMessage(e.getMessage(), true);
        }
    }

    /**
     * Actualiza el texto y el estilo del indicador de turno y bloquea el
     * tablero principal cuando le toca a la máquina.
     *
     * @param playerTurn true si es el turno del jugador
     */
    private void updateTurn(boolean playerTurn) {
        turnLabel.getStyleClass().removeAll(TURN_PLAYER_CLASS, TURN_MACHINE_CLASS);
        if (playerTurn) {
            turnLabel.setText("Turno de " + game.getNickname());
            turnLabel.getStyleClass().add(TURN_PLAYER_CLASS);
        } else {
            turnLabel.setText("Turno de la máquina...");
            turnLabel.getStyleClass().add(TURN_MACHINE_CLASS);
        }
        boolean blocked = !playerTurn || game.isGameOver();
        machineBoardView.setDisable(blocked);
        if (blocked) {
            clearHover();
        }
    }

    /**
     * Actualiza el conteo de barcos hundidos de ambos jugadores.
     */
    private void updateSunkCounts() {
        int playerSunk = game.getMachineBoard().getSunkCount();
        int machineSunk = game.getPlayerBoard().getSunkCount();
        playerSunkLabel.setText("Barcos enemigos hundidos por ti: " + playerSunk);
        machineSunkLabel.setText("Barcos tuyos hundidos por la máquina: " + machineSunk);
    }

    /**
     * Quita el resaltado de mouse de todas las casillas del tablero principal.
     */
    private void clearHover() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                machineBoardView.getCell(row, col).getStyleClass().remove(HOVER_CLASS);
            }
        }
    }

    /**
     * Muestra un mensaje en la etiqueta central.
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
     * {@inheritDoc}
     */
    @Override
    public void onPlayerBoardShot(int row, int col, ShotResult result) {
        if (result == ShotResult.SUNK) {
            playerBoardView.render(game.getPlayerBoard(), true);
        } else {
            playerBoardView.drawMarker(row, col, result);
        }
        updateSunkCounts();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onMachineBoardShot(int row, int col, ShotResult result) {
        if (result == ShotResult.SUNK) {
            machineBoardView.render(game.getMachineBoard(), false);
        } else {
            machineBoardView.drawMarker(row, col, result);
        }
        updateSunkCounts();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTurnChanged(boolean playerTurn) {
        updateTurn(playerTurn);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onGameOver(boolean playerWon) {
        applyGameOverVisual(playerWon);

        boolean playAgain = alertBox.showGameOver(
                playerWon ? "¡Victoria!" : "Derrota",
                playerWon
                        ? "Hundiste toda la flota enemiga. ¿Quieres jugar de nuevo?"
                        : "La máquina hundió toda tu flota. ¿Quieres jugar de nuevo?");

        if (playAgain) {
            restartGame();
        } else {
            exitGame();
        }
    }

    /**
     * Pinta el resultado final en la ventana de batalla.
     *
     * @param playerWon true si ganó el jugador humano
     */
    private void applyGameOverVisual(boolean playerWon) {
        turnLabel.getStyleClass().removeAll(
                TURN_PLAYER_CLASS, TURN_MACHINE_CLASS, GAME_WON_CLASS, GAME_LOST_CLASS);
        if (playerWon) {
            turnLabel.setText("¡Ganaste!");
            turnLabel.getStyleClass().add(GAME_WON_CLASS);
            showMessage("Hundiste toda la flota enemiga.", false);
        } else {
            turnLabel.setText("¡Perdiste!");
            turnLabel.getStyleClass().add(GAME_LOST_CLASS);
            showMessage("La máquina hundió toda tu flota.", true);
        }
        machineBoardView.setDisable(true);
        clearHover();
        updateSunkCounts();
    }

    /**
     * Detiene la partida actual y abre una nueva colocación de flota con el
     * mismo nickname.
     */
    private void restartGame() {
        String nickname = game.getNickname();
        game.stop();
        IGame nextGame = new Game();
        nextGame.newGame(nickname);
        new PlacementStage(nextGame).show();
        turnLabel.getScene().getWindow().hide();
    }

    /**
     * Detiene la partida y cierra la aplicación.
     */
    private void exitGame() {
        game.stop();
        Platform.exit();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onSaveError(String message) {
        showMessage(message, true);
        alertBox.showError("Error al guardar", message);
    }

    /**
     * Adaptador de mouse de una casilla del tablero principal. Hereda de
     * {@link CellMouseAdapter} y solo sobrescribe clic, entrada y salida.
     */
    private final class MainBoardCellAdapter extends CellMouseAdapter {

        private final int row;
        private final int col;

        /**
         * @param row fila de la casilla (0 a 9)
         * @param col columna de la casilla (0 a 9)
         */
        private MainBoardCellAdapter(int row, int col) {
            this.row = row;
            this.col = col;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void onClick(MouseEvent event) {
            shoot(row, col);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void onEnter(MouseEvent event) {
            if (game != null && !game.isGameOver() && game.isPlayerTurn()) {
                machineBoardView.getCell(row, col).getStyleClass().add(HOVER_CLASS);
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void onExit(MouseEvent event) {
            machineBoardView.getCell(row, col).getStyleClass().remove(HOVER_CLASS);
        }
    }
}
