package Valor.src.world;

import Valor.src.item.*;
import Valor.src.entity.Hero;
import java.util.*;

/**
 * Market.java
 * Market shop system for buying, selling, and repairing items.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Market {

    private List<Weapon> weapons;
    private List<Armor> armors;
    private List<Potion> potions;
    private List<Spell> spells;

    public Market() {
        this.weapons = new ArrayList<>();
        this.armors = new ArrayList<>();
        this.potions = new ArrayList<>();
        this.spells = new ArrayList<>();
    }

    public void stock(List<? extends Item> items) {
        for (Item item : items) {
            if (item instanceof Weapon) weapons.add((Weapon) item);
            else if (item instanceof Armor) armors.add((Armor) item);
            else if (item instanceof Potion) potions.add((Potion) item);
            else if (item instanceof Spell) spells.add((Spell) item);
        }
    }

    public List<Weapon> getWeaponsForLevel(int heroLevel) {
        List<Weapon> available = new ArrayList<>();
        for (Weapon w : weapons) {
            if (w.getLevel() <= heroLevel) available.add(w);
        }
        return available;
    }

    public List<Armor> getArmorForLevel(int heroLevel) {
        List<Armor> available = new ArrayList<>();
        for (Armor a : armors) {
            if (a.getLevel() <= heroLevel) available.add(a);
        }
        return available;
    }

    public List<Potion> getPotionsForLevel(int heroLevel) {
        List<Potion> available = new ArrayList<>();
        for (Potion p : potions) {
            if (p.getLevel() <= heroLevel) available.add(p);
        }
        return available;
    }

    public List<Spell> getSpellsForLevel(int heroLevel) {
        List<Spell> available = new ArrayList<>();
        for (Spell s : spells) {
            if (s.getLevel() <= heroLevel) available.add(s);
        }
        return available;
    }

    public void sellItem(Hero hero, Item item) {
        hero.setGold(hero.getGold() + item.getPrice() / 2);
        hero.getInventory().removeItem(item);
        System.out.println("Sold " + item.getName() + " for " + (item.getPrice() / 2) + " gold!");
    }
}
