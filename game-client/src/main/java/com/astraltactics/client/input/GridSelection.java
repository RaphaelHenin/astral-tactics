package com.astraltactics.client.input;

import com.astraltactics.core.grid.Cell;

import java.util.Objects;
import java.util.Optional;

/**
 * UI state, not combat state. Clicking outside the map clears the selection.
 */
public final class GridSelection {
    private Cell hovered;
    private Cell selected;

    public void hover(Cell cell) {
        hovered = Objects.requireNonNull(cell, "cell");
    }

    public void clearHover() {
        hovered = null;
    }

    public void selectHovered() {
        selected = hovered;
    }

    public Optional<Cell> hovered() {
        return Optional.ofNullable(hovered);
    }

    public Optional<Cell> selected() {
        return Optional.ofNullable(selected);
    }
}
