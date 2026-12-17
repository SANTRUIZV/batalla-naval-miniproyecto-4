
package com.example.batallanaval.model.machine;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Coordinate;
import java.io.Serializable;

/**
 * Define el contrato de las estrategias de disparo
 * utilizadas por la máquina.
 *
 * Permite serializar la estrategia para recuperar
 * su estado al cargar una partida.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public interface IShotStrategy extends Serializable {

    /**
     * Determina la siguiente coordenada de disparo.
     *
     * @param enemyBoard tablero del oponente
     * @return coordenada seleccionada para disparar
     */
    Coordinate nextShot(Board enemyBoard);
}
