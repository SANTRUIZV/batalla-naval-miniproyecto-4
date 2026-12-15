
package com.example.batallanaval.model.machine;

import com.example.batallanaval.model.board.Board;
import com.example.batallanaval.model.board.Coordinate;
import java.io.Serializable;

public interface IShotStrategy extends Serializable {

    Coordinate nextShot(Board enemyBoard);

}
