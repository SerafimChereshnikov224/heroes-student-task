package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        var occupied = new boolean[27][21];
        var alive = new ArrayList<Unit>();
        for (var row : unitsByRow) {
            for (var unit : row) {
                if (unit != null && unit.isAlive()) {
                    occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                    alive.add(unit);
                }
            }
        }

        var direction = isLeftArmyTarget ? 1 : -1;
        alive.removeIf(unit -> {
            var x = unit.getxCoordinate() + direction;
            return x >= 0 && x < occupied.length && occupied[x][unit.getyCoordinate()];
        });
        return alive;
    }
}
