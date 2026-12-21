package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static java.lang.Math.min;
import static java.util.Comparator.comparingDouble;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int COLUMNS = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        var types = new ArrayList<>(unitList);
        types.removeIf(u -> u.getCost() <= 0 || u.getCost() > maxPoints);
        types.sort(comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                .thenComparingDouble(u -> (double) u.getHealth() / u.getCost()).reversed());

        var units = new ArrayList<Unit>();
        var usedTypes = new HashSet<String>();
        var points = 0;
        for (var type : types) {
            if (!usedTypes.add(type.getUnitType())) {
                continue;
            }
            var count = min(LIMIT, (maxPoints - points) / type.getCost());
            for (var i = 1; i <= count && units.size() < COLUMNS * HEIGHT; i++) {
                var x = COLUMNS - 1 - units.size() / HEIGHT;
                var y = units.size() % HEIGHT;
                units.add(new Unit(type.getUnitType() + " " + i, type.getUnitType(),
                        type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                        type.getAttackBonuses(), type.getDefenceBonuses(), x, y));
                points += type.getCost();
            }
        }
        var army = new Army(units);
        army.setPoints(points);
        return army;
    }
}
