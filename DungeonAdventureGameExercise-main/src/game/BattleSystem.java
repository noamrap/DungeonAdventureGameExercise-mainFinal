package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {

    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;

    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;

        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }

    // ============================================================
    // TODO: ניהול תור פעולות (Queue Management)
    // ============================================================

    /**
     * TODO: מימוש queueAction
     * מוסיף פעולה לתור הפעולות.
     * * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        if (battleEnded) {
            // תוקן: הוספת פרמטר ראשון "Queue Action"
            throw new InvalidActionException("Queue Action", "Battle has already ended.");
        }
        actionQueue.add(action);
    }

    /**
     * TODO: מימוש queuePlayerAction
     * יוצר ומוסיף פעולה של השחקן.
     * * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType)
            throws InvalidActionException {
        BattleAction action = new BattleAction(player, enemy, actionType);
        queueAction(action);
    }

    /**
     * TODO: מימוש queuePlayerItemAction
     * יוצר ומוסיף פעולה של שימוש בפריט.
     * * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        BattleAction action = new BattleAction(player, player, BattleAction.ActionType.USE_ITEM, itemName);
        queueAction(action);
    }

    /**
     * TODO: מימוש generateEnemyAction
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     * * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {
        double rand = Math.random();
        BattleAction.ActionType type;

        if (rand < 0.60) {
            type = BattleAction.ActionType.ATTACK;
        } else if (rand < 0.85) {
            type = BattleAction.ActionType.SPECIAL;
        } else {
            type = BattleAction.ActionType.DEFEND;
        }

        return new BattleAction(enemy, player, type);
    }

    /**
     * TODO: מימוש processNextAction
     * מבצע את הפעולה הבאה בתור.
     * * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        if (actionQueue.isEmpty()) {
            return null;
        }

        BattleAction action = actionQueue.poll();
        if (battleEnded) return null;

        String result = "";
        Character actor = action.getActor();
        Character target = action.getTarget();

        // Ensure actor is still alive before acting
        if (!actor.isAlive()) {
            return actor.getName() + " is defeated and cannot act.";
        }

        switch (action.getActionType()) {
            case ATTACK:
                int damage = executeAttack(actor, target);
                result = String.format("%s attacks %s for %d damage!", actor.getName(), target.getName(), damage);
                break;
            case SPECIAL:
                boolean success = executeSpecialAbility(actor, target);
                if (success) {
                    result = String.format("%s used special ability on %s!", actor.getName(), target.getName());
                } else {
                    result = String.format("%s failed to use special ability (not enough mana/rage).", actor.getName());
                }
                break;
            case USE_ITEM:
                try {
                    boolean used = executeUseItem(actor, action.getItemName());
                    if (used) {
                        result = String.format("%s used item: %s.", actor.getName(), action.getItemName());
                    } else {
                        result = String.format("%s could not use item: %s.", actor.getName(), action.getItemName());
                    }
                } catch (ItemNotFoundException e) {
                    result = String.format("%s tried to use missing item: %s.", actor.getName(), action.getItemName());
                }
                break;
            case DEFEND:
                executeDefend(actor);
                result = String.format("%s is defending.", actor.getName());
                break;
            case FLEE:
                boolean fled = executeFlee(actor);
                if (fled) {
                    result = String.format("%s fled from battle!", actor.getName());
                    battleEnded = true;
                    // Usually we might set winner to null or handle differently, but let's just end it.
                } else {
                    result = String.format("%s failed to flee.", actor.getName());
                }
                break;
        }

        logMessage(result);
        checkBattleEnd();

        return result;
    }

    /**
     * TODO: מימוש processAllActions
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     * * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> results = new ArrayList<>();

        while (!actionQueue.isEmpty() && !battleEnded) {
            String result = processNextAction();
            if (result != null) {
                results.add(result);
            }
        }
        return results;
    }

    // ============================================================
    // TODO: ביצוע פעולות (Action Execution)
    // ============================================================

    /**
     * TODO: מימוש executeAttack
     * מבצע התקפה רגילה.
     * * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        int damage = attacker.calculateAttackDamage();
        defender.takeDamage(damage);
        return damage;
    }

    /**
     * TODO: מימוש executeSpecialAbility
     * מבצע יכולת מיוחדת.
     * * @param actor המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        return actor.useSpecialAbility(target);
    }

    /**
     * TODO: מימוש executeUseItem
     * משתמש בפריט.
     * * @param actor המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName)
            throws ItemNotFoundException {
        Item item = actor.removeItem(itemName); // Remove to use

        if (item instanceof Potion) {
            boolean used = ((Potion) item).use(actor);
            if (used) {
                actor.pushRecentlyUsed(item); // Add to recently used stack
                return true;
            } else {
                // If failed to use (e.g. full health), return item to inventory
                try {
                    actor.addItem(item);
                } catch (Exception e) {
                    // Inventory full? Drop it I guess or log error.
                }
                return false;
            }
        }

        // If not a potion/usable, put it back
        try {
            actor.addItem(item);
        } catch (Exception e) { }

        return false;
    }

    /**
     * TODO: מימוש executeDefend
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     * * @param defender המגן
     */
    private void executeDefend(Character defender) {
        logMessage(defender.getName() + " braces for impact!");
    }

    /**
     * TODO: מימוש executeFlee
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     * * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        Character opponent = (fleeing == player) ? enemy : player;

        double chance = 0.30 + (fleeing.getLevel() - opponent.getLevel()) * 0.05;
        // Clamp chance
        if (chance < 0) chance = 0;
        if (chance > 1) chance = 1;

        return Math.random() < chance;
    }

    // ============================================================
    // TODO: בדיקת סיום קרב
    // ============================================================

    /**
     * TODO: מימוש checkBattleEnd
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        if (!player.isAlive()) {
            battleEnded = true;
            winner = enemy;
            logMessage("Player has been defeated!");
        } else if (!enemy.isAlive()) {
            battleEnded = true;
            winner = player;
            logMessage("Enemy has been defeated!");
        }
    }

    // ============================================================
    // TODO: מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================

    /**
     * TODO: מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        actions.sort(new Comparator<BattleAction>() {
            @Override
            public int compare(BattleAction a1, BattleAction a2) {
                // Descending order (higher priority first)
                return Integer.compare(a2.getPriority(), a1.getPriority());
            }
        });
    }

    /**
     * TODO: מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     * * @param actions רשימת הפעולות
     * @param filter הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(
            ArrayList<BattleAction> actions, ActionFilter filter) {
        ArrayList<BattleAction> filtered = new ArrayList<>();
        for (BattleAction action : actions) {
            if (filter.test(action)) {
                filtered.add(action);
            }
        }
        return filtered;
    }

    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }

    // ============================================================
    // Utility Methods
    // ============================================================

    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }

    // Getters
    public Character getPlayer() {
        return player;
    }

    public Character getEnemy() {
        return enemy;
    }

    public boolean isBattleEnded() {
        return battleEnded;
    }

    public Character getWinner() {
        return winner;
    }

    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }

    public int getQueueSize() {
        return actionQueue.size();
    }

    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}