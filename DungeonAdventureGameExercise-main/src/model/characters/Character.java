package model.characters;

import model.items.Weapon;
import model.items.Armor;
import model.items.Item;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Stack;

/**
 * מחלקה אבסטרקטית המייצגת דמות במשחק.
 * מממשת את ממשק Attackable.
 * כל סוגי הדמויות (Warrior, Mage, Archer) יורשים ממחלקה זו.
 */
public abstract class Character implements Attackable {

    // Basic stats
    protected String name;
    protected int level;
    protected int experience;
    protected int gold;

    // Health & Mana
    protected int currentHealth;
    protected int maxHealth;
    protected int currentMana;
    protected int maxMana;

    // Combat stats
    protected int baseStrength;
    protected int baseDefense;

    // Equipment - HashMap מ-slot לשריון
    protected HashMap<Armor.ArmorSlot, Armor> equippedArmor;
    protected Weapon equippedWeapon;

    // Inventory - ArrayList של פריטים + Stack לפריטים אחרונים שהשתמשנו בהם
    protected ArrayList<Item> inventory;
    protected Stack<Item> recentlyUsedItems;
    protected final int maxInventorySize;

    // Constants
    protected static final int EXPERIENCE_PER_LEVEL = 100;
    protected static final int DEFAULT_INVENTORY_SIZE = 20;

    public Character(String name, int maxHealth, int maxMana,
                     int baseStrength, int baseDefense) {
        this.name = name;
        this.level = 1;
        this.experience = 0;
        this.gold = 0;

        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.maxMana = maxMana;
        this.currentMana = maxMana;

        this.baseStrength = baseStrength;
        this.baseDefense = baseDefense;

        this.equippedArmor = new HashMap<>();
        this.equippedWeapon = null;

        this.inventory = new ArrayList<>();
        this.recentlyUsedItems = new Stack<>();
        this.maxInventorySize = DEFAULT_INVENTORY_SIZE;
    }

    // ============================================================
    // TODO: מימוש ממשק Attackable
    // ============================================================

    /**
     * TODO: מימוש takeDamage
     * מקבל נזק והופך אותו לנזק בפועל אחרי הפחתת שריון.
     * - חשב את סך הפחתת הנזק מכל חלקי השריון המצוידים
     * - הפחת את הנזק המופחת מ-currentHealth
     * - currentHealth לא יכול לרדת מתחת ל-0
     */
    @Override
    public void takeDamage(int damage) {
        // Calculate total damage reduction from all armor pieces
        double totalReduction = 0;
        for (Armor armor : equippedArmor.values()) {
            totalReduction += armor.calculateDamageReduction();
        }

        // Cap reduction at 75% even if sum is higher (game balance rule)
        totalReduction = Math.min(totalReduction, 0.75);

        // Calculate final damage
        int finalDamage = (int) Math.ceil(damage * (1.0 - totalReduction));

        // Apply damage (defense reduces fixed amount too if implemented,
        // but here we rely on percentage reduction per instructions)
        currentHealth -= finalDamage;
        if (currentHealth < 0) {
            currentHealth = 0;
        }
    }

    /**
     * TODO: מימוש isAlive
     * @return true אם currentHealth > 0
     */
    @Override
    public boolean isAlive() {
        return currentHealth > 0;
    }

    @Override
    public int getCurrentHealth() {
        return currentHealth;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    // ============================================================
    // TODO: ניהול מלאי (Inventory Management)
    // ============================================================

    /**
     * TODO: מימוש addItem
     * מוסיף פריט למלאי.
     * * @param item הפריט להוספה
     * @throws InventoryFullException אם המלאי מלא
     */
    public void addItem(Item item) throws InventoryFullException {
        if (inventory.size() >= maxInventorySize) {
            throw new InventoryFullException(item.getName(), maxInventorySize);
        }
        inventory.add(item);
    }

    /**
     * TODO: מימוש removeItem
     * מסיר פריט מהמלאי לפי שם.
     * * @param itemName שם הפריט להסרה
     * @return הפריט שהוסר
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    public Item removeItem(String itemName) throws ItemNotFoundException {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getName().equals(itemName)) {
                return inventory.remove(i);
            }
        }
        throw new ItemNotFoundException(itemName);
    }

    /**
     * TODO: מימוש findItemsByType
     * מחזיר רשימה של כל הפריטים מסוג מסוים במלאי.
     * השתמש ב-instanceof לבדיקת הסוג.
     * * @param itemClass המחלקה לחיפוש (לדוגמה: Weapon.class)
     * @return רשימה של פריטים מהסוג המבוקש
     */
    public <T extends Item> ArrayList<T> findItemsByType(Class<T> itemClass) {
        ArrayList<T> result = new ArrayList<>();
        for (Item item : inventory) {
            if (itemClass.isInstance(item)) {
                result.add(itemClass.cast(item));
            }
        }
        return result;
    }

    /**
     * TODO: מימוש getItemsByRarity
     * מחזיר HashMap שממפה רמת נדירות לרשימת פריטים.
     * * @return HashMap של (ItemRarity -> ArrayList של Items)
     */
    public HashMap<Item.ItemRarity, ArrayList<Item>> getItemsByRarity() {
        HashMap<Item.ItemRarity, ArrayList<Item>> itemsByRarity = new HashMap<>();

        // Initialize lists for all rarities
        for (Item.ItemRarity rarity : Item.ItemRarity.values()) {
            itemsByRarity.put(rarity, new ArrayList<>());
        }

        // Populate lists
        for (Item item : inventory) {
            itemsByRarity.get(item.getRarity()).add(item);
        }

        return itemsByRarity;
    }

    // ============================================================
    // TODO: ציוד (Equipment)
    // ============================================================

    /**
     * TODO: מימוש equipWeapon
     * מציית נשק. אם כבר יש נשק מצויד, מחזיר אותו למלאי.
     * * @param weapon הנשק לציוד
     * @throws ItemNotFoundException אם הנשק לא נמצא במלאי
     * @throws InventoryFullException אם אי אפשר להחזיר את הנשק הישן למלאי
     */
    public void equipWeapon(Weapon weapon) throws ItemNotFoundException, InventoryFullException {
        // 1. Check if weapon is in inventory
        if (!inventory.contains(weapon)) {
            throw new ItemNotFoundException(weapon.getName());
        }

        // 2. If there's an equipped weapon, try to return it to inventory
        if (equippedWeapon != null) {
            // Need to remove the new weapon first to make space if inventory is full?
            // Or check if we can swap?
            // Let's assume strict size limit.
            // Temporarily remove new weapon to free up space (it's leaving inventory anyway)
            inventory.remove(weapon);

            // Add old weapon back
            try {
                addItem(equippedWeapon);
            } catch (InventoryFullException e) {
                // If failed, put the new weapon back and throw exception
                inventory.add(weapon);
                throw e;
            }
        } else {
            // Just remove the new weapon from inventory
            inventory.remove(weapon);
        }

        // 4. Equip new weapon
        equippedWeapon = weapon;
    }

    /**
     * TODO: מימוש equipArmor
     * מציית שריון. אם כבר יש שריון באותו slot, מחזיר אותו למלאי.
     * * @param armor השריון לציוד
     * @throws ItemNotFoundException אם השריון לא נמצא במלאי
     * @throws InventoryFullException אם אי אפשר להחזיר את השריון הישן למלאי
     */
    public void equipArmor(Armor armor) throws ItemNotFoundException, InventoryFullException {
        // 1. Check if armor is in inventory
        if (!inventory.contains(armor)) {
            throw new ItemNotFoundException(armor.getName());
        }

        Armor.ArmorSlot slot = armor.getSlot();
        Armor oldArmor = equippedArmor.get(slot);

        // 2. If there's armor in this slot, try to return it to inventory
        if (oldArmor != null) {
            inventory.remove(armor); // Remove new armor first

            try {
                addItem(oldArmor);
            } catch (InventoryFullException e) {
                inventory.add(armor); // Put new armor back
                throw e;
            }
        } else {
            inventory.remove(armor);
        }

        // 4. Equip new armor
        equippedArmor.put(slot, armor);
    }

    /**
     * TODO: מימוש getTotalDefense
     * מחשב את סך ההגנה מכל חלקי השריון.
     * * @return סך ההגנה
     */
    public int getTotalDefense() {
        int totalDefense = baseDefense;
        for (Armor armor : equippedArmor.values()) {
            totalDefense += armor.getDefense();
        }
        return totalDefense;
    }

    // ============================================================
    // TODO: ריפוי ומאנה
    // ============================================================

    /**
     * TODO: מימוש heal
     * מרפא את הדמות בכמות מסוימת.
     * currentHealth לא יכול לעלות מעל maxHealth.
     * * @param amount כמות הריפוי
     */
    public void heal(int amount) {
        currentHealth += amount;
        if (currentHealth > maxHealth) {
            currentHealth = maxHealth;
        }
    }

    /**
     * TODO: מימוש restoreMana
     * משחזר מאנה לדמות.
     * currentMana לא יכול לעלות מעל maxMana.
     * * @param amount כמות המאנה לשחזור
     */
    public void restoreMana(int amount) {
        currentMana += amount;
        if (currentMana > maxMana) {
            currentMana = maxMana;
        }
    }

    /**
     * TODO: מימוש useMana
     * משתמש במאנה לכישוף.
     * * @param amount כמות המאנה לשימוש
     * @return true אם היה מספיק מאנה והשימוש הצליח
     */
    public boolean useMana(int amount) {
        if (currentMana >= amount) {
            currentMana -= amount;
            return true;
        }
        return false;
    }

    // ============================================================
    // TODO: ניסיון ורמות (Experience & Leveling)
    // ============================================================

    /**
     * TODO: מימוש gainExperience
     * מוסיף ניסיון לדמות ומעלה רמה אם צריך.
     * כל EXPERIENCE_PER_LEVEL נקודות ניסיון מעלות רמה אחת.
     * ניתן לעלות כמה רמות בבת אחת.
     * * @param amount כמות הניסיון
     */
    public void gainExperience(int amount) {
        experience += amount;
        while (experience >= EXPERIENCE_PER_LEVEL) {
            experience -= EXPERIENCE_PER_LEVEL;
            level++;
            onLevelUp();
        }
    }

    /**
     * מתודה אבסטרקטית שנקראת כאשר הדמות עולה רמה.
     * כל סוג דמות מגדיר מה קורה כשעולים רמה.
     */
    protected abstract void onLevelUp();

    /**
     * מתודה אבסטרקטית לחישוב נזק התקפה.
     * כל סוג דמות מחשב נזק בצורה שונה.
     * * @return נזק ההתקפה
     */
    public abstract int calculateAttackDamage();

    /**
     * מתודה אבסטרקטית לביצוע יכולת מיוחדת.
     * כל סוג דמות יש לו יכולת מיוחדת.
     * * @param target היעד של היכולת
     * @return true אם היכולת בוצעה בהצלחה
     */
    public abstract boolean useSpecialAbility(Character target);

    // ============================================================
    // Recently Used Items Stack
    // ============================================================

    /**
     * מוסיף פריט לסטאק הפריטים האחרונים.
     * @param item הפריט שנעשה בו שימוש
     */
    public void pushRecentlyUsed(Item item) {
        recentlyUsedItems.push(item);
    }

    /**
     * מחזיר את הפריט האחרון שנעשה בו שימוש.
     * @return הפריט האחרון, או null אם הסטאק ריק
     */
    public Item popRecentlyUsed() {
        if (recentlyUsedItems.isEmpty()) {
            return null;
        }
        return recentlyUsedItems.pop();
    }

    /**
     * מציץ לפריט האחרון בלי להסיר אותו.
     * @return הפריט האחרון, או null אם הסטאק ריק
     */
    public Item peekRecentlyUsed() {
        if (recentlyUsedItems.isEmpty()) {
            return null;
        }
        return recentlyUsedItems.peek();
    }

    // ============================================================
    // Getters & Setters
    // ============================================================

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getExperience() {
        return experience;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public boolean spendGold(int amount) {
        if (gold >= amount) {
            gold -= amount;
            return true;
        }
        return false;
    }

    public int getCurrentMana() {
        return currentMana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getBaseStrength() {
        return baseStrength;
    }

    public int getBaseDefense() {
        return baseDefense;
    }

    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    public HashMap<Armor.ArmorSlot, Armor> getEquippedArmor() {
        return new HashMap<>(equippedArmor);
    }

    public ArrayList<Item> getInventory() {
        return new ArrayList<>(inventory);
    }

    public int getInventorySize() {
        return inventory.size();
    }

    public int getMaxInventorySize() {
        return maxInventorySize;
    }

    @Override
    public String toString() {
        return String.format("%s (Level %d) - HP: %d/%d, Mana: %d/%d, Gold: %d",
                name, level, currentHealth, maxHealth, currentMana, maxMana, gold);
    }
}