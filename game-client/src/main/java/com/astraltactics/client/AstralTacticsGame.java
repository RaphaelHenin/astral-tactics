package com.astraltactics.client;

import com.astraltactics.client.input.GridSelection;
import com.astraltactics.client.rendering.IsometricProjection;
import com.astraltactics.core.combat.Battlefield;
import com.astraltactics.core.combat.MoveResult;
import com.astraltactics.core.entity.UnitId;
import com.astraltactics.core.grid.Cell;
import com.astraltactics.core.grid.Grid;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.Set;

public final class AstralTacticsGame extends ApplicationAdapter {
    private static final UnitId PLAYER = new UnitId(1);
    private static final UnitId DUMMY = new UnitId(2);
    private final Grid grid = new Grid(10, 10);
    private final Battlefield battlefield = newBattlefield(grid);
    private final IsometricProjection projection = new IsometricProjection(96, 48);
    private final GridSelection selection = new GridSelection();
    private final Vector2 pointer = new Vector2();
    private final Color normal = new Color(0.16f, 0.23f, 0.30f, 1);
    private final Color hovered = new Color(0.25f, 0.65f, 0.75f, 1);
    private final Color selected = new Color(0.95f, 0.65f, 0.20f, 1);
    private final Color obstacle = new Color(0.30f, 0.27f, 0.27f, 1);
    private final Color playerColor = new Color(0.40f, 0.85f, 0.50f, 1);
    private final Color dummyColor = new Color(0.85f, 0.30f, 0.30f, 1);
    private ShapeRenderer shapes;
    private FitViewport viewport;
    private String lastTitle = "";
    private String lastAction = "aucune";

    private static String label(Cell cell) {
        return "(" + cell.column() + ", " + cell.row() + ")";
    }

    private static Battlefield newBattlefield(Grid grid) {
        var battlefield = new Battlefield(grid, Set.of(new Cell(5, 4)));
        battlefield.place(PLAYER, new Cell(4, 4));
        battlefield.place(DUMMY, new Cell(4, 5));
        return battlefield;
    }

    private void movePlayerTo(Cell target) {
        lastAction = switch (battlefield.move(PLAYER, target)) {
            case MoveResult.Moved moved -> "déplacé en " + label(moved.to());
            case MoveResult.Rejected rejected -> "refusé (" + rejected.reason() + ")";
        };
    }

    @Override
    public void create() {
        shapes = new ShapeRenderer();
        var camera = new OrthographicCamera();
        viewport = new FitViewport(1200, 800, camera);
        camera.position.set(0, -216, 0);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int pointerIndex, int button) {
                if (button != Input.Buttons.LEFT) selection.clearHover();
                updateHover(x, y);
                selection.selectHovered();
                selection.selected().ifPresent(AstralTacticsGame.this::movePlayerTo);
                return true;
            }
        });
    }

    private void updateHover(int x, int y) {
        int bottomY = Gdx.graphics.getHeight() - 1 - y;
        if (x < viewport.getScreenX() || x >= viewport.getScreenX() + viewport.getScreenWidth()
                || bottomY < viewport.getScreenY()
                || bottomY >= viewport.getScreenY() + viewport.getScreenHeight()) {
            selection.clearHover();
            return;
        }
        viewport.unproject(pointer.set(x, y));
        projection.cellAt(pointer.x, pointer.y, grid).ifPresentOrElse(selection::hover, selection::clearHover);
    }

    @Override
    public void render() {
        updateHover(Gdx.input.getX(), Gdx.input.getY());
        ScreenUtils.clear(0.055f, 0.075f, 0.11f, 1);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int row = 0; row < grid.rows(); row++) {
            for (int column = 0; column < grid.columns(); column++) {
                var cell = new Cell(column, row);
                shapes.setColor(selection.selected().filter(cell::equals).isPresent() ? selected
                        : selection.hovered().filter(cell::equals).isPresent() ? hovered
                        : battlefield.isObstacle(cell) ? obstacle : normal);
                diamond(cell, true);
            }
        }
        shapes.end();
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.40f, 0.48f, 0.57f, 1);
        for (int row = 0; row < grid.rows(); row++) {
            for (int column = 0; column < grid.columns(); column++) diamond(new Cell(column, row), false);
        }
        shapes.end();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        battlefield.units().forEach((id, cell) -> unit(cell, id.equals(PLAYER) ? playerColor : dummyColor));
        shapes.end();
        String title = "Astral Tactics | Survol : " + selection.hovered().map(AstralTacticsGame::label).orElse("aucune")
                + " | Selection : " + selection.selected().map(AstralTacticsGame::label).orElse("aucune")
                + " | Action : " + lastAction;
        if (!title.equals(lastTitle)) {
            Gdx.graphics.setTitle(title);
            lastTitle = title;
        }
    }

    private void unit(Cell cell, Color color) {
        var center = projection.center(cell);
        shapes.setColor(color);
        shapes.ellipse((float) center.x() - 18, (float) center.y() - 9, 36, 24);
    }

    private void diamond(Cell cell, boolean filled) {
        var center = projection.center(cell);
        float x = (float) center.x(), y = (float) center.y();
        float w = (float) projection.tileWidth() / 2, h = (float) projection.tileHeight() / 2;
        if (filled) {
            shapes.triangle(x - w, y, x, y + h, x + w, y);
            shapes.triangle(x - w, y, x + w, y, x, y - h);
        } else {
            shapes.line(x - w, y, x, y + h);
            shapes.line(x, y + h, x + w, y);
            shapes.line(x + w, y, x, y - h);
            shapes.line(x, y - h, x - w, y);
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width > 0 && height > 0) viewport.update(width, height, false);
    }

    @Override
    public void dispose() {
        Gdx.input.setInputProcessor(null);
        shapes.dispose();
    }
}
