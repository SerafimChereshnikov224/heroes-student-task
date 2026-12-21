package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static java.lang.Integer.compare;
import static java.util.Collections.reverse;
import static java.util.List.of;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        var blocked = new boolean[WIDTH][HEIGHT];
        for (var unit : existingUnitList) {
            if (unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        var start = new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        var direct = directPath(start, targetUnit, blocked);
        if (!direct.isEmpty()) {
            return direct;
        }

        var previous = new Edge[WIDTH][HEIGHT];
        var queue = new ArrayDeque<Edge>();
        queue.add(start);
        blocked[start.getX()][start.getY()] = true;

        while (!queue.isEmpty()) {
            var current = queue.remove();
            if (current.getX() == targetUnit.getxCoordinate() && current.getY() == targetUnit.getyCoordinate()) {
                return restorePath(previous, current);
            }
            for (var direction : DIRECTIONS) {
                var x = current.getX() + direction[0];
                var y = current.getY() + direction[1];
                if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || blocked[x][y]) {
                    continue;
                }
                blocked[x][y] = true;
                previous[x][y] = current;
                queue.add(new Edge(x, y));
            }
        }
        return of();
    }

    private List<Edge> directPath(Edge start, Unit target, boolean[][] blocked) {
        var path = new ArrayList<Edge>();
        path.add(start);
        var x = start.getX();
        var y = start.getY();
        var endX = target.getxCoordinate();
        var endY = target.getyCoordinate();
        while (x != endX || y != endY) {
            x += compare(endX, x);
            y += compare(endY, y);
            if (blocked[x][y]) {
                return of();
            }
            path.add(new Edge(x, y));
        }
        return path;
    }

    private List<Edge> restorePath(Edge[][] previous, Edge end) {
        var path = new ArrayList<Edge>();
        while (end != null) {
            path.add(end);
            end = previous[end.getX()][end.getY()];
        }
        reverse(path);
        return path;
    }
}
