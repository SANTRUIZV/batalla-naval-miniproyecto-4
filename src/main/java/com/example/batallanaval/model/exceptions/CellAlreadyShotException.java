package com.example.batallanaval.model.exceptions;

import com.example.batallanaval.model.board.Coordinate;

/**
 * Se lanza cuando se dispara a una casilla en la que ya se había disparado.
 * <p>
 * Es una excepción <b>no marcada</b> (hereda de {@link RuntimeException}):
 * el compilador no obliga a atraparla. Es un error de uso, porque la vista
 * no debería dejar disparar dos veces al mismo lugar, pero si pasa el
 * controlador la puede atrapar y mostrar un aviso.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class CellAlreadyShotException extends RuntimeException {

    /** Casilla en la que se repitió el disparo. */
    private final Coordinate coordinate;

    /**
     * Crea la excepción para la casilla indicada.
     *
     * @param coordinate casilla en la que ya se había disparado
     */
    public CellAlreadyShotException(Coordinate coordinate) {
        super("Ya se disparó en la casilla " + coordinate.toLabel());
        this.coordinate = coordinate;
    }

    /**
     * @return casilla en la que se repitió el disparo
     */
    public Coordinate getCoordinate() {
        return coordinate;
    }
}
