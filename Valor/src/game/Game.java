package Valor.src.game;

import Valor.src.entity.Dragon;
import Valor.src.entity.Exoskeleton;
import Valor.src.entity.Hero;
import Valor.src.entity.Monster;
import Valor.src.entity.Paladin;
import Valor.src.entity.Sorcerer;
import Valor.src.entity.Spirit;
import Valor.src.entity.Warrior;
import Valor.src.io.Color;
import Valor.src.io.DataLoader;
import Valor.src.item.Armor;
import Valor.src.item.FireSpell;
import Valor.src.item.Item;
import Valor.src.item.IceSpell;
import Valor.src.item.LightningSpell;
import Valor.src.item.Potion;
import Valor.src.item.Spell;
import Valor.src.item.Weapon;
import Valor.src.world.BushSpace;
import Valor.src.world.CaveSpace;
import Valor.src.world.KoulouSpace;
import Valor.src.world.NexusSpace;
import Valor.src.world.ObstacleSpace;
import Valor.src.world.Space;
import Valor.src.world.World;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import Valor.src.world.Market;

/**
 * Game loop for Legends of Valor.
 */
public class Game {

    private static final int HERO_TEAM_SIZE = 3;
    private static final int SPAWN_INTERVAL = 8;
    private static final double TERRAIN_BONUS = 0.10;
    private static final int[][] LANE_COLS = {{0, 1}, {3, 4}, {6, 7}};

    private final Scanner scanner;
    private final Random random;

    private World world;
    private Market market;

    private List<Hero> allWarriors;
    private List<Hero> allSorcerers;
    private List<Hero> allPaladins;
    private List<Monster> allMonsterTemplates;
    private List<Item> allItems;

    private final List<HeroUnit> heroes;
    private final List<MonsterUnit> monsters;

    private int round;
    private boolean heroesWin;
    private boolean monstersWin;

    private static class HeroUnit {
        Hero hero;
        int lane;
        int row;
        int col;
        int spawnRow;
        int spawnCol;
        boolean respawnNextRound;

        HeroUnit(Hero hero, int lane, int row, int col) {
            this.hero = hero;
            this.lane = lane;
            this.row = row;
            this.col = col;
            this.spawnRow = row;
            this.spawnCol = col;
            this.respawnNextRound = false;
        }
    }

    private static class MonsterUnit {
        Monster monster;
        int lane;
        int row;
        int col;

        MonsterUnit(Monster monster, int lane, int row, int col) {
            this.monster = monster;
            this.lane = lane;
            this.row = row;
            this.col = col;
        }
    }

    public Game() {
        this.scanner = new Scanner(System.in);
        this.random = new Random();
        this.heroes = new ArrayList<>();
        this.monsters = new ArrayList<>();
    }

    public void start() {
        printWelcome();
        loadData();
        world = new World();
        market = new Market();
        market.stock(allItems);
        selectHeroesAndLanes();
        spawnInitialMonsters();
        round = 1;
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

        allMonsterTemplates = new ArrayList<>();
        allMonsterTemplates.addAll(DataLoader.loadDragons());
        allMonsterTemplates.addAll(DataLoader.loadExoskeletons());
        allMonsterTemplates.addAll(DataLoader.loadSpirits());
    }

    private void selectHeroesAndLanes() {
        System.out.println(Color.info("Select exactly 3 heroes."));
        Set<String> chosenHeroes = new HashSet<>();
        Set<Integer> usedLanes = new HashSet<>();

        for (int i = 0; i < HERO_TEAM_SIZE; i++) {
            Hero hero = chooseHero(chosenHeroes, i + 1);
            int lane = chooseLane(usedLanes, hero.getName());
            int spawnCol = LANE_COLS[lane][0];
            heroes.add(new HeroUnit(hero, lane, World.SIZE - 1, spawnCol));
            usedLanes.add(lane);
            chosenHeroes.add(hero.getName());
        }
    }

    private Hero chooseHero(Set<String> chosen, int slot) {
        while (true) {
            System.out.println("\nHero " + slot + " class: 1.Warrior 2.Sorcerer 3.Paladin");
            int classChoice = getIntInput(1, 3);
            List<Hero> pool = classChoice == 1 ? allWarriors : classChoice == 2 ? allSorcerers : allPaladins;

            List<Hero> available = new ArrayList<>();
            for (Hero h : pool) {
                if (!chosen.contains(h.getName())) {
                    available.add(h);
                }
            }

            if (available.isEmpty()) {
                System.out.println("No heroes left in this class. Choose another class.");
                continue;
            }

            for (int i = 0; i < available.size(); i++) {
                Hero h = available.get(i);
                System.out.println((i + 1) + ". " + h.getName() +
                        " | LVL:" + h.getLevel() +
                        " | HP:" + (int) h.getHp() +
                        " | MP:" + String.format("%.0f", h.getMp()) +
                        " | STR:" + String.format("%.0f", h.getStrength()) +
                        " | DEX:" + String.format("%.0f", h.getDexterity()) +
                        " | AGI:" + String.format("%.0f", h.getAgility()));
            }

            Hero picked = available.get(getIntInput(1, available.size()) - 1);
            return picked;
        }
    }

    private int chooseLane(Set<Integer> usedLanes, String heroName) {
        while (true) {
            System.out.println("Assign lane for " + heroName + ": 1.Top 2.Mid 3.Bot");
            int lane = getIntInput(1, 3) - 1;
            if (usedLanes.contains(lane)) {
                System.out.println("That lane already has a hero.");
                continue;
            }
            return lane;
        }
    }

    private void spawnInitialMonsters() {
        int level = highestHeroLevel();
        for (int lane = 0; lane < 3; lane++) {
            spawnMonsterForLane(lane, level);
        }
    }

    private void spawnMonsterWave() {
        int level = highestHeroLevel();
        for (int lane = 0; lane < 3; lane++) {
            int col = LANE_COLS[lane][1];
            if (findAliveMonsterAt(0, col) != null) {
                continue;
            }
            spawnMonsterForLane(lane, level);
        }
        System.out.println(Color.lose("New monsters emerged from the Nexus!"));
    }

    private void spawnMonsterForLane(int lane, int targetLevel) {
        Monster m = copyMonsterTemplate(targetLevel);
        int spawnCol = LANE_COLS[lane][1];
        monsters.add(new MonsterUnit(m, lane, 0, spawnCol));
    }

    private Monster copyMonsterTemplate(int targetLevel) {
        List<Monster> candidates = new ArrayList<>();
        for (Monster m : allMonsterTemplates) {
            if (m.getLevel() <= targetLevel) {
                candidates.add(m);
            }
        }
        if (candidates.isEmpty()) {
            candidates.addAll(allMonsterTemplates);
        }

        Monster source = candidates.get(random.nextInt(candidates.size()));
        if (source instanceof Dragon) {
            return new Dragon(source.getName(), source.getLevel(), source.getBaseDamage(), source.getDefense(), source.getDodgeChance());
        }
        if (source instanceof Exoskeleton) {
            return new Exoskeleton(source.getName(), source.getLevel(), source.getBaseDamage(), source.getDefense(), source.getDodgeChance());
        }
        return new Spirit(source.getName(), source.getLevel(), source.getBaseDamage(), source.getDefense(), source.getDodgeChance());
    }

    private int highestHeroLevel() {
        int max = 1;
        for (HeroUnit hu : heroes) {
            if (hu.hero.getLevel() > max) {
                max = hu.hero.getLevel();
            }
        }
        return max;
    }

    private void gameLoop() {
        while (!heroesWin && !monstersWin) {
            printRoundHeader();
            displayBoard();
            respawnHeroes();
            heroesPhase();
            cleanupDeadMonsters();
            if (heroesWin || monstersWin) break;

            monstersPhase();
            if (heroesWin || monstersWin) break;

            endOfRoundRecovery();
            if (round % SPAWN_INTERVAL == 0) {
                spawnMonsterWave();
            }
            round++;
        }

        if (heroesWin) {
            System.out.println(Color.win("Heroes reached the monsters' Nexus. Victory!"));
        } else {
            System.out.println(Color.lose("A monster reached the heroes' Nexus. Defeat."));
        }
    }

    private void printRoundHeader() {
        System.out.println();
        System.out.println(Color.info("==== ROUND " + round + " ===="));
    }

    private void heroesPhase() {
        System.out.println(Color.hero("Heroes' turn"));
        for (HeroUnit hu : heroes) {
            if (!hu.hero.isAlive()) {
                System.out.println(hu.hero.getName() + " is down and will respawn next round.");
                continue;
            }

            while (true) {
                System.out.println();
                System.out.println(Color.hero(hu.hero.getName()) + " at (" + hu.row + "," + hu.col + ") lane " + (hu.lane + 1));
                if (isOnHeroNexus(hu)) {
                    marketMenu(hu);
                }
                printHeroActions();
                int action = getIntInput(1, 9);
                boolean acted = performHeroAction(hu, action);
                if (acted) {
                    break;
                }
            }

            if (heroesWin || monstersWin) {
                return;
            }
        }
    }

    private void printHeroActions() {
        System.out.println("1.Move 2.Attack 3.Cast Spell 4.Use Potion 5.Equip 6.Teleport 7.Recall 8.Remove Obstacle 9.Pass");
    }

    private boolean performHeroAction(HeroUnit hu, int action) {
        switch (action) {
            case 1: return moveHero(hu);
            case 2: return heroAttack(hu);
            case 3: return heroCastSpell(hu);
            case 4: return heroUsePotion(hu);
            case 5: return heroEquip(hu);
            case 6: return heroTeleport(hu);
            case 7: return heroRecall(hu);
            case 8: return removeObstacle(hu);
            case 9:
                System.out.println(hu.hero.getName() + " passes.");
                return true;
            default:
                return false;
        }
    }

    private boolean moveHero(HeroUnit hu) {
        System.out.println("Move: 1.North 2.South 3.West 4.East");
        int dir = getIntInput(1, 4);
        int dr = dir == 1 ? -1 : dir == 2 ? 1 : 0;
        int dc = dir == 3 ? -1 : dir == 4 ? 1 : 0;

        int nr = hu.row + dr;
        int nc = hu.col + dc;

        if (!canHeroMoveTo(hu, nr, nc)) {
            System.out.println("Illegal move.");
            return false;
        }

        hu.row = nr;
        hu.col = nc;
        hu.lane = world.laneFromCol(nc);

        if (world.getSpace(hu.row, hu.col).isMonsterNexus()) {
            heroesWin = true;
        }
        return true;
    }

    private boolean canHeroMoveTo(HeroUnit hu, int row, int col) {
        if (!world.inBounds(row, col)) return false;
        Space dst = world.getSpace(row, col);
        if (!dst.canEnter()) return false;
        if (findAliveHeroAt(row, col) != null) return false;

        int lane = world.laneFromCol(col);
        for (MonsterUnit mu : monsters) {
            if (!mu.monster.isAlive()) continue;
            if (mu.lane == lane && row < mu.row) {
                return false;
            }
        }
        return true;
    }

    private boolean heroAttack(HeroUnit hu) {
        List<MonsterUnit> targets = monstersInRange(hu);
        if (targets.isEmpty()) {
            System.out.println("No monster in range.");
            return false;
        }

        MonsterUnit target = pickMonsterTarget(targets);
        double weaponDamage = hu.hero.getEquippedWeapon() == null ? 10.0 : hu.hero.getEquippedWeapon().getDamage();
        double str = effectiveStrength(hu);
        double base = weaponDamage + str * 0.1;

        if (target.monster.dodge()) {
            System.out.println(target.monster.getName() + " dodged.");
        } else {
            double damage = Math.max(0.0, base - target.monster.getDefense());
            target.monster.takeDamage(damage);
            System.out.println(hu.hero.getName() + " hit " + target.monster.getName() + " for " + String.format("%.1f", damage));
            if (!target.monster.isAlive()) {
                handleMonsterKilled(target);
            }
        }

        if (hu.hero.getEquippedWeapon() != null) {
            hu.hero.getEquippedWeapon().use();
            if (!hu.hero.getEquippedWeapon().isUsable()) {
                System.out.println("Weapon broke: " + hu.hero.getEquippedWeapon().getName());
                hu.hero.setGold(hu.hero.getGold());
                hu.hero.getInventory().removeItem(hu.hero.getEquippedWeapon());
                hu.hero.clearBrokenWeapon();
            }
        }
        return true;
    }

    private MonsterUnit pickMonsterTarget(List<MonsterUnit> targets) {
        for (int i = 0; i < targets.size(); i++) {
            MonsterUnit t = targets.get(i);
            System.out.println((i + 1) + ". " + t.monster.getName() + " HP:" + (int) t.monster.getHp() + " at (" + t.row + "," + t.col + ")");
        }
        return targets.get(getIntInput(1, targets.size()) - 1);
    }

    private boolean heroCastSpell(HeroUnit hu) {
        List<Spell> spells = hu.hero.getInventory().getItemsByType(Spell.class);
        if (spells.isEmpty()) {
            System.out.println("No spells available.");
            return false;
        }

        List<MonsterUnit> targets = monstersInRange(hu);
        if (targets.isEmpty()) {
            System.out.println("No monster in range.");
            return false;
        }

        for (int i = 0; i < spells.size(); i++) {
            Spell s = spells.get(i);
            System.out.println((i + 1) + ". " + s.getName() + " dmg:" + s.getDamage() + " mana:" + s.getManaCost() + " uses:" + s.getUsesRemaining());
        }
        Spell spell = spells.get(getIntInput(1, spells.size()) - 1);

        if (hu.hero.getMp() < spell.getManaCost()) {
            System.out.println("Not enough mana.");
            return false;
        }
        if (!spell.isUsable()) {
            System.out.println("Spell has no uses left.");
            hu.hero.getInventory().removeItem(spell);
            return false;
        }

        MonsterUnit target = pickMonsterTarget(targets);
        double dex = effectiveDexterity(hu);
        double base = spell.getDamage() + dex * 0.2;
        double damage = Math.max(0.0, base - target.monster.getDefense());

        hu.hero.setMp(hu.hero.getMp() - spell.getManaCost());
        spell.use();
        target.monster.takeDamage(damage);

        applySpellEffect(spell, target.monster);

        System.out.println(hu.hero.getName() + " cast " + spell.getName() + " on " + target.monster.getName() + " for " + String.format("%.1f", damage));

        if (!spell.isUsable()) {
            hu.hero.getInventory().removeItem(spell);
        }
        if (!target.monster.isAlive()) {
            handleMonsterKilled(target);
        }

        return true;
    }

    private void applySpellEffect(Spell spell, Monster monster) {
        if (spell instanceof FireSpell) {
            monster.setDefense(monster.getDefense() * 0.9);
        } else if (spell instanceof IceSpell) {
            monster.setBaseDamage(monster.getBaseDamage() * 0.9);
        } else if (spell instanceof LightningSpell) {
            monster.setDodgeChance(Math.max(0, monster.getDodgeChance() - 10));
        }
    }

    private boolean heroUsePotion(HeroUnit hu) {
        List<Potion> potions = hu.hero.getInventory().getItemsByType(Potion.class);
        if (potions.isEmpty()) {
            System.out.println("No potions available.");
            return false;
        }

        for (int i = 0; i < potions.size(); i++) {
            Potion p = potions.get(i);
            System.out.println((i + 1) + ". " + p.getName() + " effect:+" + p.getEffectAmount() + " uses:" + p.getUsesRemaining());
        }

        Potion potion = potions.get(getIntInput(1, potions.size()) - 1);
        hu.hero.getInventory().useItem(potion, hu.hero);
        return true;
    }

    private boolean heroEquip(HeroUnit hu) {
        System.out.println("1.Equip weapon 2.Equip armor");
        int choice = getIntInput(1, 2);

        if (choice == 1) {
            List<Weapon> weapons = hu.hero.getInventory().getItemsByType(Weapon.class);
            if (weapons.isEmpty()) {
                System.out.println("No weapons in inventory.");
                return false;
            }
            for (int i = 0; i < weapons.size(); i++) {
                System.out.println((i + 1) + ". " + weapons.get(i).getName() + " dmg:" + weapons.get(i).getDamage());
            }
            hu.hero.equipWeapon(weapons.get(getIntInput(1, weapons.size()) - 1));
            return true;
        }

        List<Armor> armors = hu.hero.getInventory().getItemsByType(Armor.class);
        if (armors.isEmpty()) {
            System.out.println("No armor in inventory.");
            return false;
        }
        for (int i = 0; i < armors.size(); i++) {
            System.out.println((i + 1) + ". " + armors.get(i).getName() + " def:" + armors.get(i).getDamageReduction());
        }
        hu.hero.equipArmor(armors.get(getIntInput(1, armors.size()) - 1));
        return true;
    }

    private boolean heroTeleport(HeroUnit hu) {
        List<HeroUnit> allies = new ArrayList<>();
        for (HeroUnit other : heroes) {
            if (other != hu && other.hero.isAlive() && other.lane != hu.lane) {
                allies.add(other);
            }
        }
        if (allies.isEmpty()) {
            System.out.println("No valid ally in another lane to teleport near.");
            return false;
        }

        System.out.println("Teleport near which ally?");
        for (int i = 0; i < allies.size(); i++) {
            HeroUnit a = allies.get(i);
            System.out.println((i + 1) + ". " + a.hero.getName() + " at (" + a.row + "," + a.col + ")");
        }
        HeroUnit ally = allies.get(getIntInput(1, allies.size()) - 1);

        List<int[]> options = new ArrayList<>();
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            int nr = ally.row + dr[i];
            int nc = ally.col + dc[i];
            if (!world.inBounds(nr, nc)) continue;
            if (!world.getSpace(nr, nc).canEnter()) continue;
            if (world.laneFromCol(nc) == hu.lane) continue;
            if (nr < ally.row) continue;
            if (findAliveHeroAt(nr, nc) != null) continue;
            int lane = world.laneFromCol(nc);
            boolean behindMonster = false;
            for (MonsterUnit mu : monsters) {
                if (!mu.monster.isAlive()) continue;
                if (mu.lane == lane && nr < mu.row) {
                    behindMonster = true;
                    break;
                }
            }
            if (!behindMonster) {
                options.add(new int[]{nr, nc});
            }
        }

        if (options.isEmpty()) {
            System.out.println("No legal teleport destination.");
            return false;
        }

        for (int i = 0; i < options.size(); i++) {
            int[] o = options.get(i);
            System.out.println((i + 1) + ". (" + o[0] + "," + o[1] + ")");
        }

        int[] chosen = options.get(getIntInput(1, options.size()) - 1);
        hu.row = chosen[0];
        hu.col = chosen[1];
        hu.lane = world.laneFromCol(hu.col);
        return true;
    }

    private boolean heroRecall(HeroUnit hu) {
        if (findAliveHeroAt(hu.spawnRow, hu.spawnCol) != null && (hu.row != hu.spawnRow || hu.col != hu.spawnCol)) {
            System.out.println("Spawn is occupied by another hero.");
            return false;
        }
        hu.row = hu.spawnRow;
        hu.col = hu.spawnCol;
        hu.lane = world.laneFromCol(hu.spawnCol);
        return true;
    }

    private boolean removeObstacle(HeroUnit hu) {
        System.out.println("Remove obstacle direction: 1.N 2.S 3.W 4.E");
        int dir = getIntInput(1, 4);
        int dr = dir == 1 ? -1 : dir == 2 ? 1 : 0;
        int dc = dir == 3 ? -1 : dir == 4 ? 1 : 0;
        int nr = hu.row + dr;
        int nc = hu.col + dc;
        if (!world.inBounds(nr, nc)) {
            System.out.println("Out of bounds.");
            return false;
        }
        if (!(world.getSpace(nr, nc) instanceof ObstacleSpace)) {
            System.out.println("No obstacle there.");
            return false;
        }
        world.clearObstacle(nr, nc);
        System.out.println("Obstacle removed.");
        return true;
    }

    private void marketMenu(HeroUnit hu) {
        System.out.println("At hero Nexus market. Open market now? (y/n)");
        String in = scanner.nextLine().trim().toLowerCase();
        if (!"y".equals(in)) return;

        boolean open = true;
        while (open) {
            System.out.println("1.Buy 2.Sell 3.Repair 4.Exit");
            int choice = getIntInput(1, 4);
            switch (choice) {
                case 1:
                    buyFromMarket(hu.hero);
                    break;
                case 2:
                    sellToMarket(hu.hero);
                    break;
                case 3:
                    repairItem(hu.hero);
                    break;
                default:
                    open = false;
            }
        }
    }

    private void buyFromMarket(Hero hero) {
        System.out.println("Category: 1.Weapons 2.Armor 3.Potions 4.Spells");
        int choice = getIntInput(1, 4);

        List<? extends Item> options;
        if (choice == 1) options = market.getWeaponsForLevel(hero.getLevel());
        else if (choice == 2) options = market.getArmorForLevel(hero.getLevel());
        else if (choice == 3) options = market.getPotionsForLevel(hero.getLevel());
        else options = market.getSpellsForLevel(hero.getLevel());

        if (options.isEmpty()) {
            System.out.println("No items available.");
            return;
        }

        for (int i = 0; i < options.size(); i++) {
            Item it = options.get(i);
            System.out.println((i + 1) + ". " + it.getName() + " price:" + it.getPrice() + " lvl:" + it.getLevel());
        }

        Item selected = options.get(getIntInput(1, options.size()) - 1);
        if (hero.getGold() < selected.getPrice()) {
            System.out.println("Not enough gold.");
            return;
        }

        hero.setGold(hero.getGold() - selected.getPrice());
        hero.getInventory().addItem(selected);
        System.out.println("Bought " + selected.getName());
    }

    private void sellToMarket(Hero hero) {
        List<Item> items = hero.getInventory().getItems();
        if (items.isEmpty()) {
            System.out.println("Inventory empty.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            System.out.println((i + 1) + ". " + it.getName() + " sell:" + (it.getPrice() / 2));
        }
        Item selected = items.get(getIntInput(1, items.size()) - 1);
        market.sellItem(hero, selected);
    }

    private void repairItem(Hero hero) {
        List<Item> items = hero.getInventory().getItems();
        List<Item> repairable = new ArrayList<>();
        for (Item it : items) {
            if (it.getUsesRemaining() < it.getMaxUses()) {
                repairable.add(it);
            }
        }

        if (repairable.isEmpty()) {
            System.out.println("Nothing to repair.");
            return;
        }

        for (int i = 0; i < repairable.size(); i++) {
            Item it = repairable.get(i);
            System.out.println((i + 1) + ". " + it.getName() + " cost:" + (it.getPrice() / 2));
        }

        Item selected = repairable.get(getIntInput(1, repairable.size()) - 1);
        int cost = selected.getPrice() / 2;
        if (hero.getGold() < cost) {
            System.out.println("Not enough gold.");
            return;
        }

        hero.setGold(hero.getGold() - cost);
        selected.repair();
    }

    private void monstersPhase() {
        System.out.println(Color.monster("Monsters' turn"));
        List<MonsterUnit> snapshot = new ArrayList<>(monsters);

        for (MonsterUnit mu : snapshot) {
            if (!mu.monster.isAlive()) continue;

            List<HeroUnit> targets = heroesInRange(mu);
            if (!targets.isEmpty()) {
                HeroUnit target = targets.get(random.nextInt(targets.size()));
                mu.monster.attack(target.hero);
                if (!target.hero.isAlive()) {
                    target.respawnNextRound = true;
                    target.row = -1;
                    target.col = -1;
                }
            } else {
                moveMonsterForward(mu);
            }

            if (mu.row == World.SIZE - 1 && world.getSpace(mu.row, mu.col).isHeroNexus()) {
                monstersWin = true;
                return;
            }
        }
    }

    private void moveMonsterForward(MonsterUnit mu) {
        int nr = mu.row + 1;
        int nc = mu.col;
        if (!world.inBounds(nr, nc)) return;
        if (!world.getSpace(nr, nc).canEnter()) return;
        if (findAliveMonsterAt(nr, nc) != null) return;

        for (HeroUnit hu : heroes) {
            if (!hu.hero.isAlive()) continue;
            if (hu.lane == mu.lane && nr > hu.row) {
                return;
            }
        }

        mu.row = nr;
    }

    private void endOfRoundRecovery() {
        for (HeroUnit hu : heroes) {
            if (!hu.hero.isAlive()) continue;
            double maxHp = hu.hero.getLevel() * 100.0;
            hu.hero.setHp(Math.min(maxHp, hu.hero.getHp() + maxHp * 0.10));
            hu.hero.setMp(hu.hero.getMp() + hu.hero.getMaxMp() * 0.10);
        }
    }

    private void respawnHeroes() {
        for (HeroUnit hu : heroes) {
            if (!hu.respawnNextRound) continue;
            hu.hero.setHp(hu.hero.getLevel() * 100.0);
            hu.hero.setMp(hu.hero.getMaxMp());
            hu.row = hu.spawnRow;
            hu.col = hu.spawnCol;
            hu.lane = world.laneFromCol(hu.col);
            hu.respawnNextRound = false;
            System.out.println(hu.hero.getName() + " respawned at the hero Nexus.");
        }
    }

    private void cleanupDeadMonsters() {
        monsters.removeIf(mu -> !mu.monster.isAlive());
    }

    private void handleMonsterKilled(MonsterUnit mu) {
        int lvl = mu.monster.getLevel();
        for (HeroUnit hu : heroes) {
            hu.hero.setGold(hu.hero.getGold() + 500.0 * lvl);
            hu.hero.addExp(2 * lvl);
            hu.hero.checkLevelUp();
        }
        System.out.println(mu.monster.getName() + " was defeated.");
    }

    private List<MonsterUnit> monstersInRange(HeroUnit hu) {
        List<MonsterUnit> result = new ArrayList<>();
        for (MonsterUnit mu : monsters) {
            if (!mu.monster.isAlive()) continue;
            if (Math.abs(mu.row - hu.row) <= 1 && Math.abs(mu.col - hu.col) <= 1) {
                result.add(mu);
            }
        }
        return result;
    }

    private List<HeroUnit> heroesInRange(MonsterUnit mu) {
        List<HeroUnit> result = new ArrayList<>();
        for (HeroUnit hu : heroes) {
            if (!hu.hero.isAlive()) continue;
            if (Math.abs(hu.row - mu.row) <= 1 && Math.abs(hu.col - mu.col) <= 1) {
                result.add(hu);
            }
        }
        return result;
    }

    private double effectiveStrength(HeroUnit hu) {
        Space s = world.getSpace(hu.row, hu.col);
        if (s instanceof KoulouSpace) {
            return hu.hero.getStrength() * (1.0 + TERRAIN_BONUS);
        }
        return hu.hero.getStrength();
    }

    private double effectiveDexterity(HeroUnit hu) {
        Space s = world.getSpace(hu.row, hu.col);
        if (s instanceof BushSpace) {
            return hu.hero.getDexterity() * (1.0 + TERRAIN_BONUS);
        }
        return hu.hero.getDexterity();
    }

    private HeroUnit findAliveHeroAt(int row, int col) {
        for (HeroUnit hu : heroes) {
            if (!hu.hero.isAlive()) continue;
            if (hu.row == row && hu.col == col) return hu;
        }
        return null;
    }

    private MonsterUnit findAliveMonsterAt(int row, int col) {
        for (MonsterUnit mu : monsters) {
            if (!mu.monster.isAlive()) continue;
            if (mu.row == row && mu.col == col) return mu;
        }
        return null;
    }

    private boolean isOnHeroNexus(HeroUnit hu) {
        if (!world.inBounds(hu.row, hu.col)) return false;
        return world.getSpace(hu.row, hu.col) instanceof NexusSpace && world.getSpace(hu.row, hu.col).isHeroNexus();
    }

    private void displayBoard() {
        System.out.println();
        for (int r = 0; r < World.SIZE; r++) {
            for (int c = 0; c < World.SIZE; c++) {
                HeroUnit h = findAliveHeroAt(r, c);
                MonsterUnit m = findAliveMonsterAt(r, c);

                if (h != null && m != null) {
                    System.out.print(Color.YELLOW + " @ " + Color.RESET);
                    continue;
                }
                if (h != null) {
                    System.out.print(Color.hero(" H "));
                    continue;
                }
                if (m != null) {
                    System.out.print(Color.monster(" M "));
                    continue;
                }

                Space s = world.getSpace(r, c);
                if (s instanceof ObstacleSpace) {
                    System.out.print(Color.muted(" O "));
                } else if (!s.canEnter()) {
                    System.out.print(Color.muted(" X "));
                } else if (s.isMonsterNexus()) {
                    System.out.print(Color.lose(" N "));
                } else if (s.isHeroNexus()) {
                    System.out.print(Color.market(" h "));
                } else if (s instanceof BushSpace) {
                    System.out.print(Color.BRIGHT_GREEN + " B " + Color.RESET);
                } else if (s instanceof CaveSpace) {
                    System.out.print(Color.CYAN + " C " + Color.RESET);
                } else if (s instanceof KoulouSpace) {
                    System.out.print(Color.YELLOW + " K " + Color.RESET);
                } else {
                    System.out.print(Color.WHITE + " . " + Color.RESET);
                }
            }
            System.out.println();
        }

        System.out.println("Legend: H hero, M monster, @ combat cell, N monster Nexus, h hero Nexus/market, X wall, O obstacle, B/C/K terrain");
        printTeamStatus();
    }

    private void printTeamStatus() {
        System.out.println();
        for (HeroUnit hu : heroes) {
            String pos = hu.hero.isAlive() ? "(" + hu.row + "," + hu.col + ")" : "DOWN";
            System.out.println(hu.hero.getName() + " | LVL:" + hu.hero.getLevel() + " | HP:" + (int) hu.hero.getHp() +
                    " | MP:" + String.format("%.0f", hu.hero.getMp()) + " | Gold:" + (int) hu.hero.getGold() + " | " + pos);
        }
    }

    private void printWelcome() {
        System.out.println(Color.BOLD + Color.CYAN + "=================" + Color.RESET);
        System.out.println(Color.BOLD + Color.CYAN + "LEGENDS OF VALOR" + Color.RESET);
        System.out.println(Color.BOLD + Color.CYAN + "=================" + Color.RESET);
    }

    private int getIntInput(int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                if (v >= min && v <= max) return v;
            } catch (Exception ignored) {
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }
}
