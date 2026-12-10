package com.example.batallanaval.model.board;

/**
 * Resultado de un disparo.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public enum ShotResult {

    /** No había barco. Pasa el turno al oponente. */
    WATER,
    /** Le dio a un barco que todavía tiene casillas sanas. Vuelve a disparar. */
    HIT,
    /** Le dio a la última casilla sana de un barco. Vuelve a disparar. */
    SUNK
}
