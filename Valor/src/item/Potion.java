package Valor.src.item;

/**
 * Potion.java
 * Potion item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Potion extends Item {

    private double effectAmount;

    public Potion(String name, int price, int level, double effectAmount, int usesRemaining) {
        super(name, price, level, usesRemaining);
        this.effectAmount = effectAmount;
    }

    @Override
    public String describe() {
        return "Potion | Effect: +" + String.format("%.1f", effectAmount) + " HP | Uses: " + usesRemaining + "/" + maxUses;
    }

    public double getEffectAmount() { return effectAmount; }
}
