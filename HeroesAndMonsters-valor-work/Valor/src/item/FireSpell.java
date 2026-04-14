package Valor.src.item;

/**
 * FireSpell.java
 * Fire spell item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class FireSpell extends Spell {

    public FireSpell(String name, int price, int level, double damage, double manaCost, int usesRemaining) {
        super(name, price, level, damage, manaCost, usesRemaining);
    }

    @Override
    public String describe() {
        return "Fire Spell | Damage: " + String.format("%.1f", damage) + " | Mana: " + manaCost + " | Uses: " + usesRemaining + "/" + maxUses;
    }
}
