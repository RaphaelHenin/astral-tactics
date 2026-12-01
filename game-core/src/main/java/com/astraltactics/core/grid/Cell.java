package com.astraltactics.core.grid;

/**
 * Logical grid coordinates, independent of the graphical projection.
 */
public record Cell(int column, int row) {
    /**
     * Number of orthogonal steps between two cells. Adjacent cells are at distance 1.
     */
    public int distanceTo(Cell other) {
        return Math.abs(column - other.column) + Math.abs(row - other.row);
    }
}
