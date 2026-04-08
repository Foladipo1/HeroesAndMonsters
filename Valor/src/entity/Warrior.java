package Valor.src.entity;

import Valor.src.item.Item;
import java.util.List;

/**
 * Warrior.java
 * Warrior hero class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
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
