package src.entity;
import src.item.Item;
import java.util.List;
/**
 * Paladin.java
 * Represents a Paladin hero. 
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Paladin extends Hero {


public Paladin(String name, int level, double mp, double strength,
               double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
    super(name, level, mp, strength, dexterity, agility, gold, exp, startingItems);
}
    @Override
    protected void applyFavoredBoosts() {
        strength *= 1.05;
        dexterity *= 1.05;
    }
}