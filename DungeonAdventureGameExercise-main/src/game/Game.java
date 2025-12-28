package game;

import model.characters.*;
import model.characters.Character;
import model.items.*;
import model.exceptions.*;
import java.util.ArrayList;
import java.util.Scanner;

/**
 *
 * finalllllllllllllllllllll
 * המחלקה הראשית של המשחק.
 * מנהלת את זרימת המשחק והאינטראקציה עם השחקן.
 */
public class Game {

    private Character player;
    private DungeonMap map;
    private Shop shop;
    private Scanner scanner;
    private boolean gameRunning;

    public Game() {
        this.scanner = new Scanner(System.in);
        this.gameRunning = false;
    }

    /**
     * מתחיל את המשחק.
     */
    public void start() {
        System.out.println("=================================");
        System.out.println("  Welcome to Dungeon Adventure!");
        System.out.println("=================================\n");

        createCharacter();
        initializeMap();
        initializeShop();

        // תן לשחקן קצת זהב להתחלה
        player.addGold(50);

        System.out.println("\nGame started! You find yourself in " + map.getCurrentLocation().getName());

        gameRunning = true;
        gameLoop();
    }

    /**
     * TODO: מימוש createCharacter
     * מאפשר לשחקן לבחור סוג דמות וליצור אותה.
     */
    private void createCharacter() {
        System.out.print("Enter your character's name: ");
        String name = scanner.nextLine();

        while (true) {
            System.out.println("\nChoose your class:");
            System.out.println("1. Warrior (High Health, Rage system)");
            System.out.println("2. Mage (High Mana, Spells)");
            System.out.println("3. Archer (Critical Hits, Ranged)");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    player = new Warrior(name);
                    return;
                case "2":
                    player = new Mage(name);
                    return;
                case "3":
                    player = new Archer(name);
                    return;
                default:
                    System.out.println("Invalid choice, please try again.");
            }
        }
    }

    /**
     * TODO: מימוש initializeMap
     * יוצר את מפת המבוך עם כמה מיקומים.
     */
    private void initializeMap() {
        map = new DungeonMap();

        // יצירת מיקומים
        GameLocation town = new GameLocation("town", "Town Square", "A safe place to rest.", 0);
        GameLocation forest = new GameLocation("forest", "Dark Forest", "Spooky trees everywhere.", 1);
        GameLocation cave = new GameLocation("cave", "Damp Cave", "It smells like goblins.", 2);
        GameLocation dungeon = new GameLocation("dungeon", "Dungeon Hall", "Ancient ruins.", 3);
        GameLocation bossRoom = new GameLocation("boss", "Dragon's Lair", "The final challenge.", 5);

        // הוספת מיקומים למפה (הראשון הוא ההתחלה)
        map.addLocation(town);
        map.addLocation(forest);
        map.addLocation(cave);
        map.addLocation(dungeon);
        map.addLocation(bossRoom);

        // חיבור מיקומים
        try {
            map.connectLocations("town", "forest");
            map.connectLocations("forest", "cave");
            map.connectLocations("cave", "dungeon");
            map.connectLocations("dungeon", "boss");
        } catch (InvalidActionException e) {
            e.printStackTrace();
        }

        map.setBossLocation("boss");
    }

    /**
     * TODO: מימוש initializeShop
     * יוצר את החנות עם פריטים התחלתיים.
     */
    private void initializeShop() {
        shop = new Shop("Village Shop");

        // יצירת פריטים לחנות
        Weapon sword = new Weapon("Iron Sword", "Basic sword", 5, 20, Item.ItemRarity.COMMON, 5, 10, Weapon.WeaponType.SWORD);
        Weapon bow = new Weapon("Short Bow", "Basic bow", 3, 20, Item.ItemRarity.COMMON, 4, 9, Weapon.WeaponType.BOW);
        Weapon staff = new Weapon("Wooden Staff", "Basic staff", 4, 25, Item.ItemRarity.COMMON, 3, 12, Weapon.WeaponType.STAFF);

        Armor leatherArmor = new Armor("Leather Vest", "Basic protection", 4, 15, Item.ItemRarity.COMMON, 5, Armor.ArmorSlot.CHEST);
        Armor ironHelm = new Armor("Iron Helm", "Protects the head", 5, 15, Item.ItemRarity.COMMON, 3, Armor.ArmorSlot.HEAD);

        Potion healthPot = new Potion("Health Potion", "Restores HP", 10, Item.ItemRarity.COMMON, Potion.PotionType.HEALTH, 30, 1);
        Potion manaPot = new Potion("Mana Potion", "Restores Mana", 10, Item.ItemRarity.COMMON, Potion.PotionType.MANA, 30, 1);

        // הוספה לחנות
        shop.addItemToShop(sword, 5);
        shop.addItemToShop(bow, 5);
        shop.addItemToShop(staff, 5);
        shop.addItemToShop(leatherArmor, 3);
        shop.addItemToShop(ironHelm, 3);
        shop.addItemToShop(healthPot, 20);
        shop.addItemToShop(manaPot, 20);
    }

    /**
     * לולאת המשחק הראשית.
     */
    private void gameLoop() {
        while (gameRunning && player.isAlive()) {
            displayMenu();
            int choice = getPlayerChoice();
            handleChoice(choice);
        }

        if (!player.isAlive()) {
            System.out.println("\nGAME OVER! You have died.");
        } else {
            System.out.println("\nThanks for playing Dungeon Adventure!");
        }
    }

    /**
     * מציג את התפריט הראשי.
     */
    private void displayMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("Location: " + map.getCurrentLocation().getName());
        System.out.println("HP: " + player.getCurrentHealth() + "/" + player.getMaxHealth() +
                " | Gold: " + player.getGold());
        System.out.println("-----------------");
        System.out.println("1. View Character");
        System.out.println("2. View Inventory");
        System.out.println("3. Move to Location");
        System.out.println("4. Visit Shop");
        System.out.println("5. Explore / Battle");
        System.out.println("6. Save & Quit");
        System.out.print("Choose: ");
    }

    /**
     * קורא בחירה מהשחקן.
     */
    private int getPlayerChoice() {
        try {
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return -1;
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * TODO: מימוש handleChoice
     * מטפל בבחירת השחקן.
     */
    private void handleChoice(int choice) {
        switch (choice) {
            case 1:
                viewCharacter();
                break;
            case 2:
                viewInventory();
                break;
            case 3:
                moveToLocation();
                break;
            case 4:
                visitShop();
                break;
            case 5:
                startBattle();
                break;
            case 6:
                gameRunning = false;
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    /**
     * TODO: מימוש viewCharacter
     * מציג מידע על הדמות.
     */
    private void viewCharacter() {
        System.out.println("\n=== Character Sheet ===");
        System.out.println(player.toString());
        System.out.println("Defense: " + player.getTotalDefense());
        System.out.println("Base Strength: " + player.getBaseStrength());
        System.out.println("Equipped Weapon: " + (player.getEquippedWeapon() != null ? player.getEquippedWeapon().getName() : "None"));
    }

    /**
     * TODO: מימוש viewInventory
     * מציג את המלאי של השחקן.
     */
    private void viewInventory() {
        System.out.println("\n=== Inventory ===");
        ArrayList<Item> inventory = player.getInventory();

        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        for (int i = 0; i < inventory.size(); i++) {
            System.out.println((i + 1) + ". " + inventory.get(i).toString());
        }

        System.out.println("\nOptions: (E)quip, (U)se Potion, (B)ack");
        String choice = scanner.nextLine().trim().toUpperCase();

        if (choice.equals("E") || choice.equals("U")) {
            System.out.print("Enter item number: ");
            int itemIdx = getPlayerChoice() - 1;

            if (itemIdx >= 0 && itemIdx < inventory.size()) {
                Item item = inventory.get(itemIdx);
                try {
                    if (choice.equals("E")) {
                        if (item instanceof Weapon) player.equipWeapon((Weapon) item);
                        else if (item instanceof Armor) player.equipArmor((Armor) item);
                        else System.out.println("Cannot equip this item.");
                    } else {
                        if (item instanceof Potion) ((Potion) item).use(player);
                        else System.out.println("Cannot use this item.");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }

    /**
     * TODO: מימוש moveToLocation
     * מאפשר לשחקן לזוז למיקום אחר.
     */
    private void moveToLocation() {
        ArrayList<GameLocation> accessible = map.getAccessibleLocations();

        if (accessible.isEmpty()) {
            System.out.println("No where to go from here!");
            return;
        }

        System.out.println("\nWhere would you like to go?");
        for (int i = 0; i < accessible.size(); i++) {
            GameLocation loc = accessible.get(i);
            System.out.printf("%d. %s (Danger: %d)\n", (i + 1), loc.getName(), loc.getDangerLevel());
        }

        System.out.print("Choose (0 to cancel): ");
        int choice = getPlayerChoice();

        if (choice > 0 && choice <= accessible.size()) {
            try {
                map.moveTo(accessible.get(choice - 1).getId());
                System.out.println("You travelled to " + map.getCurrentLocation().getName());
            } catch (InvalidActionException e) {
                System.out.println("Cannot move there.");
            }
        }
    }

    /**
     * TODO: מימוש visitShop
     * מאפשר לשחקן לקנות ולמכור בחנות.
     */
    private void visitShop() {
        // בודק אם אנחנו בעיר (רק שם יש חנות)
        if (!map.getCurrentLocationId().equals("town")) {
            System.out.println("There is no shop here. Go back to town.");
            return;
        }

        boolean shopping = true;
        while (shopping) {
            System.out.println("\n=== " + shop.getName() + " ===");
            System.out.println("Your Gold: " + player.getGold());
            System.out.println("1. Buy Items");
            System.out.println("2. Sell Items");
            System.out.println("3. Leave Shop");
            System.out.print("Choose: ");

            int choice = getPlayerChoice();

            switch (choice) {
                case 1: // Buy
                    ArrayList<Item> items = shop.getAvailableItems();
                    for (int i = 0; i < items.size(); i++) {
                        Item item = items.get(i);
                        System.out.printf("%d. %s (Price: %d, Stock: %d)\n",
                                (i+1), item.getName(), item.getBuyPrice(), shop.getItemStock(item.getName()));
                    }
                    System.out.print("Enter item number to buy (0 to cancel): ");
                    int buyIdx = getPlayerChoice() - 1;
                    if (buyIdx >= 0 && buyIdx < items.size()) {
                        try {
                            Item bought = shop.buyItem(player, items.get(buyIdx).getName());
                            System.out.println("Bought " + bought.getName());
                        } catch (Exception e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    break;

                case 2: // Sell
                    ArrayList<Item> inventory = player.getInventory();
                    for (int i = 0; i < inventory.size(); i++) {
                        Item item = inventory.get(i);
                        System.out.printf("%d. %s (Sell Price: %d)\n",
                                (i+1), item.getName(), item.getSellPrice());
                    }
                    System.out.print("Enter item number to sell (0 to cancel): ");
                    int sellIdx = getPlayerChoice() - 1;
                    if (sellIdx >= 0 && sellIdx < inventory.size()) {
                        try {
                            int gold = shop.sellItem(player, inventory.get(sellIdx).getName());
                            System.out.println("Sold for " + gold + " gold.");
                        } catch (Exception e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    break;

                case 3:
                    shopping = false;
                    break;
            }
        }
    }

    /**
     * TODO: מימוש startBattle
     * מתחיל קרב עם אויב.
     */
    private void startBattle() {
        if (map.getCurrentLocationId().equals("town")) {
            System.out.println("It's peaceful here. No enemies.");
            return;
        }

        System.out.println("You encountered an enemy!");

        // יצירת אויב רנדומלי (לצורך הדוגמה ניצור Warrior)
        Character enemy = new Warrior("Dark Orc");
        // נחזק אותו לפי רמת הסכנה של המקום
        int danger = map.getCurrentLocation().getDangerLevel();
        for(int i=0; i < danger; i++) enemy.gainExperience(100); // מעלה רמות

        // חימוש האויב
        try {
            enemy.addItem(new Weapon("Orc Axe", "Rusty", 10, 10, Item.ItemRarity.COMMON, 5 + danger, 10 + danger, Weapon.WeaponType.AXE));
            enemy.equipWeapon((Weapon)enemy.getInventory().get(0));
        } catch (Exception e) {}

        BattleSystem battle = new BattleSystem(player, enemy);

        while (!battle.isBattleEnded()) {
            System.out.println("\n--- Battle Turn ---");
            System.out.println("Player HP: " + player.getCurrentHealth());
            System.out.println("Enemy HP: " + enemy.getCurrentHealth());

            System.out.println("1. Attack");
            System.out.println("2. Special Ability");
            System.out.println("3. Use Potion");
            System.out.println("4. Flee");
            System.out.print("Action: ");

            int action = getPlayerChoice();
            try {
                switch (action) {
                    case 1:
                        battle.queuePlayerAction(BattleAction.ActionType.ATTACK);
                        break;
                    case 2:
                        battle.queuePlayerAction(BattleAction.ActionType.SPECIAL);
                        break;
                    case 3:
                        // חיפוש שיקוי ראשון
                        boolean foundPot = false;
                        for(Item i : player.getInventory()) {
                            if (i instanceof Potion) {
                                battle.queuePlayerItemAction(i.getName());
                                foundPot = true;
                                break;
                            }
                        }
                        if (!foundPot) System.out.println("No potions!");
                        break;
                    case 4:
                        battle.queuePlayerAction(BattleAction.ActionType.FLEE);
                        break;
                }

                if (!battle.isBattleEnded()) {
                    battle.queueAction(battle.generateEnemyAction());
                    battle.processAllActions();
                }

            } catch (InvalidActionException e) {
                System.out.println(e.getMessage());
            }
        }

        if (player.isAlive() && enemy.getCurrentHealth() <= 0) {
            System.out.println("You won! Gained " + (danger * 20) + " XP and Gold.");
            player.gainExperience(danger * 20);
            player.addGold(danger * 20);
        }
    }

    /**
     * נקודת הכניסה למשחק.
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }
}