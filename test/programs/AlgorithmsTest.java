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

import static java.lang.Math.abs;
import static java.util.Collections.emptyMap;
import static java.util.List.of;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(5)
class AlgorithmsTest {
    private final GeneratePreset generator = new GeneratePresetImpl();
    private final SuitableForAttackUnitsFinder finder = new SuitableForAttackUnitsFinderImpl();
    private final UnitTargetPathFinder paths = new UnitTargetPathFinderImpl();
    private final SimulateBattleImpl battle = new SimulateBattleImpl();

    private Unit type(String name, int hp, int attack, int cost) {
        return new Unit(name, name, hp, attack, cost, "Close combat", emptyMap(), emptyMap(), 0, 0);
    }

    private Unit at(int x, int y) {
        var unit = type("Knight", 10, 5, 50);
        unit.setxCoordinate(x);
        unit.setyCoordinate(y);
        return unit;
    }

    @Test
    void prioritizesAttackThenHealthPerPoint() {
        var a = type("A", 100, 1, 10);
        var b = type("B", 20, 4, 20);
        var c = type("C", 15, 2, 10);
        var army = generator.generate(of(a, b, c), 20);
        assertEquals("C 1", army.getUnits().get(0).getName());
    }

    @Test
    void respectsBudgetLimitsAndPositions() {
        var knight = type("Knight", 20, 5, 50);
        var army = generator.generate(of(knight, knight, type("Archer", 5, 2, 20),
                type("Pikeman", 10, 4, 30), type("Swordsman", 15, 3, 40)), 1500);
        assertEquals(1500, army.getPoints());
        assertEquals(43, army.getUnits().size());
        assertEquals(1500, army.getUnits().stream().mapToInt(Unit::getCost).sum());
        var names = new HashSet<String>();
        var cells = new HashSet<Integer>();
        var counts = new HashMap<String, Integer>();
        for (var u : army.getUnits()) {
            assertTrue(names.add(u.getName()));
            assertTrue(counts.merge(u.getUnitType(), 1, Integer::sum) <= 11);
            assertTrue(u.getxCoordinate() >= 0 && u.getxCoordinate() < 3);
            assertTrue(u.getyCoordinate() >= 0 && u.getyCoordinate() < 21);
            assertTrue(cells.add(u.getxCoordinate() * 21 + u.getyCoordinate()));
        }
    }

    @Test
    void handlesEmptyAndUnaffordableTypes() {
        assertTrue(generator.generate(of(), 1500).getUnits().isEmpty());
        assertTrue(generator.generate(of(at(0, 0)), 49).getUnits().isEmpty());
    }

    @Test
    void leftArmyIsShieldedFromRight() {
        var back = at(0, 7);
        var front = at(1, 7);
        var other = at(0, 8);
        var rows = of(of(back, other), of(front));
        assertEquals(of(other, front), finder.getSuitableUnits(rows, true));
        front.setAlive(false);
        assertEquals(of(back, other), finder.getSuitableUnits(rows, true));
    }

    @Test
    void rightArmyIsShieldedFromLeft() {
        var front = at(24, 3);
        var back = at(25, 3);
        assertEquals(of(front), finder.getSuitableUnits(of(of(back), of(front)), false));
        assertTrue(finder.getSuitableUnits(of(), false).isEmpty());
    }

    @Test
    void diagonalPathIncludesBothEnds() {
        var a = at(0, 0);
        var b = at(26, 20);
        var path = paths.getTargetPath(a, b, of(a, b));
        assertEquals(27, path.size());
        assertEquals(0, path.get(0).getY());
        assertEquals(20, path.get(26).getY());
        for (var i = 1; i < path.size(); i++) {
            assertEquals(i, path.get(i).getX());
            assertTrue(abs(path.get(i).getY() - path.get(i - 1).getY()) <= 1);
        }
        assertEquals(1, paths.getTargetPath(a, a, of(a)).size());
    }

    @Test
    void detoursAroundWallAndUsesGapWhenItOpens() {
        var start = at(6, 2);
        var end = at(2, 2);
        var middle = at(4, 2);
        var units = of(start, end, at(4, 0), at(4, 1), middle, at(4, 3), at(4, 4));

        var detour = paths.getTargetPath(start, end, units);
        assertEquals(7, detour.size());
        assertEquals(4, detour.get(3).getX());
        assertEquals(5, detour.get(3).getY());

        middle.setAlive(false);
        var direct = paths.getTargetPath(start, end, units);
        assertEquals(5, direct.size());
        for (var i = 0; i < direct.size(); i++) {
            assertEquals(6 - i, direct.get(i).getX());
            assertEquals(2, direct.get(i).getY());
        }
    }

    @Test
    void trappedUnitAndGapInWall() {
        var a = at(0, 0);
        var b = at(2, 0);
        var gap = at(1, 1);
        var wall = of(at(1, 0), gap, at(0, 1));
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
        var a = at(24, 0);
        var b = at(25, 0);
        var c = at(26, 0);
        var x = at(1, 0);
        var y = at(2, 0);
        a.setBaseAttack(9);
        var turns = new ArrayList<Unit>();
        aim(a, x, turns);
        aim(y, null, turns);
        aim(b, null, turns);
        aim(c, y, turns);
        battle.simulate(new Army(of(b, c, a)), new Army(of(x, y)));
        assertEquals(of(a, y, b, c), turns);
    }

    @Test
    void emptyArmyAndNoTargets() throws Exception {
        var a = at(24, 0);
        var b = at(0, 0);
        var turns = new ArrayList<Unit>();
        aim(a, null, turns);
        aim(b, null, turns);
        battle.simulate(new Army(), new Army(of(b)));
        assertTrue(turns.isEmpty());
        battle.simulate(new Army(of(a)), new Army(of(b)));
        assertEquals(of(a, b), turns);
    }

    @Test
    void realProgramsFightForTwoRoundsAndLogHits() throws Exception {
        var a = at(24, 10);
        var b = at(2, 10);
        var player = new Army(of(a));
        var computer = new Army(of(b));
        var speed = new GameSpeedUtil(0);
        a.setProgram(new UserKnightProgram(a, player, computer, speed, finder, paths));
        b.setProgram(new ComputerKnightProgram(b, computer, player, speed, finder, paths));
        var log = new ArrayList<Unit>();
        var field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (actor, target) -> log.add(actor));
        battle.simulate(player, computer);
        assertEquals(of(a, b, a), log);
        assertFalse(b.isAlive());
        assertEquals(5, a.getHealth());
    }
}
