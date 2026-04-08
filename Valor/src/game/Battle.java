package Valor.src.game;

import Valor.src.entity.*;
import Valor.src.item.*;
import java.util.*;
import Valor.src.io.Color;

/**
 * Battle.java
 * Manages battles between heroes and monsters.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Battle {

    private List<Hero> heroes;
    private List<Monster> monsters;
    private Scanner scanner;
    private Random random;
    private boolean escaped;

    public Battle(List<Hero> heroes, List<Monster> monsters) {
        this.heroes = heroes;
        this.monsters = monsters;
        this.scanner = new Scanner(System.in);
        this.random = new Random();
        this.escaped = false;
    }

    public boolean run() {
        System.out.println("\n=== BATTLE BEGINS ===");
        displayCombatants();

        while (hasAliveMember(heroes) && hasAliveMonster() && !escaped) {
            heroesPhase();
            if (!hasAliveMonster() || escaped) break;
            monstersPhase();
            endOfRound();
        }

        if (escaped) return true;

        if (hasAliveMember(heroes)) {
            System.out.println(Color.win("\n=== HEROES WIN! ==="));
            distributeRewards();
            return true;
        } else {
            System.out.println(Color.lose("\n=== MONSTERS WIN! GAME OVER ==="));
            return false;
        }
    }

    private void heroesPhase() {
        System.out.println("\n--- Heroes' Turn ---");
        for (Hero hero : heroes) {
            if (escaped || !hasAliveMonster()) break;
            if (!hero.isAlive()) {
                System.out.println(Color.muted(hero.getName() + " has fainted and cannot act."));
                continue;
            }
            heroTurn(hero);
        }
    }

    private void heroTurn(Hero hero) {
        System.out.println("\n" + hero.getName() + "'s turn:");
        System.out.println("1. Attack  2. Cast Spell  3. Use Potion  4. Show Info  5. Run Away");
        int choice = getIntInput(1, 5);

        switch (choice) {
            case 1: heroAttack(hero); break;
            case 2: heroCastSpell(hero); break;
            case 3: heroUsePotion(hero); break;
            case 4: displayCombatants(); break;
            case 5: attemptEscape(); break;
        }
    }

    private void heroAttack(Hero hero) {
        List<Monster> alive = getAliveMonsters();
        if (alive.isEmpty()) return;

        System.out.println("Choose target:");
        for (int i = 0; i < alive.size(); i++) {
            System.out.println((i + 1) + ". " + alive.get(i).getName() + 
                    " | HP: " + (int)alive.get(i).getHp());
        }
        Monster target = alive.get(getIntInput(1, alive.size()) - 1);

        double damage = hero.getEquippedWeapon() != null ? 
                        hero.getEquippedWeapon().getDamage() : 10;
        damage += hero.getStrength() * 0.1;

        if (!target.dodge()) {
            target.takeDamage(damage - target.getDefense());
            System.out.println(Color.hero(hero.getName()) + " attacked " + Color.monster(target.getName()) + 
                    " for " + Color.damage(String.format("%.1f", damage)) + " damage!");
        } else {
            System.out.println(Color.monster(target.getName()) + " dodged!");
        }

        if (hero.getEquippedWeapon() != null) {
            hero.getEquippedWeapon().use();
        }
    }

    private void heroCastSpell(Hero hero) {
        List<Spell> spells = hero.getInventory().getItemsByType(Spell.class);
        if (spells.isEmpty()) {
            System.out.println("No spells available!");
            return;
        }

        System.out.println("Choose spell:");
        for (int i = 0; i < spells.size(); i++) {
            System.out.println((i + 1) + ". " + spells.get(i).getName() + 
                    " | Damage: " + spells.get(i).getDamage() +
                    " | Mana: " + spells.get(i).getManaCost());
        }
        Spell spell = spells.get(getIntInput(1, spells.size()) - 1);

        if (hero.getMp() < spell.getManaCost()) {
            System.out.println("Not enough mana!");
            return;
        }

        List<Monster> alive = getAliveMonsters();
        System.out.println("Choose target:");
        for (int i = 0; i < alive.size(); i++) {
            System.out.println((i + 1) + ". " + alive.get(i).getName());
        }
        Monster target = alive.get(getIntInput(1, alive.size()) - 1);

        double damage = spell.getDamage() + hero.getDexterity() * 0.2;
        target.takeDamage(damage - target.getDefense());
        hero.setGold(hero.getGold() - spell.getManaCost());
        spell.use();

        System.out.println(Color.hero(hero.getName()) + " cast " + spell.getName() + 
                " on " + Color.monster(target.getName()) + " for " + 
                Color.damage(String.format("%.1f", damage)) + " damage!");

        if (!spell.isUsable()) hero.getInventory().removeItem(spell);
    }

    private void heroUsePotion(Hero hero) {
        List<Potion> potions = hero.getInventory().getItemsByType(Potion.class);
        if (potions.isEmpty()) {
            System.out.println("No potions available!");
            return;
        }

        System.out.println("Choose potion:");
        for (int i = 0; i < potions.size(); i++) {
            System.out.println((i + 1) + ". " + potions.get(i).getName() + 
                    " | Restores: " + potions.get(i).getEffectAmount());
        }
        Potion potion = potions.get(getIntInput(1, potions.size()) - 1);

        hero.getInventory().useItem(potion, hero);
    }

    private void attemptEscape() {
        if (random.nextDouble() < 0.5) {
            System.out.println("Successfully escaped!");
            escaped = true;
        } else {
            System.out.println("Escape failed!");
        }
    }

    private void monstersPhase() {
        System.out.println("\n--- Monsters' Turn ---");
        for (Monster monster : monsters) {
            if (!hasAliveMember(heroes)) break;
            if (!monster.isAlive()) continue;

            List<Hero> alive = getAliveHeroes();
            Hero target = alive.get(random.nextInt(alive.size()));
            monster.attack(target);
        }
    }

    private void endOfRound() {
        System.out.println("\n--- End of Round ---");
    }

    private void displayCombatants() {
        System.out.println("\n=== Combatants ===");
        System.out.println("Heroes:");
        for (Hero h : getAliveHeroes()) {
            System.out.println("  " + Color.hero(h.getName()) + " | HP: " + (int)h.getHp());
        }
        System.out.println("Monsters:");
        for (Monster m : getAliveMonsters()) {
            System.out.println("  " + Color.monster(m.getName()) + " | HP: " + (int)m.getHp());
        }
    }

    private void distributeRewards() {
        for (Hero hero : heroes) {
            if (hero.isAlive()) {
                int expGain = 50;
                hero.addExp(expGain);
                hero.checkLevelUp();
            }
        }
    }

    private List<Hero> getAliveHeroes() {
        List<Hero> alive = new ArrayList<>();
        for (Hero h : heroes) {
            if (h.isAlive()) alive.add(h);
        }
        return alive;
    }

    private List<Monster> getAliveMonsters() {
        List<Monster> alive = new ArrayList<>();
        for (Monster m : monsters) {
            if (m.isAlive()) alive.add(m);
        }
        return alive;
    }

    private boolean hasAliveMember(List<Hero> members) {
        for (Hero h : members) {
            if (h.isAlive()) return true;
        }
        return false;
    }

    private boolean hasAliveMonster() {
        for (Monster m : monsters) {
            if (m.isAlive()) return true;
        }
        return false;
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
