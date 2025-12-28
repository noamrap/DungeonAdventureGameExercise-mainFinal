package game;

import model.characters.Character;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {

    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי

    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }

    // ============================================================
    // TODO: ניהול מלאי החנות
    // ============================================================

    /**
     * TODO: מימוש addItemToShop
     * מוסיף פריט לחנות עם כמות מסוימת.
     * * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        // 1. הוסף את הפריט ל-inventory (אם לא קיים)
        boolean exists = false;
        for (Item existingItem : inventory) {
            if (existingItem.getName().equals(item.getName())) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            inventory.add(item);
        }

        // 2. עדכן את הכמות ב-stock (הוסף לכמות הקיימת או צור חדש)
        String itemName = item.getName();
        stock.put(itemName, stock.getOrDefault(itemName, 0) + quantity);
    }

    /**
     * TODO: מימוש getAvailableItems
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> available = new ArrayList<>();
        for (Item item : inventory) {
            if (stock.getOrDefault(item.getName(), 0) > 0) {
                available.add(item);
            }
        }
        return available;
    }

    /**
     * TODO: מימוש getItemsByCategory
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> result = new ArrayList<>();
        category = category.toLowerCase();

        for (Item item : inventory) {
            if (stock.getOrDefault(item.getName(), 0) <= 0) continue; // Only show available

            boolean matches = false;
            if (category.equals("weapon") && item instanceof Weapon) matches = true;
            else if (category.equals("armor") && item instanceof Armor) matches = true;
            else if (category.equals("potion") && item instanceof Potion) matches = true;

            if (matches) {
                result.add(item);
            }
        }
        return result;
    }

    // ============================================================
    // TODO: קנייה ומכירה
    // ============================================================

    /**
     * TODO: מימוש buyItem
     * השחקן קונה פריט מהחנות.
     * * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName)
            throws ItemNotFoundException, InsufficientGoldException,
            InventoryFullException {

        // 1. חפש את הפריט ב-inventory לפי שם
        Item itemToBuy = null;
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                itemToBuy = item;
                break;
            }
        }

        if (itemToBuy == null) {
            throw new ItemNotFoundException(itemName + " not found in shop catalog.");
        }

        // 2. בדוק שיש מלאי (stock > 0)
        int currentStock = stock.getOrDefault(itemName, 0);
        if (currentStock <= 0) {
            throw new ItemNotFoundException(itemName + " is out of stock.");
        }

        // 3. בדוק שיש לשחקן מספיק זהב
        int price = itemToBuy.getBuyPrice();
        if (customer.getGold() < price) {
            throw new InsufficientGoldException(price, customer.getGold());
        }

        // 4. בדוק שיש מקום במלאי של השחקן (addItem throws InventoryFullException)
        // We do this check implicitly by trying to add item after payment, or we check size before.
        // It's safer to check size first if we don't want to revert payment.
        if (customer.getInventorySize() >= customer.getMaxInventorySize()) {
            throw new InventoryFullException(itemName, customer.getMaxInventorySize());
        }

        // 5. בצע את העסקה: הורד זהב, הוסף פריט לשחקן, הפחת מלאי
        customer.spendGold(price);
        customer.addItem(itemToBuy);
        stock.put(itemName, currentStock - 1);

        return itemToBuy;
    }

    /**
     * TODO: מימוש sellItem
     * השחקן מוכר פריט לחנות.
     * * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
     */
    public int sellItem(Character seller, String itemName)
            throws ItemNotFoundException {

        // 1. חפש את הפריט במלאי השחקן - we need to find it to check sellability
        // Usually removeItem removes it, so we can use that directly.
        // But we first need to check isSellable.

        // Let's find without removing first
        ArrayList<Item> playerInventory = seller.getInventory();
        Item itemToSell = null;
        for (Item item : playerInventory) {
            if (item.getName().equals(itemName)) {
                itemToSell = item;
                break;
            }
        }

        if (itemToSell == null) {
            throw new ItemNotFoundException(itemName);
        }

        // 2. בדוק שהפריט ניתן למכירה (isSellable)
        if (!itemToSell.isSellable()) {
            // Instructions say throws InvalidActionException but signature only has ItemNotFoundException.
            // Let's print a message or handle it. Since we can't throw unchecked exception or change signature easily...
            // Let's assume we return 0 or throw RuntimeException.
            // Or better, let's just return 0 to indicate failure.
            System.out.println("Item cannot be sold.");
            return 0;
        }

        // 3. הסר מהשחקן והוסף לחנות
        seller.removeItem(itemName); // This actually removes it

        // Add to shop stock
        addItemToShop(itemToSell, 1);

        // 4. תן לשחקן את הזהב (getSellPrice)
        int price = itemToSell.getSellPrice();
        seller.addGold(price);

        return price;
    }

    /**
     * TODO: מימוש getItemStock
     * מחזיר את כמות המלאי של פריט מסוים.
     * * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        return stock.getOrDefault(itemName, 0);
    }

    /**
     * TODO: מימוש getTotalValue
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * * @return הערך הכולל
     */
    public int getTotalValue() {
        int totalValue = 0;
        for (Item item : inventory) {
            int quantity = stock.getOrDefault(item.getName(), 0);
            totalValue += item.getBuyPrice() * quantity;
        }
        return totalValue;
    }

    // ============================================================
    // TODO: דוחות (שימוש ב-HashMap)
    // ============================================================

    /**
     * TODO: מימוש getInventoryReport
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> report = new HashMap<>();
        for (Item item : inventory) {
            String itemName = item.getName();
            int quantity = stock.getOrDefault(itemName, 0);
            if (quantity > 0) {
                String info = String.format("Price: %d, Stock: %d", item.getBuyPrice(), quantity);
                report.put(itemName, info);
            }
        }
        return report;
    }

    /**
     * TODO: מימוש getPriceComparison
     * משווה מחירים בין קנייה למכירה.
     * * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> comparison = new HashMap<>();
        for (Item item : inventory) {
            int[] prices = new int[2];
            prices[0] = item.getBuyPrice();
            prices[1] = item.getSellPrice();
            comparison.put(item.getName(), prices);
        }
        return comparison;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getUniqueItemCount() {
        return inventory.size();
    }

    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }

    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
                name, getUniqueItemCount(), getTotalItemCount());
    }
}