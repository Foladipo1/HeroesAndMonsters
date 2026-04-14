package Valor.src.entity;

import Valor.src.item.Item;
import java.util.List;

/**
 * Paladin.java
 * Paladin hero class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Paladin extends Hero {

    public Paladin(String name, int level, double mp, double strength,
                   double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
        super(name, level, mp, strength, dexterity, agility, gold, exp, startingItems);
    }

    @Override
    protected void applyFavoredBoosts() {
        strength *= 1.08;
        mp *= 1.05;
    }
}
