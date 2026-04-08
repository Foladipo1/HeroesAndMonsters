package src.game;
import src.entity.*;
import src.item.*;
import src.world.*;
import java.util.*;
import src.io.Color;
import src.io.DataLoader;

/**
 * Game.java
 * Top-level controller for Legends: Monsters and Heroes.
 * Manages startup, the main game loop, movement, battles, markets, and levels.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Game {

    private static final double BATTLE_CHANCE = 0.45;

    private Level[] levels;
    private int currentLevelIndex;
    private Party party;
    private Scanner scanner;
    private Random random;

    // loaded data
    private List<Hero> allWarriors;
    private List<Hero> allSorcerers;
    private List<Hero> allPaladins;
    private List<Item> allItems;

    public Game() {
        this.scanner = new Scanner(System.in);
        this.random = new Random();
    }
    private Level getCurrentLevel() { return levels[currentLevelIndex]; }
    private World world() { return getCurrentLevel().getWorld(); }


    //starts the game
    public void start() {
        printWelcome();
        loadData();
        selectHeroes();
        initLevels();
        stockMarkets();
        gameLoop();
    }

    // 
    // Initial Setup
    // 

    
    //uses dataloader to add all data from txt files
    private void loadData() {
        allWarriors = new ArrayList<>(DataLoader.loadWarriors());
        allSorcerers = new ArrayList<>(DataLoader.loadSorcerers());
        allPaladins = new ArrayList<>(DataLoader.loadPaladins());

        allItems = new ArrayList<>();
        allItems.addAll(DataLoader.loadWeapons());
        allItems.addAll(DataLoader.loadArmor());
        allItems.addAll(DataLoader.loadPotions());
        allItems.addAll(DataLoader.loadFireSpells());
        allItems.addAll(DataLoader.loadIceSpells());
        allItems.addAll(DataLoader.loadLightningSpells());
    }

    //inital levels for bosses and starts at level 1 
    private void initLevels() {
        levels = new Level[3];
        levels[0] = new Level(1, 8,  new BossMonster("Maelel", "The First Born", 3,  600, 400, 30));
        levels[1] = new Level(2, 10, new BossMonster("Godrick",  "The Crusher",  6,  900, 700, 45));
        levels[2] = new Level(3, 12, new BossMonster("Elden Beast", "The End",  10, 1400, 1100, 60));
        currentLevelIndex = 0;
        party.move(0, 0);
    }

    // allows user to select heroes from list
    private void selectHeroes() {
        System.out.println("\nHow many heroes in your party? (1-" + Party.MAX_SIZE + ")");
        int count = getIntInput(1, Party.MAX_SIZE);
        party = new Party(0, 0);

        Set<String> chosenNames = new HashSet<>();

        for (int i = 0; i < count; i++) {
            System.out.println("\nChoose a class for hero " + (i + 1) + ":");
            System.out.println("1. Warrior  2. Sorcerer  3. Paladin");
            int classChoice = getIntInput(1, 3);

            List<Hero> classHeroes;
            switch (classChoice) {
                case 1: classHeroes = new ArrayList<>(allWarriors); break;
                case 2: classHeroes = new ArrayList<>(allSorcerers); break;
                default: classHeroes = new ArrayList<>(allPaladins); break;
            }

            System.out.println("\nAvailable heroes:");
            for (int j = 0; j < classHeroes.size(); j++) {
                Hero h = classHeroes.get(j);
                System.out.println((j + 1) + ". " + h.getName() +
                        " | STR: " + h.getStrength() +
                        " | DEX: " + h.getDexterity() +
                        " | AGI: " + h.getAgility() +
                        " | MP: " + h.getMp() +
                        " | Gold: " + h.getGold());
            }

            System.out.println("Choose your hero:");
            int choice = getIntInput(1, classHeroes.size()) - 1;
            Hero selected = classHeroes.get(choice);

            //ensures same hero can't be selected twice
            if (chosenNames.contains(selected.getName())) {
                System.out.println("Hero already chosen! Pick another.");
                i--;
                continue;
            }

            chosenNames.add(selected.getName());
            party.addHero(selected);
        }
    }


    //stocks all markets
    private void stockMarkets() {
        World w = world();
        int size = w.getSize();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Space space = w.getSpace(r, c);
                if (space instanceof MarketSpace) {
                    ((MarketSpace) space).getMarket().stock(allItems);
                }
            }
        }
    }

    /*============================= */ 
    // Main Game Loop
    /*============================= */ 


    //game loop
    private void gameLoop() {
        printControls();
        printLevelBanner();
        while (true) {
            world().display(party.getRow(), party.getCol());
            System.out.print("Enter command: ");
            String input = scanner.nextLine().trim().toLowerCase();

            switch (input) {
                case "w": move(-1, 0); break;
                case "s": move(1, 0);  break;
                case "a": move(0, -1); break;
                case "d": move(0, 1);  break;
                case "q":
                    System.out.println("Thanks for playing! Goodbye.");
                    return;
                case "i": party.display(); break;
                case "m": enterMarket(); break;
                case "p": openInventory(); break;
                default:
                    System.out.println("Unknown command. Use W/A/S/D to move, M for market, I for info, P for inventory, Q to quit.");
            }
        }
    }

    //moves to specifice location and triggers a fight if neccessary
    private void move(int dRow, int dCol) {
        int newRow = party.getRow() + dRow;
        int newCol = party.getCol() + dCol;

        if (!world().isValidMove(newRow, newCol)) {
            System.out.println("Can't move there!");
            return;
        }

        party.move(newRow, newCol);
        Space space = world().getSpace(newRow, newCol);
        int size = world().getSize();

        // check boss corner
        if (newRow == size - 1 && newCol == size - 1) {
            if (!getCurrentLevel().isBossDefeated()) {
                triggerBossFight();
            } else {
                System.out.println("The boss has already been defeated. You can keep exploring!");
            }
            return;
        }

        // random chance to triiger fight
        if (space instanceof CommonSpace) {
            if (random.nextDouble() < BATTLE_CHANCE) {
                triggerBattle();
            }
        } else if (space instanceof MarketSpace) {
            System.out.println("You are on a market space. Press M to enter the market.");
        }
    }

    /*============================= */ 
    // Battle
    /*============================= */ 


    // calls random monsters an initializes a battle 
    private void triggerBattle() {
        System.out.println(Color.lose("\nThe enemy has found you deafeat them!"));
        List<Monster> monsters = spawnMonsters();
        Battle battle = new Battle(party.getHeroes(), monsters);
        boolean won = battle.run();
        if (!won) {
            System.out.println(Color.lose("Your party has been defeated. Game over."));
            System.exit(0);
        }
    }

    // boss fight
    private void triggerBossFight() {
        BossMonster boss = getCurrentLevel().getBoss();
        System.out.println(Color.lose("\n=== " + boss.getTitle() + " " + boss.getName() + " APPEARS! ==="));
        System.out.println(Color.lose("You've made it to the boss.... Goodluck!"));

        List<Monster> bossGroup = new ArrayList<>();
        bossGroup.add(boss);
        Battle battle = new Battle(party.getHeroes(), bossGroup);
        boolean won = battle.run();

        if (won) {
            getCurrentLevel().setBossDefeated(true);
            System.out.println(Color.win("You have defeated " + boss.getName() + "!"));
            transitionToNextLevel();
        } else {
            System.out.println(Color.lose("Your party has been defeated. Game over."));
            System.exit(0);
        }
    }

    //move on to the next level if the boss was defeated
    private void transitionToNextLevel() {
    //if at level 3 
    if (currentLevelIndex >= levels.length - 1) {
        System.out.println(Color.win("\n========================================"));
        System.out.println(Color.win("  YOU HAVE CONQUERED ALL THREE LEVELS!"));
        System.out.println(Color.win("  YOU ARE LEGEND!"));
        System.out.println(Color.win("========================================"));
        party.display();
        System.out.println("\nContinue exploring Level 3? (y/n)");
        String choice = scanner.nextLine().trim().toLowerCase();
        if (choice.equals("y")) {
            System.out.println(Color.info("You continue your legend"));
            // stay on level 3, boss already marked defeated
        } else {
            System.out.println(Color.win("Congrats on beating the game"));
            System.exit(0);
        }
        return;
    }


    currentLevelIndex++;
    System.out.println(Color.info("\n=== ENTERING LEVEL " + (currentLevelIndex + 1) + " ==="));
    System.out.println("The world grows more dangerouS, SURVIVE");
    party.move(0, 0);
    stockMarkets();
    printLevelBanner();
}


    //spawn new monsters at hero level
    private List<Monster> spawnMonsters() {
        int count = 1 + random.nextInt(3);
        int highestLevel = getHighestHeroLevel();

        List<Monster> freshPool = new ArrayList<>();
        freshPool.addAll(DataLoader.loadDragons());
        freshPool.addAll(DataLoader.loadExoskeletons());
        freshPool.addAll(DataLoader.loadSpirits());

        List<Monster> pool = new ArrayList<>();
        for (Monster m : freshPool) {
            if (m.getLevel() <= highestLevel) pool.add(m);
        }

        if (pool.isEmpty()) pool.addAll(freshPool);

        //randomizes enemies
        Collections.shuffle(pool);
        List<Monster> spawned = new ArrayList<>();
        for (int i = 0; i < Math.min(count, pool.size()); i++) {
            spawned.add(pool.get(i));
        }
        return spawned;
    }

    private int getHighestHeroLevel() {
        int max = 1;
        for (Hero h : party.getHeroes()) {
            if (h.getLevel() > max) max = h.getLevel();
        }
        return max;
    }

    /*============================= */ 
    // Market
    /*============================= */ 


    private void enterMarket() {
        Space space = world().getSpace(party.getRow(), party.getCol());
        if (!(space instanceof MarketSpace)) {
            System.out.println("You are not on a market space!");
            return;
        }

        Market market = ((MarketSpace) space).getMarket();

        System.out.println("\nWhich hero enters the market?");
        List<Hero> heroes = party.getHeroes();
        for (int i = 0; i < heroes.size(); i++) {
            System.out.println((i + 1) + ". " + heroes.get(i).getName() +
                    " | Gold: " + Color.gold(String.format("%.1f", heroes.get(i).getGold())) +
                    " | Level: " + heroes.get(i).getLevel());
        }
        Hero hero = heroes.get(getIntInput(1, heroes.size()) - 1);

        boolean inMarket = true;
        while (inMarket) {
            System.out.println(Color.market("\n=== MARKET ==="));
            int choice = getIntInput(1, 4);

            switch (choice) {
                case 1: marketBuy(hero, market); break;
                case 2: marketSell(hero, market); break;
                case 3: marketRepair(hero); break;
                case 4: inMarket = false; break;
            }
        }
    }

    // allows a hero to buy an item 
    private void marketBuy(Hero hero, Market market) {
        System.out.println("\nWhat category?");
        System.out.println("1. Weapons  2. Armor  3. Potions  4. Spells  0. Back");
        int choice = getIntInput(0, 4);
        if ( choice == 0) return;

        List<? extends Item> items;
        switch (choice) {
            case 1: items = market.getWeaponsForLevel(hero.getLevel()); break;
            case 2: items = market.getArmorForLevel(hero.getLevel()); break;
            case 3: items = market.getPotionsForLevel(hero.getLevel()); break;
            default: items = market.getSpellsForLevel(hero.getLevel()); break;
        }

        if (items.isEmpty()) {
            System.out.println("No items available in this category for your level.");
            return;
        }

        System.out.println("\nAvailable items:");
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ". " + item.getName() +
                    " | Price: " + Color.gold(String.valueOf(item.getPrice())) +
                    " | Level: " + item.getLevel() +
                    " | Uses: " + item.getUsesRemaining());
        }

        System.out.println("Choose item to buy (0 to cancel):");
        int idx = getIntInput(0, items.size());
        if (idx == 0) { System.out.println("Purchase cancelled."); return; }


        Item chosen = items.get(idx - 1);
        System.out.println("\n" + chosen.getName() + ": " + chosen.describe());
        System.out.println("Price: " + Color.gold(String.valueOf(chosen.getPrice())) + " gold. Buy? (y/n)");
        String confirm = scanner.nextLine().trim().toLowerCase();


        // ensures hero has enough money, level then takes gold 
        if (confirm.equals("y")) {
            if (hero.getGold() < chosen.getPrice()) {
                System.out.println(Color.lose("Not enough gold!"));
            } else if (hero.getLevel() < chosen.getLevel()) {
                System.out.println(Color.lose("Level too low!"));
            } else {
                hero.setGold(hero.getGold() - chosen.getPrice());
                hero.getInventory().addItem(chosen);
                if (chosen instanceof Spell) {
                    ((Spell) chosen).scaleUsesToDexterity(hero.getDexterity());
                }
                System.out.println(Color.gold(hero.getName() + " bought " + chosen.getName() + "!"));

                System.out.println("Buy another " + chosen.getName() + "? (y/n)");
                String again = scanner.nextLine().trim().toLowerCase();
                while (again.equals("y")) {
                    if (hero.getGold() < chosen.getPrice()) {
                        System.out.println(Color.lose("Not enough gold!"));
                        break;
                    }
                    hero.setGold(hero.getGold() - chosen.getPrice());
                    hero.getInventory().addItem(chosen);
                    if (chosen instanceof Spell) {
                        ((Spell) chosen).scaleUsesToDexterity(hero.getDexterity());
                    }
                    System.out.println(Color.gold(hero.getName() + " bought " + chosen.getName() + "!"));
                    System.out.println("Buy another? (y/n)");
                    again = scanner.nextLine().trim().toLowerCase();
                }
            }
        } else {
            System.out.println("Purchase cancelled.");
        }
    }

    //allows hero to sell item 
    private void marketSell(Hero hero, Market market) {
        hero.getInventory().display();
        if (hero.getInventory().getItems().isEmpty()) return;

        System.out.println("Choose item to sell (0 to cancel):");
        int idx = getIntInput(0, hero.getInventory().getItems().size());
        if (idx == 0) { System.out.println("Sale cancelled."); return; }

        Item chosen = hero.getInventory().getItems().get(idx - 1);
        System.out.println("\n" + chosen.getName() + ": " + chosen.describe());
        System.out.println("Sell for " + Color.gold(String.valueOf(chosen.getPrice() / 2)) + " gold? (y/n)");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            market.sellItem(hero, chosen);
        } else {
            System.out.println("Sale cancelled.");
        }
    }

    //repairs item at market
      private void marketRepair(Hero hero) {
    // get all broken or damaged items
    List<Item> repairable = new ArrayList<>();
    for (Item item : hero.getInventory().getItems()) {
        if (item.getUsesRemaining() < item.getMaxUses()) {
            repairable.add(item);
        }
    }

    // also check equipped items
    if (hero.getEquippedWeapon() != null && 
        hero.getEquippedWeapon().getUsesRemaining() < hero.getEquippedWeapon().getMaxUses()) {
        repairable.add(hero.getEquippedWeapon());
    }
    if (hero.getEquippedArmor() != null && 
        hero.getEquippedArmor().getUsesRemaining() < hero.getEquippedArmor().getMaxUses()) {
        repairable.add(hero.getEquippedArmor());
    }

    if (repairable.isEmpty()) {
        System.out.println("No items need repairing!");
        return;
    }

    System.out.println("\nItems that can be repaired:");
    for (int i = 0; i < repairable.size(); i++) {
        Item item = repairable.get(i);
        int repairCost = item.getPrice() / 2;
        System.out.println((i + 1) + ". " + item.getName() +
                " | Uses: " + item.getUsesRemaining() + "/" + item.getMaxUses() +
                " | Repair cost: " + Color.gold(String.valueOf(repairCost)));
    }

    System.out.println("Choose item to repair (0 to cancel):");
    int idx = getIntInput(0, repairable.size());
    if (idx == 0) { System.out.println("Repair cancelled."); return; }

    Item chosen = repairable.get(idx - 1);
    int repairCost = chosen.getPrice() / 2;

    if (hero.getGold() < repairCost) {
        System.out.println(Color.lose("Not enough gold to repair " + chosen.getName() + "!"));
        return;
    }

    hero.setGold(hero.getGold() - repairCost);
    chosen.repair();
    System.out.println(Color.gold(chosen.getName() + " repaired for " + repairCost + " gold!"));
}
    /*============================= */ 
    // Inventory outside battle
    /*============================= */ 

    private void openInventory() {
        List<Hero> heroes = party.getHeroes();
        System.out.println("Which hero?");
        for (int i = 0; i < heroes.size(); i++) {
            System.out.println((i + 1) + ". " + heroes.get(i).getName());
        }
        Hero hero = heroes.get(getIntInput(1, heroes.size()) - 1);
        hero.getInventory().display();

        System.out.println("1. Equip Weapon  2. Equip Armor  3. Use Potion  4. Back");
        int choice = getIntInput(1, 4);
        switch (choice) {
            case 1:
                List<Weapon> weapons = hero.getInventory().getItemsByType(Weapon.class);
                if (weapons.isEmpty()) { System.out.println("No weapons!"); return; }
                for (int i = 0; i < weapons.size(); i++)
                    System.out.println((i + 1) + ". " + weapons.get(i).getName() +
                            " | Damage: " + weapons.get(i).getDamage());
                hero.equipWeapon(weapons.get(getIntInput(1, weapons.size()) - 1));
                break;
            case 2:
                List<Armor> armors = hero.getInventory().getItemsByType(Armor.class);
                if (armors.isEmpty()) { System.out.println("No armor!"); return; }
                for (int i = 0; i < armors.size(); i++)
                    System.out.println((i + 1) + ". " + armors.get(i).getName() +
                            " | Reduction: " + armors.get(i).getDamageReduction());
                hero.equipArmor(armors.get(getIntInput(1, armors.size()) - 1));
                break;
            case 3:
                List<Potion> potions = hero.getInventory().getItemsByType(Potion.class);
                if (potions.isEmpty()) { System.out.println("No potions!"); return; }
                for (int i = 0; i < potions.size(); i++)
                    System.out.println((i + 1) + ". " + potions.get(i).getName() +
                            " | Effect: +" + potions.get(i).getEffectAmount());
                hero.getInventory().useItem(potions.get(getIntInput(1, potions.size()) - 1), hero);
                break;
            case 4: break;
        }
    }

    /*============================= */ 
    // UI Helpers
    /*============================= */ 

    private void printWelcome() {
        System.out.println(Color.BOLD + Color.CYAN + "========================================" + Color.RESET);
        System.out.println(Color.BOLD + Color.CYAN + "   LEGENDS: MONSTERS AND HEROES" + Color.RESET);
        System.out.println(Color.BOLD + Color.CYAN + "========================================" + Color.RESET);
        System.out.println(Color.WHITE + "Welcome, Adventurer!" + Color.RESET);
        System.out.println(Color.muted("Defeat monsters, level up, and conquer. WILL YOU BECOME A LEGEND???") + "\n");
        
    }

    private void printControls() {
        System.out.println(Color.info("\n=== CONTROLS ==="));
        System.out.println("W/A/S/D - Move");
        System.out.println("M       - Enter Market");
        System.out.println("I       - Party Info");
        System.out.println("P       - Open Inventory");
        System.out.println("Q       - Quit");
        System.out.println(Color.info("================\n"));
    }

    private void printLevelBanner() {
        System.out.println(Color.BOLD + Color.CYAN + "\n=== LEVEL " + (currentLevelIndex + 1) + " ===" + Color.RESET);
        System.out.println("Defeat the boss at the " + Color.lose("bottom-right corner") + " to advance!");
    }

    private int getIntInput(int min, int max) {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine().trim());
                if (input >= min && input <= max) return input;
                System.out.println("Enter a number between " + min + " and " + max + ":");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number:");
            }
        }
    }
}