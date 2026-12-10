package com.example.batallanaval.model.board;

/**
 * Dirección en la que se coloca un barco a partir de su primera casilla.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public enum Orientation {

    /** El barco crece hacia la derecha (aumenta la columna). */
    HORIZONTAL,
    /** El barco crece hacia abajo (aumenta la fila). */
    VERTICAL;

    /**
     * Devuelve la otra orientación. Sirve para rotar un barco con la tecla R.
     *
     * @return {@code VERTICAL} si es horizontal, y al revés
     */
    public Orientation toggle() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }
}
