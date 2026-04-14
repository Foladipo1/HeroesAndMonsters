package Valor.src.io;

import Valor.src.entity.*;
import Valor.src.item.*;
import java.io.*;
import java.util.*;

/**
 * DataLoader.java
 * Utility class for loading game data from text files.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class DataLoader {

    private static final String[] RESOURCE_PATHS = {"resources/", "Valor/resources/"};

    private static List<String[]> readFile(String filename) {
        List<String[]> data = new ArrayList<>();
        for (String base : RESOURCE_PATHS) {
            try (BufferedReader br = new BufferedReader(new FileReader(base + filename))) {
                br.readLine(); // skip header
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (!line.isEmpty()) {
                        data.add(line.split("\\s+"));
                    }
                }
                return data;
            } catch (IOException ignored) {
            }
        }
        System.out.println("Error loading file: " + filename);
        return data;
    }

    // Heroes: Name/mana/strength/agility/dexterity/starting money/starting experience
    // t[0]=name, t[1]=mana, t[2]=strength, t[3]=agility, t[4]=dexterity, t[5]=gold, t[6]=exp

    public static List<Warrior> loadWarriors() {
        List<Warrior> warriors = new ArrayList<>();
        List<Item> startingItems = new ArrayList<>();
        startingItems.add(new Weapon("Sword", 500, 1, 800, 1));
        for (String[] t : readFile("Warriors.txt")) {
            warriors.add(new Warrior(t[0], 1,
                    Double.parseDouble(t[1]),   // mana
                    Double.parseDouble(t[2]),   // strength
                    Double.parseDouble(t[4]),   // dexterity
                    Double.parseDouble(t[3]),   // agility
                    Double.parseDouble(t[5]),   // gold
                    Integer.parseInt(t[6]),     // exp
                    new ArrayList<>(startingItems)));
        }
        return warriors;
    }

    public static List<Sorcerer> loadSorcerers() {
        List<Sorcerer> sorcerers = new ArrayList<>();
        List<Spell> allSpells = new ArrayList<>();
        allSpells.addAll(loadFireSpells());
        allSpells.addAll(loadIceSpells());
        allSpells.addAll(loadLightningSpells());

        List<Spell> basicSpells = new ArrayList<>();
        for (Spell s : allSpells) {
            if (s.getLevel() == 1) basicSpells.add(s);
        }
        Collections.shuffle(basicSpells);

        for (String[] t : readFile("Sorcerers.txt")) {
            List<Item> startingItems = new ArrayList<>();
            for (int i = 0; i < Math.min(2, basicSpells.size()); i++) {
                startingItems.add(basicSpells.get(i));
            }
            double dexterity = Double.parseDouble(t[4]);
            for (Item item : startingItems) {
                ((Spell) item).scaleUsesToDexterity(dexterity);
            }
            sorcerers.add(new Sorcerer(t[0], 1,
                    Double.parseDouble(t[1]),   // mana
                    Double.parseDouble(t[2]),   // strength
                    Double.parseDouble(t[4]),   // dexterity
                    Double.parseDouble(t[3]),   // agility
                    Double.parseDouble(t[5]),   // gold
                    Integer.parseInt(t[6]),     // exp
                    startingItems));
        }
        return sorcerers;
    }

    public static List<Paladin> loadPaladins() {
        List<Paladin> paladins = new ArrayList<>();
        List<Item> startingItems = new ArrayList<>();
        startingItems.add(new Weapon("Sword", 500, 1, 800, 1));
        for (String[] t : readFile("Paladins.txt")) {
            paladins.add(new Paladin(t[0], 1,
                    Double.parseDouble(t[1]),   // mana
                    Double.parseDouble(t[2]),   // strength
                    Double.parseDouble(t[4]),   // dexterity
                    Double.parseDouble(t[3]),   // agility
                    Double.parseDouble(t[5]),   // gold
                    Integer.parseInt(t[6]),     // exp
                    new ArrayList<>(startingItems)));
        }
        return paladins;
    }

    // Monsters: Name/level/damage/defense/dodge chance
    // t[0]=name, t[1]=level, t[2]=damage, t[3]=defense, t[4]=dodgeChance

    public static List<Dragon> loadDragons() {
        List<Dragon> dragons = new ArrayList<>();
        for (String[] t : readFile("Dragons.txt")) {
            dragons.add(new Dragon(t[0], Integer.parseInt(t[1]),
                    Double.parseDouble(t[2]),
                    Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return dragons;
    }

    public static List<Exoskeleton> loadExoskeletons() {
        List<Exoskeleton> exoskeletons = new ArrayList<>();
        for (String[] t : readFile("Exoskeletons.txt")) {
            exoskeletons.add(new Exoskeleton(t[0], Integer.parseInt(t[1]),
                    Double.parseDouble(t[2]),
                    Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return exoskeletons;
    }

    public static List<Spirit> loadSpirits() {
        List<Spirit> spirits = new ArrayList<>();
        for (String[] t : readFile("Spirits.txt")) {
            spirits.add(new Spirit(t[0], Integer.parseInt(t[1]),
                    Double.parseDouble(t[2]),
                    Double.parseDouble(t[3]),
                    Integer.parseInt(t[4])));
        }
        return spirits;
    }

    // Items: Name/cost/level/value/[extra]
    // Armor: Name/cost/level/damageReduction — 4 columns, hardcode uses=1
    // Potions: Name/cost/level/effectAmount/attributeAffected — ignore t[4], hardcode uses=1
    // Weapons: Name/cost/level/damage/hands — 5 columns, hardcode uses=1
    // Spells: Name/cost/level/damage/manaCost — 5 columns, hardcode uses=3

    public static List<Weapon> loadWeapons() {
        List<Weapon> weapons = new ArrayList<>();
        for (String[] t : readFile("Weaponry.txt")) {
            weapons.add(new Weapon(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]),
                    Double.parseDouble(t[3]),
                    1)); // hardcoded uses
        }
        return weapons;
    }

    public static List<Armor> loadArmor() {
        List<Armor> armors = new ArrayList<>();
        for (String[] t : readFile("Armory.txt")) {
            armors.add(new Armor(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]),
                    Double.parseDouble(t[3]),
                    1)); // hardcoded uses
        }
        return armors;
    }

    public static List<Potion> loadPotions() {
        List<Potion> potions = new ArrayList<>();
        for (String[] t : readFile("Potions.txt")) {
            potions.add(new Potion(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]),
                    Double.parseDouble(t[3]),
                    1, t[4])); // hardcoded uses, t[4] is attribute name, ignored
        }
        return potions;
    }

    public static List<FireSpell> loadFireSpells() {
        List<FireSpell> spells = new ArrayList<>();
        for (String[] t : readFile("FireSpells.txt")) {
            spells.add(new FireSpell(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]),
                    Double.parseDouble(t[3]),
                    Double.parseDouble(t[4]),
                    3)); // hardcoded uses
        }
        return spells;
    }

    public static List<IceSpell> loadIceSpells() {
        List<IceSpell> spells = new ArrayList<>();
        for (String[] t : readFile("IceSpells.txt")) {
            spells.add(new IceSpell(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]),
                    Double.parseDouble(t[3]),
                    Double.parseDouble(t[4]),
                    3)); // hardcoded uses
        }
        return spells;
    }

    public static List<LightningSpell> loadLightningSpells() {
        List<LightningSpell> spells = new ArrayList<>();
        for (String[] t : readFile("LightningSpells.txt")) {
            spells.add(new LightningSpell(t[0], Integer.parseInt(t[1]),
                    Integer.parseInt(t[2]),
                    Double.parseDouble(t[3]),
                    Double.parseDouble(t[4]),
                    3)); // hardcoded uses
        }
        return spells;
    }
}