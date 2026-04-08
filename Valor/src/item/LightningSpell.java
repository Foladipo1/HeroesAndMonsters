package Valor.src.item;

/**
 * LightningSpell.java
 * Lightning spell item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class LightningSpell extends Spell {

    public LightningSpell(String name, int price, int level, double damage, double manaCost, int usesRemaining) {
        super(name, price, level, damage, manaCost, usesRemaining);
    }

    @Override
    public String describe() {
        return "Lightning Spell | Damage: " + String.format("%.1f", damage) + " | Mana: " + manaCost + " | Uses: " + usesRemaining + "/" + maxUses;
    }
}
