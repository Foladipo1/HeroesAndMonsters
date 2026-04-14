package Valor.src.item;

/**
 * Potion.java
 * Potion item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Potion extends Item {

    private double effectAmount;
    private String attribute;

    public Potion(String name, int price, int level, double effectAmount, int usesRemaining, String attribute) {
        super(name, price, level, usesRemaining);
        this.effectAmount = effectAmount;
        this.attribute = attribute;
    }

    @Override
    public String describe() {
        return "Potion | Effect: +" + String.format("%.1f", effectAmount) + " " + attribute + " | Uses: " + usesRemaining + "/" + maxUses;
    }

    public String getAttribute() { return attribute; }
    public double getEffectAmount() { return effectAmount; }
}
