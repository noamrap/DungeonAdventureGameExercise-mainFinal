package utils;

import model.characters.Character;
import model.items.Item;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * מחלקת עזר עם פונקציות שימושיות למשחק.
 * כאן נתרגל שימוש במחלקות אנונימיות ו-Comparator.
 */
public class GameUtils {

    // ============================================================
    // TODO: מיון פריטים (שימוש במחלקות אנונימיות)
    // ============================================================

    /**
     * TODO: מימוש sortItemsByPrice
     * ממיין רשימת פריטים לפי מחיר (מהזול ליקר).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * * @param items רשימת הפריטים למיון
     */
    public static void sortItemsByPrice(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item i1, Item i2) {
                return i1.getBuyPrice() - i2.getBuyPrice();
            }
        });
    }

    /**
     * TODO: מימוש sortItemsByPriceDescending
     * ממיין רשימת פריטים לפי מחיר (מהיקר לזול).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * * @param items רשימת הפריטים למיון
     */
    public static void sortItemsByPriceDescending(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item i1, Item i2) {
                return i2.getBuyPrice() - i1.getBuyPrice();
            }
        });
    }

    /**
     * TODO: מימוש sortItemsByRarity
     * ממיין רשימת פריטים לפי נדירות (מהנפוץ לנדיר ביותר).
     * סדר הנדירות: COMMON < UNCOMMON < RARE < EPIC < LEGENDARY
     * השתמש ב-ordinal() של ה-enum!
     * * @param items רשימת הפריטים למיון
     */
    public static void sortItemsByRarity(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item i1, Item i2) {
                return i1.getRarity().ordinal() - i2.getRarity().ordinal();
            }
        });
    }

    /**
     * TODO: מימוש sortItemsByName
     * ממיין רשימת פריטים לפי שם (אלפביתי).
     * * @param items רשימת הפריטים למיון
     */
    public static void sortItemsByName(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item i1, Item i2) {
                return i1.getName().compareTo(i2.getName());
            }
        });
    }

    /**
     * TODO: מימוש sortItemsByWeight
     * ממיין רשימת פריטים לפי משקל (מהקל לכבד).
     * * @param items רשימת הפריטים למיון
     */
    public static void sortItemsByWeight(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item i1, Item i2) {
                return i1.getWeight() - i2.getWeight();
            }
        });
    }

    // ============================================================
    // TODO: מיון דמויות
    // ============================================================

    /**
     * TODO: מימוש sortCharactersByHealth
     * ממיין רשימת דמויות לפי בריאות נוכחית (מהנמוך לגבוה).
     * * @param characters רשימת הדמויות למיון
     */
    public static void sortCharactersByHealth(ArrayList<Character> characters) {
        characters.sort(new Comparator<Character>() {
            @Override
            public int compare(Character c1, Character c2) {
                return c1.getCurrentHealth() - c2.getCurrentHealth();
            }
        });
    }

    /**
     * TODO: מימוש sortCharactersByLevel
     * ממיין רשימת דמויות לפי רמה (מהגבוה לנמוך).
     * * @param characters רשימת הדמויות למיון
     */
    public static void sortCharactersByLevel(ArrayList<Character> characters) {
        characters.sort(new Comparator<Character>() {
            @Override
            public int compare(Character c1, Character c2) {
                return c2.getLevel() - c1.getLevel();
            }
        });
    }

    // ============================================================
    // TODO: סינון (Filtering)
    // ============================================================

    /**
     * ממשק פונקציונלי לסינון פריטים.
     */
    public interface ItemFilter {
        boolean accept(Item item);
    }

    /**
     * TODO: מימוש filterItems
     * מסנן רשימת פריטים לפי תנאי מסוים.
     * * @param items רשימת הפריטים
     * @param filter הפילטר
     * @return רשימה חדשה עם הפריטים שעברו את הסינון
     */
    public static ArrayList<Item> filterItems(ArrayList<Item> items, ItemFilter filter) {
        ArrayList<Item> result = new ArrayList<>();
        for (Item item : items) {
            if (filter.accept(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * TODO: מימוש filterAffordableItems
     * מסנן פריטים שהשחקן יכול לקנות.
     * השתמש ב-filterItems עם מחלקה אנונימית!
     * * @param items רשימת הפריטים
     * @param playerGold כמות הזהב של השחקן
     * @return רשימת פריטים שניתן לקנות
     */
    public static ArrayList<Item> filterAffordableItems(ArrayList<Item> items, int playerGold) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                return item.getBuyPrice() <= playerGold;
            }
        });
    }

    /**
     * TODO: מימוש filterByRarity
     * מסנן פריטים לפי נדירות מינימלית.
     * * @param items רשימת הפריטים
     * @param minRarity הנדירות המינימלית
     * @return רשימת פריטים בנדירות המבוקשת או יותר
     */
    public static ArrayList<Item> filterByRarity(ArrayList<Item> items,
                                                 Item.ItemRarity minRarity) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                return item.getRarity().ordinal() >= minRarity.ordinal();
            }
        });
    }

    /**
     * TODO: מימוש filterLightItems
     * מסנן פריטים קלים (עד משקל מסוים).
     * * @param items רשימת הפריטים
     * @param maxWeight המשקל המקסימלי
     * @return רשימת פריטים קלים
     */
    public static ArrayList<Item> filterLightItems(ArrayList<Item> items, int maxWeight) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                return item.getWeight() <= maxWeight;
            }
        });
    }

    // ============================================================
    // TODO: פונקציות עזר נוספות
    // ============================================================

    /**
     * TODO: מימוש findBestItem
     * מוצא את הפריט ה"טוב ביותר" לפי קריטריון מסוים.
     * * @param items רשימת הפריטים
     * @param comparator הקריטריון להשוואה
     * @return הפריט הטוב ביותר, או null אם הרשימה ריקה
     */
    public static Item findBestItem(ArrayList<Item> items, Comparator<Item> comparator) {
        if (items == null || items.isEmpty()) {
            return null;
        }

        Item bestItem = items.get(0);
        for (int i = 1; i < items.size(); i++) {
            Item current = items.get(i);
            if (comparator.compare(current, bestItem) > 0) {
                bestItem = current;
            }
        }
        return bestItem;
    }

    /**
     * TODO: מימוש calculateTotalWeight
     * מחשב את המשקל הכולל של כל הפריטים ברשימה.
     * * @param items רשימת הפריטים
     * @return המשקל הכולל
     */
    public static int calculateTotalWeight(ArrayList<Item> items) {
        int totalWeight = 0;
        for (Item item : items) {
            totalWeight += item.getWeight();
        }
        return totalWeight;
    }

    /**
     * TODO: מימוש calculateTotalValue
     * מחשב את הערך הכולל של כל הפריטים (לפי מחיר מכירה).
     * * @param items רשימת הפריטים
     * @return הערך הכולל
     */
    public static int calculateTotalValue(ArrayList<Item> items) {
        int totalValue = 0;
        for (Item item : items) {
            totalValue += item.getSellPrice();
        }
        return totalValue;
    }
}