package com.astraltactics.core.grid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CellTest {
    @Test
    void distanceCountsOrthogonalSteps() {
        var cell = new Cell(4, 4);
        assertEquals(0, cell.distanceTo(cell));
        assertEquals(1, cell.distanceTo(new Cell(4, 5)));
        assertEquals(2, cell.distanceTo(new Cell(3, 3)));
        assertEquals(7, cell.distanceTo(new Cell(0, 7)));
    }
}
