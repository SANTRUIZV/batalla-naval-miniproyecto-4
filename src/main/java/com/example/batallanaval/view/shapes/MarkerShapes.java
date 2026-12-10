package com.example.batallanaval.view.shapes;

import com.example.batallanaval.model.board.ShotResult;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

/**
 * Marcas que se dibujan sobre una casilla después de un disparo,
 * hechas con figuras 2D de JavaFX:
 * <ul>
 *   <li><b>Agua</b>: una X roja con dos {@link Line}.</li>
 *   <li><b>Tocado</b>: una bomba con un {@link Circle} y la mecha con una {@link QuadCurve}.</li>
 *   <li><b>Hundido</b>: una llama con un {@link Path} de curvas ({@link QuadCurveTo}).</li>
 * </ul>
 * Cada marca mide {@code size × size}, el tamaño de una casilla.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public final class MarkerShapes {

    /** Clase de utilidad: solo tiene métodos estáticos. */
    private MarkerShapes() {
    }

    /**
     * Devuelve la marca que corresponde al resultado de un disparo.
     *
     * @param result agua, tocado o hundido
     * @param size   lado de la casilla, en píxeles
     * @return la marca lista para agregar a la casilla
     */
    public static Node forResult(ShotResult result, double size) {
        switch (result) {
            case WATER:
                return water(size);
            case HIT:
                return hit(size);
            default:
                return sunk(size);
        }
    }

    /**
     * Marca de agua: una X roja.
     *
     * @param size lado de la casilla, en píxeles
     * @return la X
     */
    public static Node water(double size) {
        double min = size * 0.25;
        double max = size * 0.75;

        Line line1 = new Line(min, min, max, max);
        Line line2 = new Line(max, min, min, max);
        for (Line line : new Line[]{line1, line2}) {
            line.setStroke(Color.web("#d62828"));
            line.setStrokeWidth(size * 0.1);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
        }
        return new Group(base(size), line1, line2);
    }

    /**
     * Marca de tocado: una bomba negra con la mecha encendida.
     *
     * @param size lado de la casilla, en píxeles
     * @return la bomba
     */
    public static Node hit(double size) {
        Circle bomb = new Circle(size * 0.45, size * 0.57, size * 0.26, Color.web("#1d1d1d"));

        // Brillo pequeño para que se vea redonda.
        Circle shine = new Circle(size * 0.37, size * 0.49, size * 0.06, Color.web("#8a8a8a"));

        // Mecha: curva desde la parte de arriba de la bomba.
        QuadCurve fuse = new QuadCurve(
                size * 0.6, size * 0.36,
                size * 0.68, size * 0.12,
                size * 0.82, size * 0.2);
        fuse.setFill(null);
        fuse.setStroke(Color.web("#8b5a2b"));
        fuse.setStrokeWidth(size * 0.06);
        fuse.setStrokeLineCap(StrokeLineCap.ROUND);

        // Chispa al final de la mecha.
        Circle spark = new Circle(size * 0.84, size * 0.18, size * 0.07, Color.web("#ffb703"));

        return new Group(base(size), bomb, shine, fuse, spark);
    }

    /**
     * Marca de hundido: una llama naranja con el centro amarillo.
     *
     * @param size lado de la casilla, en píxeles
     * @return la llama
     */
    public static Node sunk(double size) {
        Path outer = flame(size * 0.5, size * 0.1, size * 0.9, size * 0.3);
        outer.setFill(Color.web("#f77f00"));
        outer.setStroke(Color.web("#d62828"));
        outer.setStrokeWidth(size * 0.04);

        Path inner = flame(size * 0.5, size * 0.4, size * 0.86, size * 0.15);
        inner.setFill(Color.web("#fcbf49"));

        return new Group(base(size), outer, inner);
    }

    /**
     * Dibuja una llama con cuatro curvas: punta arriba y base redonda abajo.
     *
     * @param centerX   centro horizontal de la llama
     * @param top       y de la punta
     * @param bottom    y de la base
     * @param halfWidth mitad del ancho de la llama
     * @return el contorno de la llama
     */
    private static Path flame(double centerX, double top, double bottom, double halfWidth) {
        double height = bottom - top;
        double left = centerX - halfWidth;
        double right = centerX + halfWidth;
        double middle = top + height * 0.65;

        Path path = new Path();
        path.getElements().addAll(
                new MoveTo(centerX, top),
                // Lado derecho: de la punta hacia afuera.
                new QuadCurveTo(right + halfWidth * 0.1, top + height * 0.4, right, middle),
                // Base derecha: se cierra hacia abajo.
                new QuadCurveTo(right, bottom, centerX, bottom),
                // Base izquierda.
                new QuadCurveTo(left, bottom, left, middle),
                // Lado izquierdo: vuelve a la punta.
                new QuadCurveTo(left - halfWidth * 0.1, top + height * 0.4, centerX, top),
                new ClosePath());
        return path;
    }

    /**
     * Cuadrado transparente del tamaño de la casilla. Hace que todas las
     * marcas midan lo mismo y queden centradas.
     *
     * @param size lado de la casilla
     * @return el cuadrado
     */
    private static Rectangle base(double size) {
        Rectangle base = new Rectangle(size, size);
        base.setFill(Color.TRANSPARENT);
        return base;
    }
}
