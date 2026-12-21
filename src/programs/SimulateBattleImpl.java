package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Iterator;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> player = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computer = new ArrayList<>(computerArmy.getUnits());
        Comparator<Unit> strongestFirst = Comparator.comparingInt(Unit::getBaseAttack).reversed();

        while (true) {
            player.removeIf(u -> !u.isAlive());
            computer.removeIf(u -> !u.isAlive());
            if (player.isEmpty() || computer.isEmpty()) {
                return;
            }
            player.sort(strongestFirst);
            computer.sort(strongestFirst);
            int playerAlive = player.size();
            int computerAlive = computer.size();
            Iterator<Unit> playerTurns = player.iterator();
            Iterator<Unit> computerTurns = computer.iterator();
            boolean hit = false;

            while (playerTurns.hasNext() || computerTurns.hasNext()) {
                Unit target = takeTurn(playerTurns);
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
            Unit unit = turns.next();
            if (!unit.isAlive()) {
                continue;
            }
            Unit target = unit.getProgram().attack();
            if (target != null && printBattleLog != null) {
                printBattleLog.printBattleLog(unit, target);
            }
            return target;
        }
        return null;
    }
}
