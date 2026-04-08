package Valor.src.game;

import Valor.src.entity.*;
import Valor.src.item.*;
import Valor.src.world.*;
import java.util.*;
import Valor.src.io.Color;
import Valor.src.io.DataLoader;

/**
 * Game.java - Main controller for Legends of Valor
 */
public class Game {

    private static final double BATTLE_CHANCE = 0.45;
    private Level[] levels;
    private int currentLevelIndex;
    private Party party;
    private Scanner scanner;
    private Random random;
    private List<Hero> allWarriors, allSorcerers, allPaladins;
    private List<Item> allItems;

    public Game() {
        this.scanner = new Scanner(System.in);
        this.random = new Random();
    }

    private Level getCurrentLevel() { return levels[currentLevelIndex]; }
    private World world() { return getCurrentLevel().getWorld(); }

    public void start() {
        printWelcome();
        loadData();
        selectHeroes();
        initLevels();
        stockMarkets();
        gameLoop();
    }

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

    private void initLevels() {
        levels = new Level[3];
        levels[0] = new Level(1, 8, new BossMonster("Maelel", "The First Born", 3, 600, 400, 30));
        levels[1] = new Level(2, 10, new BossMonster("Godrick", "The Crusher", 6, 900, 700, 45));
        levels[2] = new Level(3, 12, new BossMonster("Elden Beast", "The End", 10, 1400, 1100, 60));
        currentLevelIndex = 0;
        party.move(0, 0);
    }

    private void selectHeroes() {
        System.out.println("\nHow many heroes? (1-" + Party.MAX_SIZE + ")");
        int count = getIntInput(1, Party.MAX_SIZE);
        party = new Party(0, 0);
        Set<String> chosenNames = new HashSet<>();

        for (int i = 0; i < count; i++) {
            System.out.println("\nClass for hero " + (i + 1) + "? 1.Warrior 2.Sorcerer 3.Paladin");
            List<Hero> classHeroes;
            switch (getIntInput(1, 3)) {
                case 1:
                    classHeroes = new ArrayList<>(allWarriors);
                    break;
                case 2:
                    classHeroes = new ArrayList<>(allSorcerers);
                    break;
                default:
                    classHeroes = new ArrayList<>(allPaladins);
                    break;
            }

            System.out.println("Available heroes:");
            for (int j = 0; j < classHeroes.size(); j++) {
                Hero h = classHeroes.get(j);
                System.out.println((j + 1) + ". " + h.getName() + " | STR:" + String.format("%.0f", h.getStrength()) + 
                        " DEX:" + String.format("%.0f", h.getDexterity()) + " AGI:" + String.format("%.0f", h.getAgility()));
            }
            int choice = getIntInput(1, classHeroes.size()) - 1;
            Hero selected = classHeroes.get(choice);

            if (chosenNames.contains(selected.getName())) {
                System.out.println("Already chosen! Pick another.");
                i--;
                continue;
            }
            chosenNames.add(selected.getName());
            party.addHero(selected);
        }
    }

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

    private void gameLoop() {
        printControls();
        printLevelBanner();
        while (true) {
            world().display(party.getRow(), party.getCol());
            System.out.print("Enter command: ");
            String input = scanner.nextLine().trim().toLowerCase();
            switch (input) {
                case "w": move(-1, 0); break;
                case "s": move(1, 0); break;
                case "a": move(0, -1); break;
                case "d": move(0, 1); break;
                case "i": party.display(); break;
                case "m": enterMarket(); break;
                case "p": openInventory(); break;
                case "q": System.out.println("Goodbye!"); return;
                default: System.out.println("Unknown command!");
            }
        }
    }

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

        if (newRow == size - 1 && newCol == size - 1) {
            if (!getCurrentLevel().isBossDefeated()) triggerBossFight();
            else System.out.println("Boss defeated. Keep exploring!");
            return;
        }

        if (space instanceof CommonSpace && random.nextDouble() < BATTLE_CHANCE) {
            triggerBattle();
        } else if (space instanceof MarketSpace) {
            System.out.println("Market space! Press M to enter.");
        }
    }

    private void triggerBattle() {
        System.out.println(Color.lose("\nEnemy found! Defeat them!"));
        List<Monster> monsters = spawnMonsters();
        Battle battle = new Battle(party.getHeroes(), monsters);
        if (!battle.run()) {
            System.out.println(Color.lose("Party defeated. Game over."));
            System.exit(0);
        }
    }

    private void triggerBossFight() {
        BossMonster boss = getCurrentLevel().getBoss();
        System.out.println(Color.lose("\n=== " + boss.getTitle() + " " + boss.getName() + " ==="));
        List<Monster> bossGroup = new ArrayList<>();
        bossGroup.add(boss);
        Battle battle = new Battle(party.getHeroes(), bossGroup);
        if (battle.run()) {
            getCurrentLevel().setBossDefeated(true);
            System.out.println(Color.win("Boss defeated!"));
            transitionToNextLevel();
        } else {
            System.out.println(Color.lose("Party defeated. Game over."));
            System.exit(0);
        }
    }

    private void transitionToNextLevel() {
        if (currentLevelIndex >= levels.length - 1) {
            System.out.println(Color.win("\nYOU CONQUERED ALL LEVELS! YOU ARE LEGEND!"));
            party.display();
            System.out.println("Continue? (y/n)");
            if (!scanner.nextLine().trim().toLowerCase().equals("y")) {
                System.out.println(Color.win("Congrats!"));
                System.exit(0);
            }
            return;
        }
        currentLevelIndex++;
        System.out.println(Color.info("\n=== LEVEL " + (currentLevelIndex + 1) + " ==="));
        party.move(0, 0);
        stockMarkets();
        printLevelBanner();
    }

    private List<Monster> spawnMonsters() {
        int count = 1 + random.nextInt(3);
        int highestLevel = getHighestHeroLevel();
        List<Monster> pool = new ArrayList<>();
        pool.addAll(DataLoader.loadDragons());
        pool.addAll(DataLoader.loadExoskeletons());
        pool.addAll(DataLoader.loadSpirits());
        
        pool.removeIf(m -> m.getLevel() > highestLevel + 2);
        if (pool.isEmpty()) return new ArrayList<>();
        
        Collections.shuffle(pool);
        return pool.subList(0, Math.min(count, pool.size()));
    }

    private int getHighestHeroLevel() {
        int max = 1;
        for (Hero h : party.getHeroes()) if (h.getLevel() > max) max = h.getLevel();
        return max;
    }

    private void enterMarket() {
        Space space = world().getSpace(party.getRow(), party.getCol());
        if (!(space instanceof MarketSpace)) {
            System.out.println("Not on market!");
            return;
        }
        Market market = ((MarketSpace) space).getMarket();
        System.out.println("\nHero?");
        List<Hero> heroes = party.getHeroes();
        for (int i = 0; i < heroes.size(); i++) {
            System.out.println((i+1) + ". " + heroes.get(i).getName() + " | Gold:" + (int)heroes.get(i).getGold());
        }
        Hero hero = heroes.get(getIntInput(1, heroes.size()) - 1);

        boolean inMarket = true;
        while (inMarket) {
            System.out.println(Color.market("\n=== MARKET ==="));
            System.out.println("1.Buy 2.Sell 3.Repair 4.Exit");
            switch (getIntInput(1, 4)) {
                case 1: marketBuy(hero, market); break;
                case 2: marketSell(hero, market); break;
                case 3: marketRepair(hero); break;
                case 4: inMarket = false;
            }
        }
    }

    private void marketBuy(Hero hero, Market market) {
        System.out.println("Category? 1.Weapons 2.Armor 3.Potions 4.Spells 0.Back");
        List<? extends Item> items;
        switch (getIntInput(0, 4)) {
            case 1:
                items = market.getWeaponsForLevel(hero.getLevel());
                break;
            case 2:
                items = market.getArmorForLevel(hero.getLevel());
                break;
            case 3:
                items = market.getPotionsForLevel(hero.getLevel());
                break;
            case 4:
                items = market.getSpellsForLevel(hero.getLevel());
                break;
            default:
                items = new ArrayList<>();
                break;
        }
        if (items.isEmpty()) { System.out.println("None available."); return; }
        
        System.out.println("Item?");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i+1) + ". " + items.get(i).getName() + " [" + items.get(i).getPrice() + "g]");
        }
        int idx = getIntInput(1, items.size()) - 1;
        Item chosen = items.get(idx);
        
        if (hero.getGold() >= chosen.getPrice() && hero.getLevel() >= chosen.getLevel()) {
            hero.setGold(hero.getGold() - chosen.getPrice());
            hero.getInventory().addItem(chosen);
            System.out.println("Bought " + chosen.getName());
        } else System.out.println("Can't buy!");
    }

    private void marketSell(Hero hero, Market market) {
        hero.getInventory().display();
        if (hero.getInventory().getItems().isEmpty()) return;
        System.out.println("Sell which?");
        int idx = getIntInput(1, hero.getInventory().getItems().size()) - 1;
        Item chosen = hero.getInventory().getItems().get(idx);
        market.sellItem(hero, chosen);
    }

    private void marketRepair(Hero hero) {
        List<Item> repairable = new ArrayList<>();
        for (Item item : hero.getInventory().getItems()) {
            if (item.getUsesRemaining() < item.getMaxUses()) repairable.add(item);
        }
        if (repairable.isEmpty()) { System.out.println("Nothing broken!"); return; }
        
        System.out.println("Repair what?");
        for (int i = 0; i < repairable.size(); i++) {
            System.out.println((i+1) + ". " + repairable.get(i).getName() + " [" + (repairable.get(i).getPrice()/2) + "g]");
        }
        int idx = getIntInput(1, repairable.size()) - 1;
        Item item = repairable.get(idx);
        if (hero.getGold() >= item.getPrice()/2) {
            hero.setGold(hero.getGold() - item.getPrice()/2);
            item.repair();
        } else System.out.println("Not enough gold!");
    }

    private void openInventory() {
        System.out.println("Hero?");
        List<Hero> heroes = party.getHeroes();
        for (int i = 0; i < heroes.size(); i++) System.out.println((i+1) + ". " + heroes.get(i).getName());
        Hero hero = heroes.get(getIntInput(1, heroes.size()) - 1);
        hero.getInventory().display();
        System.out.println("1.Equip Weapon 2.Equip Armor 3.Use Potion 4.Back");
        int choice = getIntInput(1, 4);
        switch (choice) {
            case 1:
                List<Weapon> weapons = hero.getInventory().getItemsByType(Weapon.class);
                if (!weapons.isEmpty()) {
                    for (int i = 0; i < weapons.size(); i++) System.out.println((i+1) + ". " + weapons.get(i).getName());
                    hero.equipWeapon(weapons.get(getIntInput(1, weapons.size()) - 1));
                }
                break;
            case 2:
                List<Armor> armors = hero.getInventory().getItemsByType(Armor.class);
                if (!armors.isEmpty()) {
                    for (int i = 0; i < armors.size(); i++) System.out.println((i+1) + ". " + armors.get(i).getName());
                    hero.equipArmor(armors.get(getIntInput(1, armors.size()) - 1));
                }
                break;
            case 3:
                List<Potion> potions = hero.getInventory().getItemsByType(Potion.class);
                if (!potions.isEmpty()) {
                    for (int i = 0; i < potions.size(); i++) System.out.println((i+1) + ". " + potions.get(i).getName());
                    hero.getInventory().useItem(potions.get(getIntInput(1, potions.size()) - 1), hero);
                }
        }
    }

    private void printWelcome() {
        System.out.println(Color.BOLD + Color.CYAN + "=================" + Color.RESET);
        System.out.println(Color.BOLD + Color.CYAN + "LEGENDS OF VALOR" + Color.RESET);
        System.out.println(Color.BOLD + Color.CYAN + "=================" + Color.RESET);
        System.out.println("Welcome, Adventurer!\n");
    }

    private void printControls() {
        System.out.println(Color.info("WASD-Move M-Market I-Info P-Inventory Q-Quit\n"));
    }

    private void printLevelBanner() {
        System.out.println("Level " + (currentLevelIndex + 1) + ": Defeat boss at bottom-right!\n");
    }

    private int getIntInput(int min, int max) {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine().trim());
                if (input >= min && input <= max) return input;
                System.out.println("Enter " + min + "-" + max + ":");
            } catch (Exception e) {
                System.out.println("Invalid input!");
            }
        }
    }
}
