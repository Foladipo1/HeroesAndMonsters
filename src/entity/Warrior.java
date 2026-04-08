package src.entity;
import src.item.Item;
import java.util.List;

/**
 * Warrior.java
 * Represents a Warrior hero.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Warrior extends Hero {

public Warrior(String name, int level, double mp, double strength,
               double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
    super(name, level, mp, strength, dexterity, agility, gold, exp, startingItems);
}

    @Override
    protected void applyFavoredBoosts() {
        strength *= 1.05;
        agility *= 1.05;
    }
}