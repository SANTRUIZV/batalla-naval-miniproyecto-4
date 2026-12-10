package com.example.batallanaval.model.exceptions;

/**
 * Se lanza cuando un barco no se puede colocar: se sale del tablero,
 * queda encima de otro barco o ya están puestos todos los de su tipo.
 * <p>
 * Es una excepción <b>marcada</b> (hereda de {@link Exception}): quien llama a
 * {@code Board.placeShip} está obligado a atraparla o a declararla con
 * {@code throws}. Tiene sentido que sea marcada porque el jugador puede
 * soltar un barco en un lugar inválido en cualquier momento y el programa
 * siempre debe responderle.
 *
 * @author Santiago Ruiz Vanegas
 * @version 1.0
 */
public class InvalidPlacementException extends Exception {

    /**
     * Crea la excepción con un mensaje para mostrarle al jugador.
     *
     * @param message explicación de por qué no se pudo colocar el barco
     */
    public InvalidPlacementException(String message) {
        super(message);
    }
}
