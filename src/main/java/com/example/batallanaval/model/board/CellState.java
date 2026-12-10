package com.example.batallanaval.model.board;

/**
 * Estado de una casilla del tablero. La vista lo usa para saber qué dibujar.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public enum CellState {

    /** Agua sin disparar. */
    EMPTY,
    /** Parte de un barco que todavía no ha recibido disparo. */
    SHIP,
    /** Disparo al agua (se dibuja una X). */
    WATER,
    /** Parte de un barco tocado que aún no se hunde. */
    HIT,
    /** Parte de un barco hundido. */
    SUNK
}
