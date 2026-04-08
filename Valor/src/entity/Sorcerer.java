package Valor.src.entity;

import Valor.src.item.Item;
import java.util.List;

/**
 * Sorcerer.java
 * Sorcerer hero class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Sorcerer extends Hero {

    public Sorcerer(String name, int level, double mp, double strength,
                    double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
        super(name, level, mp, strength, dexterity, agility, gold, exp, startingItems);
    }

    @Override
    protected void applyFavoredBoosts() {
        mp *= 1.1;
        dexterity *= 1.05;
    }
}
