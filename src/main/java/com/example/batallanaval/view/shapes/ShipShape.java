package com.example.batallanaval.view.shapes;

import com.example.batallanaval.model.board.Orientation;
import com.example.batallanaval.model.board.ShipType;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Dibujo de un barco hecho con figuras 2D de JavaFX.
 * <p>
 * Partes del dibujo:
 * <ul>
 *   <li><b>Casco</b>: {@link Rectangle} con las esquinas redondeadas
 *       ({@code arcWidth} y {@code arcHeight}).</li>
 *   <li><b>Proa</b> (la punta): {@link Polygon} de tres puntos.</li>
 *   <li><b>Escotillas</b>: un {@link Circle} por casilla.</li>
 *   <li><b>Torre</b> (solo el portaaviones y los submarinos): otro {@link Rectangle}.</li>
 * </ul>
 * Mide exactamente {@code tamaño × cellSize} por {@code cellSize}, para que encaje
 * en las casillas del tablero (con {@code GridPane.setColumnSpan} o {@code setRowSpan}).
 * <p>
 * Las coordenadas se calculan como si el barco fuera horizontal. Si es
 * vertical, se intercambian x e y. No se usa {@code setRotate} porque el
 * {@code GridPane} acomoda los nodos sin tener en cuenta la rotación.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class ShipShape extends Group {

    private final ShipType type;
    private final Orientation orientation;
    private final double cellSize;

    /**
     * Crea el dibujo de un barco.
     *
     * @param type        tipo del barco (define el largo y el color)
     * @param orientation horizontal o vertical
     * @param cellSize    lado de una casilla del tablero, en píxeles
     */
    public ShipShape(ShipType type, Orientation orientation, double cellSize) {
        this.type = type;
        this.orientation = orientation;
        this.cellSize = cellSize;
        draw();
    }

    /**
     * Arma todas las figuras del barco y las agrega al grupo.
     */
    private void draw() {
        double length = type.getSize() * cellSize;
        double margin = cellSize * 0.1;
        double hullTop = cellSize * 0.2;
        double hullHeight = cellSize * 0.6;
        double bowLength = cellSize * 0.35;

        // Fondo transparente: hace que el grupo mida justo lo que ocupan sus casillas.
        Rectangle base = rect(0, 0, length, cellSize);
        base.setFill(Color.TRANSPARENT);

        // Casco: desde la popa (izquierda) hasta donde empieza la proa.
        Rectangle hull = rect(margin, hullTop, length - margin - bowLength, hullHeight);
        hull.setArcWidth(cellSize * 0.4);
        hull.setArcHeight(cellSize * 0.4);
        hull.setFill(hullColor());
        hull.setStroke(Color.BLACK);
        hull.setStrokeWidth(1.5);

        // Proa: triángulo pegado al final del casco.
        double bowStart = length - margin - bowLength - 1;
        Polygon bow = polygon(
                bowStart, hullTop,
                length - margin, cellSize / 2,
                bowStart, hullTop + hullHeight);
        bow.setFill(hullColor());
        bow.setStroke(Color.BLACK);
        bow.setStrokeWidth(1.5);

        getChildren().addAll(base, hull, bow);

        // Torre de mando en los barcos más grandes.
        if (type == ShipType.CARRIER || type == ShipType.SUBMARINE) {
            Rectangle tower = rect(cellSize * 0.35, cellSize * 0.32, cellSize * 0.5, cellSize * 0.36);
            tower.setArcWidth(cellSize * 0.1);
            tower.setArcHeight(cellSize * 0.1);
            tower.setFill(hullColor().darker());
            tower.setStroke(Color.BLACK);
            getChildren().add(tower);
        }

        // Una escotilla por casilla (se salta la de la torre).
        int firstHatch = (type == ShipType.CARRIER || type == ShipType.SUBMARINE) ? 1 : 0;
        for (int i = firstHatch; i < type.getSize(); i++) {
            double centerX = i * cellSize + cellSize * 0.45;
            Circle hatch = circle(centerX, cellSize / 2, cellSize * 0.1);
            hatch.setFill(Color.LIGHTGRAY);
            hatch.setStroke(Color.BLACK);
            getChildren().add(hatch);
        }
    }

    /**
     * @return color del casco según el tipo de barco
     */
    private Color hullColor() {
        switch (type) {
            case CARRIER:
                return Color.web("#4a5560");
            case SUBMARINE:
                return Color.web("#2f4f4f");
            case DESTROYER:
                return Color.web("#6b7b8c");
            default:
                return Color.web("#9aa5b1");
        }
    }

    /**
     * Crea un rectángulo. Si el barco es vertical, intercambia x con y y el ancho con el alto.
     */
    private Rectangle rect(double x, double y, double width, double height) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Rectangle(x, y, width, height);
        }
        return new Rectangle(y, x, height, width);
    }

    /**
     * Crea un círculo. Si el barco es vertical, intercambia el centro x con el centro y.
     */
    private Circle circle(double centerX, double centerY, double radius) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Circle(centerX, centerY, radius);
        }
        return new Circle(centerY, centerX, radius);
    }

    /**
     * Crea un polígono a partir de pares (x, y). Si el barco es vertical,
     * intercambia x con y en cada punto.
     */
    private Polygon polygon(double... points) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < points.length; i += 2) {
            if (orientation == Orientation.HORIZONTAL) {
                polygon.getPoints().addAll(points[i], points[i + 1]);
            } else {
                polygon.getPoints().addAll(points[i + 1], points[i]);
            }
        }
        return polygon;
    }

    /**
     * @return tipo del barco dibujado
     */
    public ShipType getType() {
        return type;
    }

    /**
     * @return orientación del barco dibujado
     */
    public Orientation getOrientation() {
        return orientation;
    }
}
