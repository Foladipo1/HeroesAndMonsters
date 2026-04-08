package src.entity;
import src.item.Item;
import java.util.List;
/**
 * Sorcerer.java
 * Represents a Sorcerer hero.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Sorcerer extends Hero {


public Sorcerer(String name, int level, double mp, double strength,
                double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
    super(name, level, mp, strength, dexterity, agility, gold, exp, startingItems);
}

    @Override
    protected void applyFavoredBoosts() {
        dexterity *= 1.05;
        agility *= 1.05;
    }
}