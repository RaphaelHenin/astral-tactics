package com.astraltactics.core.combat;

import com.astraltactics.core.combat.MoveResult.Reason;
import com.astraltactics.core.entity.UnitId;
import com.astraltactics.core.grid.Cell;
import com.astraltactics.core.grid.Grid;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BattlefieldTest {
    private static final UnitId HERO = new UnitId(1);
    private static final UnitId OTHER = new UnitId(2);
    private static final Cell START = new Cell(4, 4);

    private final Battlefield field = new Battlefield(new Grid(10, 10), Set.of(new Cell(5, 4)));

    private Battlefield withHero() {
        field.place(HERO, START);
        return field;
    }

    private static MoveResult rejected(Reason reason) {
        return new MoveResult.Rejected(reason);
    }

    @Test
    void movesToFreeAdjacentCellInAllFourDirections() {
        var battlefield = withHero();
        assertEquals(new MoveResult.Moved(START, new Cell(4, 3)), battlefield.move(HERO, new Cell(4, 3)));
        assertEquals(new MoveResult.Moved(new Cell(4, 3), START), battlefield.move(HERO, START));
        assertEquals(new MoveResult.Moved(START, new Cell(3, 4)), battlefield.move(HERO, new Cell(3, 4)));
        assertEquals(new MoveResult.Moved(new Cell(3, 4), START), battlefield.move(HERO, START));
        assertEquals(new MoveResult.Moved(START, new Cell(4, 5)), battlefield.move(HERO, new Cell(4, 5)));
        assertEquals(new Cell(4, 5), battlefield.positionOf(HERO).orElseThrow());
    }

    @Test
    void rejectsDiagonalDistantAndSameCellTargets() {
        var battlefield = withHero();
        assertEquals(rejected(Reason.NOT_ADJACENT), battlefield.move(HERO, new Cell(3, 3)));
        assertEquals(rejected(Reason.NOT_ADJACENT), battlefield.move(HERO, new Cell(4, 6)));
        assertEquals(rejected(Reason.NOT_ADJACENT), battlefield.move(HERO, START));
    }

    @Test
    void rejectsObstacle() {
        var battlefield = withHero();
        assertEquals(rejected(Reason.OBSTACLE), battlefield.move(HERO, new Cell(5, 4)));
    }

    @Test
    void rejectsOccupiedCell() {
        var battlefield = withHero();
        battlefield.place(OTHER, new Cell(4, 5));
        assertEquals(rejected(Reason.OCCUPIED), battlefield.move(HERO, new Cell(4, 5)));
    }

    @Test
    void rejectsOutsideGridAndUnknownUnit() {
        field.place(HERO, new Cell(0, 0));
        assertEquals(rejected(Reason.OUT_OF_GRID), field.move(HERO, new Cell(-1, 0)));
        assertEquals(rejected(Reason.OUT_OF_GRID), field.move(HERO, null));
        assertEquals(rejected(Reason.UNKNOWN_UNIT), field.move(OTHER, new Cell(1, 0)));
    }

    @Test
    void rejectedMoveLeavesStateUnchanged() {
        var battlefield = withHero();
        battlefield.move(HERO, new Cell(5, 4));
        battlefield.move(HERO, new Cell(9, 9));
        assertEquals(START, battlefield.positionOf(HERO).orElseThrow());
    }

    @Test
    void placeRejectsObstacleOccupiedAndDuplicate() {
        var battlefield = withHero();
        assertThrows(IllegalArgumentException.class, () -> battlefield.place(OTHER, new Cell(5, 4)));
        assertThrows(IllegalArgumentException.class, () -> battlefield.place(OTHER, START));
        assertThrows(IllegalArgumentException.class, () -> battlefield.place(OTHER, new Cell(10, 0)));
        assertThrows(IllegalArgumentException.class, () -> battlefield.place(HERO, new Cell(0, 0)));
    }

    @Test
    void rejectsObstacleOutsideGrid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Battlefield(new Grid(10, 10), Set.of(new Cell(10, 10))));
    }
}
