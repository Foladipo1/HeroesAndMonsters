package Valor.src.item;

/**
 * IceSpell.java
 * Ice spell item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class IceSpell extends Spell {

    public IceSpell(String name, int price, int level, double damage, double manaCost, int usesRemaining) {
        super(name, price, level, damage, manaCost, usesRemaining);
    }

    @Override
    public String describe() {
        return "Ice Spell | Damage: " + String.format("%.1f", damage) + " | Mana: " + manaCost + " | Uses: " + usesRemaining + "/" + maxUses;
    }
}
