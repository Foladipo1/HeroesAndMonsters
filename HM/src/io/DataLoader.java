package src.io;
import src.entity.*;
import src.item.*;
import java.io.*;
import java.util.*;
/**
 * DataLoader.java
 * Utility class for loading game data from text files.
 * All methods are static — no instantiation needed.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class DataLoader {

private static final String RESOURCE_PATH = "resources/";

    private static List<String[]> readFile(String filename) {
        List<String[]> data = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(RESOURCE_PATH + filename))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    data.add(line.split("\\s+"));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading file: " + filename);
        }
        return data;
    }

    public static List<Warrior> loadWarriors() {
    List<Warrior> warriors = new ArrayList<>();
    List<Item> startingItems = new ArrayList<>();
    startingItems.add(new Weapon("Sword", 500, 1, 800, 1));
    for (String[] t : readFile("Warriors.txt")) {
        warriors.add(new Warrior(t[0], 1, Double.parseDouble(t[1]),
                Double.parseDouble(t[2]), Double.parseDouble(t[4]),
                Double.parseDouble(t[3]), Double.parseDouble(t[5]),
                Integer.parseInt(t[6]), new ArrayList<>(startingItems)));
    }
    return warriors;
}

  public static List<Sorcerer> loadSorcerers() {
      List<Sorcerer> sorcerers = new ArrayList<>();
      List<Spell> allSpells = new ArrayList<>();
      allSpells.addAll(loadFireSpells());
      allSpells.addAll(loadIceSpells());
      allSpells.addAll(loadLightningSpells());

      // filter level 1 spells only
      List<Spell> basicSpells = new ArrayList<>();
      for (Spell s : allSpells) {
          if (s.getLevel() == 1) basicSpells.add(s);
      }
      Collections.shuffle(basicSpells);

      for (String[] t : readFile("Sorcerers.txt")) {
          List<Item> startingItems = new ArrayList<>();
          // each sorcerer gets 2 random basic spells
          for (int i = 0; i < Math.min(2, basicSpells.size()); i++) {
              startingItems.add(basicSpells.get(i));
          }
          double dexterity = Double.parseDouble(t[4]);
          // scale spell uses to dexterity
          for (Item item : startingItems) {
              ((Spell) item).scaleUsesToDexterity(dexterity);
          }
          sorcerers.add(new Sorcerer(t[0], 1, Double.parseDouble(t[1]),
                  Double.parseDouble(t[2]), Double.parseDouble(t[4]),
                  Double.parseDouble(t[3]), Double.parseDouble(t[5]),
                  Integer.parseInt(t[6]), startingItems));
      }
      return sorcerers;
  }

  public static List<Paladin> loadPaladins() {
      List<Paladin> paladins = new ArrayList<>();
      List<Item> startingItems = new ArrayList<>();
      startingItems.add(new Weapon("Sword", 500, 1, 800, 1));
      for (String[] t : readFile("Paladins.txt")) {
          paladins.add(new Paladin(t[0], 1, Double.parseDouble(t[1]),
                  Double.parseDouble(t[2]), Double.parseDouble(t[4]),
                  Double.parseDouble(t[3]), Double.parseDouble(t[5]),
                  Integer.parseInt(t[6]), new ArrayList<>(startingItems)));
      }
      return paladins;
  }
    public static List<Dragon> loadDragons() {
        List<Dragon> dragons = new ArrayList<>();
        for (String[] t : readFile("Dragons.txt")) {
            // name, level, damage, defense, dodge
            dragons.add(new Dragon(t[0], Integer.parseInt(t[1]),
                    Double.parseDouble(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return dragons;
    }

    public static List<Exoskeleton> loadExoskeletons() {
        List<Exoskeleton> exoskeletons = new ArrayList<>();
        for (String[] t : readFile("Exoskeletons.txt")) {
            exoskeletons.add(new Exoskeleton(t[0], Integer.parseInt(t[1]),
                    Double.parseDouble(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return exoskeletons;
    }

    public static List<Spirit> loadSpirits() {
        List<Spirit> spirits = new ArrayList<>();
        for (String[] t : readFile("Spirits.txt")) {
            spirits.add(new Spirit(t[0], Integer.parseInt(t[1]),
                    Double.parseDouble(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return spirits;
    }

    public static List<Weapon> loadWeapons() {
        List<Weapon> weapons = new ArrayList<>();
        for (String[] t : readFile("Weaponry.txt")) {
            // name, cost, level, damage, hands
            weapons.add(new Weapon(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return weapons;
    }

    public static List<Armor> loadArmor() {
        List<Armor> armors = new ArrayList<>();
        for (String[] t : readFile("Armory.txt")) {
            // name, cost, level, damage reduction
            armors.add(new Armor(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]), Double.parseDouble(t[3])));
        }
        return armors;
    }

    public static List<Potion> loadPotions() {
        List<Potion> potions = new ArrayList<>();
        for (String[] t : readFile("Potions.txt")) {
            // name, cost, level, effect amount, attribute(s)
            List<Attribute> attrs = parseAttributes(t[4]);
            potions.add(new Potion(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]), Double.parseDouble(t[3]), attrs));
        }
        return potions;
    }

    public static List<FireSpell> loadFireSpells() {
        List<FireSpell> spells = new ArrayList<>();
        for (String[] t : readFile("FireSpells.txt")) {
            // name, cost, level, damage, mana cost
            spells.add(new FireSpell(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return spells;
    }

    public static List<IceSpell> loadIceSpells() {
        List<IceSpell> spells = new ArrayList<>();
        for (String[] t : readFile("IceSpells.txt")) {
            spells.add(new IceSpell(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return spells;
    }

    public static List<LightningSpell> loadLightningSpells() {
        List<LightningSpell> spells = new ArrayList<>();
        for (String[] t : readFile("LightningSpells.txt")) {
            spells.add(new LightningSpell(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]), Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return spells;
    }


    private static List<Attribute> parseAttributes(String raw) {
        List<Attribute> attrs = new ArrayList<>();
        if (raw.equalsIgnoreCase("All")) {
            attrs.add(Attribute.HP);
            attrs.add(Attribute.MP);
            attrs.add(Attribute.STRENGTH);
            attrs.add(Attribute.DEXTERITY);
            attrs.add(Attribute.AGILITY);
            return attrs;
        }
        for (String part : raw.split("/")) {
            switch (part.trim().toLowerCase()) {
                case "health": attrs.add(Attribute.HP); break;
                case "mana":   attrs.add(Attribute.MP); break;
                case "strength": attrs.add(Attribute.STRENGTH); break;
                case "dexterity": attrs.add(Attribute.DEXTERITY); break;
                case "agility": attrs.add(Attribute.AGILITY); break;
            }
        }
        return attrs;
    }
}
