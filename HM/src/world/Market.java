package src.world;
import src.item.*;
import src.entity.Hero;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import src.io.Color;
/**
 * Market.java
 * Represents a market where heroes can buy and sell items. *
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

    public void stock(List<Item> allItems) {
        weapons.clear();
        armors.clear();
        potions.clear();
        spells.clear();

        for (Item item : allItems) {
            if (item instanceof Potion) {
                potions.add((Potion) item); // all potions always stocked
            } 
            // randomly add weapons, armor and spells to the store for better balance
            else if (item instanceof Weapon && Math.random() < 0.6) {
                weapons.add((Weapon) item);
            } else if (item instanceof Armor && Math.random() < 0.6) {
                armors.add((Armor) item);
            } else if (item instanceof Spell && Math.random() < 0.6) {
                spells.add((Spell) item);
            }
        }

        // sort each category by level ascending
        weapons.sort(Comparator.comparingInt(Item::getLevel));
        armors.sort(Comparator.comparingInt(Item::getLevel));
        potions.sort(Comparator.comparingInt(Item::getLevel));
        spells.sort(Comparator.comparingInt(Item::getLevel));
    }

    //ensures heroes only see weapons they can buy at current lebel
    public List<Weapon> getWeaponsForLevel(int heroLevel) {
        List<Weapon> result = new ArrayList<>();
        for (Weapon w : weapons) if (w.getLevel() <= heroLevel) result.add(w);
        return result;
    }

    // same idea for armor
    public List<Armor> getArmorForLevel(int heroLevel) {
        List<Armor> result = new ArrayList<>();
        for (Armor a : armors) if (a.getLevel() <= heroLevel) result.add(a);
        return result;
    }

    //same idea for potions
    public List<Potion> getPotionsForLevel(int heroLevel) {
        List<Potion> result = new ArrayList<>();
        for (Potion p : potions)
             if (p.getLevel() <= heroLevel) result.add(p);
        return result;
    }

    public List<Spell> getSpellsForLevel(int heroLevel) {
        List<Spell> result = new ArrayList<>();
        for (Spell s : spells) if (s.getLevel() <= heroLevel) result.add(s);
        return result;
    }

    public void sellItem(Hero hero, Item item) {
        if (!hero.getInventory().getItems().contains(item)) {
            System.out.println(hero.getName() + " does not have " + item.getName());
            return;
        }
        int sellPrice = item.getPrice() / 2;
        hero.setGold(hero.getGold() + sellPrice);
        hero.getInventory().removeItem(item);

        // return to correct list
        if (item instanceof Weapon) weapons.add((Weapon) item);
        else if (item instanceof Armor) armors.add((Armor) item);
        else if (item instanceof Potion) potions.add((Potion) item);
        else if (item instanceof Spell) spells.add((Spell) item);

        System.out.println(Color.gold(hero.getName() + " sold " + item.getName() +
                " for " + sellPrice + " gold!"));
    }

    public List<Weapon> getWeapons() { return weapons; }
    public List<Armor> getArmors() { return armors; }
    public List<Potion> getPotions() { return potions; }
    public List<Spell> getSpells() { return spells; }
}