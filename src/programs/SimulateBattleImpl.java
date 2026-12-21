package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Iterator;

import static java.util.Comparator.comparingInt;

public class SimulateBattleImpl implements SimulateBattle {

    @SuppressWarnings("unused")
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        var player = new ArrayList<>(playerArmy.getUnits());
        var computer = new ArrayList<>(computerArmy.getUnits());
        var strongestFirst = comparingInt(Unit::getBaseAttack).reversed();

        while (true) {
            player.removeIf(u -> !u.isAlive());
            computer.removeIf(u -> !u.isAlive());
            if (player.isEmpty() || computer.isEmpty()) {
                return;
            }
            player.sort(strongestFirst);
            computer.sort(strongestFirst);
            var playerAlive = player.size();
            var computerAlive = computer.size();
            var playerTurns = player.iterator();
            var computerTurns = computer.iterator();
            var hit = false;

            while (playerTurns.hasNext() || computerTurns.hasNext()) {
                var target = takeTurn(playerTurns);
                if (target != null) {
                    hit = true;
                    if (!target.isAlive() && --computerAlive == 0) {
                        return;
                    }
                }
                target = takeTurn(computerTurns);
                if (target != null) {
                    hit = true;
                    if (!target.isAlive() && --playerAlive == 0) {
                        return;
                    }
                }
            }
            if (!hit) {
                return;
            }
        }
    }

    private Unit takeTurn(Iterator<Unit> turns) throws InterruptedException {
        while (turns.hasNext()) {
            var unit = turns.next();
            if (!unit.isAlive()) {
                continue;
            }
            var target = unit.getProgram().attack();
            if (target != null && printBattleLog != null) {
                printBattleLog.printBattleLog(unit, target);
            }
            return target;
        }
        return null;
    }
}
