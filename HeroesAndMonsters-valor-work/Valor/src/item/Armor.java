package Valor.src.item;

/**
 * Armor.java
 * Armor item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Armor extends Item {

    private double damageReduction;

    public Armor(String name, int price, int level, double damageReduction, int usesRemaining) {
        super(name, price, level, usesRemaining);
        this.damageReduction = damageReduction;
    }

    @Override
    public String describe() {
        return "Armor | Reduction: " + String.format("%.1f", damageReduction) + " | Uses: " + usesRemaining + "/" + maxUses;
    }

    public double getDamageReduction() { return damageReduction; }
}
