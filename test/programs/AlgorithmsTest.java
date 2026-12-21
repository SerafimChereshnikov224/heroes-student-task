package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.*;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class AlgorithmsTest {
    private final GeneratePreset generator = new GeneratePresetImpl();
    private final SuitableForAttackUnitsFinder finder = new SuitableForAttackUnitsFinderImpl();
    private final UnitTargetPathFinder paths = new UnitTargetPathFinderImpl();
    private final SimulateBattleImpl battle = new SimulateBattleImpl();

    private Unit type(String name, int hp, int attack, int cost) {
        return new Unit(name, name, hp, attack, cost, "Close combat", Map.of(), Map.of(), 0, 0);
    }

    private Unit at(int x, int y) {
        Unit unit = type("Knight", 10, 5, 50);
        unit.setxCoordinate(x);
        unit.setyCoordinate(y);
        return unit;
    }

    @Test
    void prioritizesAttackThenHealthPerPoint() {
        Unit a = type("A", 100, 1, 10);
        Unit b = type("B", 20, 4, 20);
        Unit c = type("C", 15, 2, 10);
        Army army = generator.generate(List.of(a, b, c), 20);
        assertEquals("C 1", army.getUnits().get(0).getName());
    }

    @Test
    void respectsBudgetLimitsAndPositions() {
        Unit knight = type("Knight", 20, 5, 50);
        Army army = generator.generate(List.of(knight, knight, type("Archer", 5, 2, 20),
                type("Pikeman", 10, 4, 30), type("Swordsman", 15, 3, 40)), 1500);
        assertEquals(1500, army.getPoints());
        assertEquals(43, army.getUnits().size());
        assertEquals(1500, army.getUnits().stream().mapToInt(Unit::getCost).sum());
        Set<String> names = new HashSet<>();
        Set<Integer> cells = new HashSet<>();
        Map<String, Integer> counts = new HashMap<>();
        for (Unit u : army.getUnits()) {
            assertTrue(names.add(u.getName()));
            assertTrue(counts.merge(u.getUnitType(), 1, Integer::sum) <= 11);
            assertTrue(u.getxCoordinate() >= 0 && u.getxCoordinate() < 3);
            assertTrue(u.getyCoordinate() >= 0 && u.getyCoordinate() < 21);
            assertTrue(cells.add(u.getxCoordinate() * 21 + u.getyCoordinate()));
        }
    }

    @Test
    void handlesEmptyAndUnaffordableTypes() {
        assertTrue(generator.generate(List.of(), 1500).getUnits().isEmpty());
        assertTrue(generator.generate(List.of(at(0, 0)), 49).getUnits().isEmpty());
    }

    @Test
    void leftArmyIsShieldedFromRight() {
        Unit back = at(0, 7), front = at(1, 7), other = at(0, 8);
        var rows = List.of(List.of(back, other), List.of(front));
        assertEquals(List.of(other, front), finder.getSuitableUnits(rows, true));
        front.setAlive(false);
        assertEquals(List.of(back, other), finder.getSuitableUnits(rows, true));
    }

    @Test
    void rightArmyIsShieldedFromLeft() {
        Unit front = at(24, 3), back = at(25, 3);
        assertEquals(List.of(front), finder.getSuitableUnits(List.of(List.of(back), List.of(front)), false));
        assertTrue(finder.getSuitableUnits(List.of(), false).isEmpty());
    }

    @Test
    void diagonalPathIncludesBothEnds() {
        Unit a = at(0, 0), b = at(26, 20);
        List<Edge> path = paths.getTargetPath(a, b, List.of(a, b));
        assertEquals(27, path.size());
        assertEquals(0, path.get(0).getY());
        assertEquals(20, path.get(26).getY());
        for (int i = 1; i < path.size(); i++) {
            assertEquals(i, path.get(i).getX());
            assertTrue(Math.abs(path.get(i).getY() - path.get(i - 1).getY()) <= 1);
        }
        assertEquals(1, paths.getTargetPath(a, a, List.of(a)).size());
    }

    @Test
    void trappedUnitAndGapInWall() {
        Unit a = at(0, 0), b = at(2, 0), gap = at(1, 1);
        var wall = List.of(at(1, 0), gap, at(0, 1));
        assertTrue(paths.getTargetPath(a, b, wall).isEmpty());
        gap.setAlive(false);
        var path = paths.getTargetPath(a, b, wall);
        assertEquals(3, path.size());
        assertEquals(1, path.get(1).getY());
    }

    private void aim(Unit actor, Unit target, List<Unit> turns) {
        actor.setProgram(new Program(actor, null, null, null) {
            public Unit attack() {
                turns.add(actor);
                if (target != null) {
                    target.setAlive(false);
                }
                return target;
            }
        });
    }

    @Test
    void skipsKilledUnitAndFinishesLongerQueue() throws Exception {
        Unit a = at(24, 0), b = at(25, 0), c = at(26, 0);
        Unit x = at(1, 0), y = at(2, 0);
        a.setBaseAttack(9);
        List<Unit> turns = new ArrayList<>();
        aim(a, x, turns);
        aim(y, null, turns);
        aim(b, null, turns);
        aim(c, y, turns);
        battle.simulate(new Army(List.of(b, c, a)), new Army(List.of(x, y)));
        assertEquals(List.of(a, y, b, c), turns);
    }

    @Test
    void emptyArmyAndNoTargets() throws Exception {
        Unit a = at(24, 0), b = at(0, 0);
        List<Unit> turns = new ArrayList<>();
        aim(a, null, turns);
        aim(b, null, turns);
        battle.simulate(new Army(), new Army(List.of(b)));
        assertTrue(turns.isEmpty());
        battle.simulate(new Army(List.of(a)), new Army(List.of(b)));
        assertEquals(List.of(a, b), turns);
    }

    @Test
    void realProgramsFightForTwoRoundsAndLogHits() throws Exception {
        Unit a = at(24, 10), b = at(2, 10);
        Army player = new Army(List.of(a)), computer = new Army(List.of(b));
        GameSpeedUtil speed = new GameSpeedUtil(0);
        a.setProgram(new UserKnightProgram(a, player, computer, speed, finder, paths));
        b.setProgram(new ComputerKnightProgram(b, computer, player, speed, finder, paths));
        List<Unit> log = new ArrayList<>();
        var field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (actor, target) -> log.add(actor));
        battle.simulate(player, computer);
        assertEquals(List.of(a, b, a), log);
        assertFalse(b.isAlive());
        assertEquals(5, a.getHealth());
    }
}
