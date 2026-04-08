/**
 * Armor.java
 * Represents a piece of armor a hero can equip to reduce incoming damage.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
package src.item;
public class Armor extends Item {

    private double damageReduction;

    public Armor(String name, int price, int level, double damageReduction) {
        super(name, price, level, 20);
        this.damageReduction = damageReduction;
    }

    @Override
    public String describe() {
        return "Armor that reduces incoming damage by " + damageReduction + ".";
    }

    public double getDamageReduction() { return damageReduction; }
}