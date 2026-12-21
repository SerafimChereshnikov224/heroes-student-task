package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int COLUMNS = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(u -> u.getCost() <= 0 || u.getCost() > maxPoints);
        types.sort(Comparator.comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                .thenComparingDouble(u -> (double) u.getHealth() / u.getCost()).reversed());

        List<Unit> units = new ArrayList<>();
        Set<String> usedTypes = new HashSet<>();
        int points = 0;
        for (Unit type : types) {
            if (!usedTypes.add(type.getUnitType())) {
                continue;
            }
            int count = Math.min(LIMIT, (maxPoints - points) / type.getCost());
            for (int i = 1; i <= count && units.size() < COLUMNS * HEIGHT; i++) {
                // Заполняем колонки от центра поля к левому краю.
                int x = COLUMNS - 1 - units.size() / HEIGHT;
                int y = units.size() % HEIGHT;
                units.add(new Unit(type.getUnitType() + " " + i, type.getUnitType(),
                        type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                        type.getAttackBonuses(), type.getDefenceBonuses(), x, y));
                points += type.getCost();
            }
        }
        Army army = new Army(units);
        army.setPoints(points);
        return army;
    }
}
