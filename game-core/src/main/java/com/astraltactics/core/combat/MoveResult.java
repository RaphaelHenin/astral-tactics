package com.astraltactics.core.combat;

import com.astraltactics.core.grid.Cell;

/**
 * Outcome of a move request. A rejected move never changes the battlefield.
 */
public sealed interface MoveResult {
    record Moved(Cell from, Cell to) implements MoveResult {
    }

    record Rejected(Reason reason) implements MoveResult {
    }

    enum Reason {
        UNKNOWN_UNIT,
        OUT_OF_GRID,
        NOT_ADJACENT,
        OBSTACLE,
        OCCUPIED
    }
}
