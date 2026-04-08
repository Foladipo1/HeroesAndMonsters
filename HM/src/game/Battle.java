package src.game;
import src.entity.*;
import src.item.*;
import java.util.*;
import src.io.Color;

/**
 * Battle.java
 * Manages a battle between the party of heroes and a group of monsters.
 * Handles turn-based combat, win/lose conditions, and rewards.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Battle {

    private List<Hero> heroes;
    private List<Monster> monsters;
    private Scanner scanner;
    private Random random;
    private boolean escaped = false;

    public Battle(List<Hero> heroes, List<Monster> monsters) {
        this.heroes = heroes;
        this.monsters = monsters;
        this.scanner = new Scanner(System.in);
        this.random = new Random();
    }

    
    //Runs the full battle loop until all heroes or all monsters are defeated or a hero can sucessfully run away
    public boolean run() {
        System.out.println("\n=== BATTLE BEGINS ===");
        //displays all combatants
        displayCombatants();


        // check all battle ending conditions
        while (hasAliveMember(heroes) && hasAliveMonster() && !escaped) {

          // heroes always go first   
          heroesPhase();


          // breaks if monsters have been defeated or heroes sucessfully run
          if (!hasAliveMonster() || escaped) break;

          //monsters go after heroes
          monstersPhase();

          //
          endOfRound();
      }


      if (escaped) {
          return true; 
      }
      
      //checks who won the battle
      if (hasAliveMember(heroes)) {
          System.out.println(Color.win("\n=== HEROES WIN! ==="));
          distributeRewards();
          return true;
      } else {
          System.out.println(Color.lose("\n=== MONSTERS WIN! GAME OVER ==="));
          return false;
      }
    }



    /*============================= */ 
    // Hero phase methods 
    /*============================= */ 
    
    //goes through all "alive" heroes and allows them to act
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

      //gets current heroes action and executes the helper for the action
      private void heroTurn(Hero hero) {
      System.out.println("\n" + hero.getName() + "'s turn:");
      System.out.println("1. Attack  2. Cast Spell  3. Use Potion  4. Equip Item  5. Show Info  6. Run Away");
      int choice = getIntInput(1, 6);

      switch (choice) {
          case 1: heroAttack(hero); break;
          case 2: heroCastSpell(hero); break;
          case 3: heroUsePotion(hero); break;
          case 4: heroEquipItem(hero); break;
          case 5:
              displayCombatants();
              heroTurn(hero);
              break;
          case 6: attemptEscape(); break;
      }
  }

    //performs an attack
    private void heroAttack(Hero hero) {
        if (hero.getEquippedWeapon() == null)
        {
            System.out.println(hero.getName() + " has no weapon equipped!");
            heroTurn(hero);
            return;
        }

        Monster target = pickMonsterTarget();
        if (target == null) {
          return;
        }

        //if the target wasn't able to dodge
        if (!target.dodge()) {
            //damage calc and balance
            double damage = (hero.getStrength() + hero.getEquippedWeapon().getDamage()) * 0.05;
            target.takeDamage(damage);
            hero.getEquippedWeapon().use();
            if (!hero.getEquippedWeapon().isUsable()) {
              System.out.println(Color.lose(hero.getEquippedWeapon().getName() + " has broken and cannot be used anymore!"));
              hero.getInventory().removeItem(hero.getEquippedWeapon());
              hero.setEquippedWeapon(null);
          }
            System.out.println(Color.BRIGHT_CYAN + hero.getName() + Color.RESET +
        " attacked " + Color.BRIGHT_RED + target.getName() + Color.RESET +
        " for " + Color.damage(String.format("%.1f", damage)) + " damage!");
            if (!target.isAlive()) {
              System.out.println(Color.lose("XX " + target.getName() + " has been defeated!"));            }
        } else {
           System.out.println(Color.YELLOW + target.getName() + " dodged " + hero.getName() + "'s attack!" + Color.RESET);
        }
    }


    //casts a spell, applies lingerign effect
    private void heroCastSpell(Hero hero) {
        List<Spell> spells = hero.getInventory().getItemsByType(Spell.class);
        if (spells.isEmpty()) {
            System.out.println(hero.getName() + " has no spells!");
            heroTurn(hero);
            return;
        }

        //see all inventory spells
        System.out.println("Choose a spell:");
        for (int i = 0; i < spells.size(); i++) {
            Spell s = spells.get(i);
            System.out.println((i + 1) + ". " + s.getName() +
                    " | Damage: " + s.getDamage() +
                    " | Mana Cost: " + s.getManaCost() +
                    " | Uses: " + s.getUsesRemaining());
        }


        int choice = getIntInput(1, spells.size()) - 1;
        Spell spell = spells.get(choice);

        //ensures hero has enough mana
        if (hero.getMp() < spell.getManaCost()) {
            System.out.println("Not enough mana!");
            heroTurn(hero);
            return;
        }

        //checks numUses
        if (!spell.isUsable()) {
            System.out.println(spell.getName() + " has no uses remaining!");
            heroTurn(hero);
            return;
        }

        Monster target = pickMonsterTarget();
        if (target == null) return;

        //does damage and applies effect
        if (!target.dodge()) {
            double damage = (spell.getDamage() + (hero.getDexterity() / 10000) * spell.getDamage()) * 0.1;           
            hero.setMp(hero.getMp() - spell.getManaCost());
            spell.use();
            spell.applyLingeringEffect(target);
            target.takeDamage(damage);
            System.out.println(Color.sorcerer(hero.getName()) +
        " cast " + Color.CYAN + spell.getName() + Color.RESET +
        " on " + Color.monster(target.getName()) +
        " for " + Color.damage(String.format("%.1f", damage)) + " damage!");
            if (!target.isAlive()) {
                System.out.println(target.getName() + " has been defeated!");
            }
        } else {
            System.out.println(target.getName() + " dodged " + spell.getName() + "!");
        }
    }

    // uses a potion and affects chosen attributes
    private void heroUsePotion(Hero hero) {
        List<Potion> potions = hero.getInventory().getItemsByType(Potion.class);
        if (potions.isEmpty()) {
            System.out.println(hero.getName() + " has no potions!");
            heroTurn(hero);
            return;
        }

        System.out.println("Choose a potion:");
        for (int i = 0; i < potions.size(); i++) {
            Potion p = potions.get(i);
            System.out.println((i + 1) + ". " + p.getName() +
                    " | Effect: +" + p.getEffectAmount() +
                    " | Attributes: " + p.getAffectedAttributes());
        }

        int choice = getIntInput(1, potions.size()) - 1;
        hero.getInventory().useItem(potions.get(choice), hero);
    }


    //allows here to equip item 
    private void heroEquipItem(Hero hero) {
        System.out.println("Equip: 1. Weapon  2. Armor");
        int choice = getIntInput(1, 2);

        if (choice == 1) {
            List<Weapon> weapons = hero.getInventory().getItemsByType(Weapon.class);
            if (weapons.isEmpty()) {
                System.out.println("No weapons in inventory!");
                return;
            }
            System.out.println("Choose a weapon:");
            for (int i = 0; i < weapons.size(); i++) {
                Weapon w = weapons.get(i);
                System.out.println((i + 1) + ". " + w.getName() +
                        " | Damage: " + w.getDamage() +
                        " | Hands: " + w.getHandsRequired());
            }
            hero.equipWeapon(weapons.get(getIntInput(1, weapons.size()) - 1));
        } else {
            List<Armor> armors = hero.getInventory().getItemsByType(Armor.class);
            if (armors.isEmpty()) {
                System.out.println("No armor in inventory!");
                return;
            }
            System.out.println("Choose armor:");
            for (int i = 0; i < armors.size(); i++) {
                Armor a = armors.get(i);
                System.out.println((i + 1) + ". " + a.getName() +
                        " | Reduction: " + a.getDamageReduction());
            }
            hero.equipArmor(armors.get(getIntInput(1, armors.size()) - 1));
        }
    }

    //attempts to esscape uses party agility and random chance
    private void attemptEscape() {
      double partyAgility = 0;
      for (Hero h : heroes) {
          if (h.isAlive()) partyAgility += h.getAgility();
      }

      double monsterDodge = 0;
      for (Monster m : monsters) {
          if (m.isAlive()) monsterDodge += m.getDodgeChance();
      }

      if (partyAgility > monsterDodge && Math.random() < 0.5) {
          System.out.println(Color.win("The party successfully escaped!"));
          escaped = true;
      } else {
          System.out.println(Color.lose("Escape failed! The monsters block your path!"));
      }
  }


    /*============================= */ 
    // Monsters Phase
    /*============================= */ 

    
    private void monstersPhase() {
        System.out.println("\n--- Monsters' Turn ---");
        for (Monster monster : monsters) {
            if (!monster.isAlive()) continue;

            List<Hero> aliveHeroes = new ArrayList<>();
            for (Hero h : heroes) {
                if (h.isAlive()) aliveHeroes.add(h);
            }

            if (aliveHeroes.isEmpty()) break;

            Hero target = aliveHeroes.get(random.nextInt(aliveHeroes.size()));
            monster.attack(target);

            if (!target.isAlive()) {
                System.out.println(target.getName() + " has fainted!");
            }
        }
    }


    //applies minor heals at the end of round
    private void endOfRound() {
        System.out.println("\n--- End of Round ---");
        for (Hero hero : heroes) {
            if (hero.isAlive()) {
                hero.setHp(hero.getHp() * 1.1);
                hero.setMp(hero.getMp() * 1.1);
                System.out.println(Color.heal("+" + hero.getName() + " regenerated HP and MP."));
            }
        }
    }


    /*============================= */ 
    // Rewards
    /*============================= */ 
   
   
    // rewards heroes with exp and gold and revives dead heroes
    private void distributeRewards() {
      // calculate average monster level
      int totalLevel = 0;
      for (Monster m : monsters) totalLevel += m.getLevel();
      int avgLevel = totalLevel / monsters.size();

      int totalExp = monsters.size() * 2 * avgLevel;

      for (Monster monster : monsters) {
          for (Hero hero : heroes) {
              if (hero.isAlive()) {
                  hero.setGold(hero.getGold() + monster.getLevel() * 100);
              }
          }
      }

      for (Hero hero : heroes) {
          // revive fainted heroes
          if (!hero.isAlive()) {
            //revives hero with half HP after battles
              hero.setHp(hero.getLevel() * 100 * 0.5);
              hero.setMp(hero.getMp() * 0.5);
              System.out.println(hero.getName() + " was revived with half HP and MP.");
          }
          hero.setExp(hero.getExp() + totalExp);
          System.out.println(hero.getName() + " gained " + totalExp + " experience!");
          hero.checkLevelUp();
      }
  }


    private Monster pickMonsterTarget() {
        List<Monster> alive = new ArrayList<>();
        for (Monster m : monsters) {
            if (m.isAlive()) alive.add(m);
        }

        if (alive.isEmpty()) return null;

        //displays target information
        System.out.println("Choose a target:");
        for (int i = 0; i < alive.size(); i++) {
            Monster m = alive.get(i);
            System.out.println((i + 1) + ". " + m.getName() +
                    " | HP: " + String.format("%.1f", m.getHp()) +
                    " | Level: " + m.getLevel());
        }
        return alive.get(getIntInput(1, alive.size()) - 1);
    }

    private boolean hasAliveMember(List<Hero> heroes) {
        for (Hero h : heroes) {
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


    //displays all current combatants and stats with colors
    private void displayCombatants() {
        System.out.println(Color.info("\n=== Heroes ==="));
        for (Hero h : heroes) {
            if (!h.isAlive()) {
                System.out.println(Color.muted(h.getName() + " [FAINTED]"));
                continue;
            }
            String nameColor = h instanceof Warrior ? Color.warrior(h.getName()) :
                              h instanceof Sorcerer ? Color.sorcerer(h.getName()) :
                              Color.paladin(h.getName());
            System.out.println(nameColor +
                Color.WHITE + " | HP: " + Color.BRIGHT_GREEN + String.format("%.1f", h.getHp()) +
                Color.WHITE + " | MP: " + Color.CYAN + String.format("%.1f", h.getMp()) +
                Color.WHITE + " | STR: " + Color.YELLOW + String.format("%.1f", h.getStrength()) +
                Color.WHITE + " | DEX: " + Color.YELLOW + String.format("%.1f", h.getDexterity()) +
                Color.WHITE + " | AGI: " + Color.YELLOW + String.format("%.1f", h.getAgility()) +
                Color.WHITE + " | Weapon: " + Color.YELLOW + (h.getEquippedWeapon() != null ? 
                    h.getEquippedWeapon().getName() + " (uses: " + h.getEquippedWeapon().getUsesRemaining() + ")" : "None") +
                Color.WHITE + " | Armor: " + Color.MAGENTA + (h.getEquippedArmor() != null ? 
                    h.getEquippedArmor().getName() + " (uses: " + h.getEquippedArmor().getUsesRemaining() + ")" : "None") +
                Color.RESET);
        }
        System.out.println(Color.info("\n=== Monsters ==="));
        for (Monster m : monsters) {
            if (m.isAlive()) {
                String nameColor = m instanceof Dragon ? Color.dragon(m.getName()) :
                                  m instanceof Exoskeleton ? Color.exo(m.getName()) :
                                  Color.spirit(m.getName());
                System.out.println(nameColor +
                        Color.WHITE + " | HP: " + Color.BRIGHT_RED + String.format("%.1f", m.getHp()) +
                        Color.WHITE + " | Dmg: " + Color.RED + m.getBaseDamage() +
                        Color.WHITE + " | Def: " + Color.YELLOW + m.getDefense() +
                        Color.WHITE + " | Dodge: " + Color.MAGENTA + m.getDodgeChance() + "%" +
                        Color.RESET);
            }
        }
    }

    //checks for valid int input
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