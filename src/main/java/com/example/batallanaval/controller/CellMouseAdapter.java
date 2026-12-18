package com.example.batallanaval.controller;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/**
 * Clase adaptadora de eventos de mouse (patrón Adapter).
 * <p>
 * Implementa {@link EventHandler} para {@link MouseEvent} y reparte los
 * eventos de clic, entrada y salida en tres métodos vacíos. Cada tablero
 * hereda de esta clase y solo sobrescribe los eventos que necesita, sin
 * tener que implementar el método {@link #handle(MouseEvent)}.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public abstract class CellMouseAdapter implements EventHandler<MouseEvent> {

    /**
     * Atrapa el evento de JavaFX y lo envía al método que le corresponde.
     *
     * @param event evento de mouse
     */
    @Override
    public final void handle(MouseEvent event) {
        if (event.getEventType() == MouseEvent.MOUSE_CLICKED) {
            onClick(event);
        } else if (event.getEventType() == MouseEvent.MOUSE_ENTERED) {
            onEnter(event);
        } else if (event.getEventType() == MouseEvent.MOUSE_EXITED) {
            onExit(event);
        }
    }

    /**
     * Se ejecuta cuando el jugador hace clic en una casilla.
     *
     * @param event evento de clic
     */
    public void onClick(MouseEvent event) {
    }

    /**
     * Se ejecuta cuando el mouse entra en una casilla.
     *
     * @param event evento de entrada
     */
    public void onEnter(MouseEvent event) {
    }

    /**
     * Se ejecuta cuando el mouse sale de una casilla.
     *
     * @param event evento de salida
     */
    public void onExit(MouseEvent event) {
    }
}
