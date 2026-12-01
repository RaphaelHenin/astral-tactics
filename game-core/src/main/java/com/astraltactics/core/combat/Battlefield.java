package com.astraltactics.core.combat;

import com.astraltactics.core.combat.MoveResult.Reason;
import com.astraltactics.core.entity.UnitId;
import com.astraltactics.core.grid.Cell;
import com.astraltactics.core.grid.Grid;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Rules state: grid, obstacles and unit positions. No rendering or input here.
 * Units keep insertion order, so iteration is deterministic.
 */
public final class Battlefield {
    private final Grid grid;
    private final Set<Cell> obstacles;
    private final Map<UnitId, Cell> positions = new LinkedHashMap<>();

    public Battlefield(Grid grid, Set<Cell> obstacles) {
        this.grid = Objects.requireNonNull(grid, "grid");
        for (var obstacle : obstacles) {
            if (!grid.contains(obstacle)) {
                throw new IllegalArgumentException("Obstacle outside grid: " + obstacle);
            }
        }
        this.obstacles = Set.copyOf(obstacles);
    }

    public void place(UnitId id, Cell cell) {
        Objects.requireNonNull(id, "id");
        if (positions.containsKey(id)) {
            throw new IllegalArgumentException("Unit already placed: " + id);
        }
        if (!isFree(cell)) {
            throw new IllegalArgumentException("Cell is not free: " + cell);
        }
        positions.put(id, cell);
    }

    /**
     * Moves a unit by exactly one orthogonal step onto a free cell.
     */
    public MoveResult move(UnitId id, Cell target) {
        var from = positions.get(id);
        if (from == null) return new MoveResult.Rejected(Reason.UNKNOWN_UNIT);
        if (!grid.contains(target)) return new MoveResult.Rejected(Reason.OUT_OF_GRID);
        if (from.distanceTo(target) != 1) return new MoveResult.Rejected(Reason.NOT_ADJACENT);
        if (obstacles.contains(target)) return new MoveResult.Rejected(Reason.OBSTACLE);
        if (unitAt(target).isPresent()) return new MoveResult.Rejected(Reason.OCCUPIED);
        positions.put(id, target);
        return new MoveResult.Moved(from, target);
    }

    public boolean isFree(Cell cell) {
        return grid.contains(cell) && !obstacles.contains(cell) && unitAt(cell).isEmpty();
    }

    public boolean isObstacle(Cell cell) {
        return obstacles.contains(cell);
    }

    public Optional<Cell> positionOf(UnitId id) {
        return Optional.ofNullable(positions.get(id));
    }

    public Optional<UnitId> unitAt(Cell cell) {
        return positions.entrySet().stream()
                .filter(entry -> entry.getValue().equals(cell))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    public Map<UnitId, Cell> units() {
        return Collections.unmodifiableMap(positions);
    }
}
