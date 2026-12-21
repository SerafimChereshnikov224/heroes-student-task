package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        boolean[][] occupied = new boolean[27][21];
        List<Unit> alive = new ArrayList<>();
        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) {
                    occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                    alive.add(unit);
                }
            }
        }

        // Для левой армии противник справа, для правой — слева.
        int direction = isLeftArmyTarget ? 1 : -1;
        alive.removeIf(unit -> {
            int x = unit.getxCoordinate() + direction;
            return x >= 0 && x < occupied.length && occupied[x][unit.getyCoordinate()];
        });
        return alive;
    }
}
