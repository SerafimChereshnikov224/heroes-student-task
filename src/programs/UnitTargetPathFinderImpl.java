package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        Edge start = new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(start);
        blocked[start.getX()][start.getY()] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            if (current.getX() == targetUnit.getxCoordinate() && current.getY() == targetUnit.getyCoordinate()) {
                return restorePath(previous, current);
            }
            // Занятые и уже добавленные в очередь клетки пропускаем.
            for (int[] direction : DIRECTIONS) {
                int x = current.getX() + direction[0];
                int y = current.getY() + direction[1];
                if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || blocked[x][y]) {
                    continue;
                }
                blocked[x][y] = true;
                previous[x][y] = current;
                queue.add(new Edge(x, y));
            }
        }
        return List.of();
    }

    private List<Edge> restorePath(Edge[][] previous, Edge end) {
        List<Edge> path = new ArrayList<>();
        while (end != null) {
            path.add(end);
            end = previous[end.getX()][end.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}
