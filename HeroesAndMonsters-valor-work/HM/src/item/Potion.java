package src.item;
import java.util.List;
/**
 * Potion.java
 * Represents a single-use potion that increases one or more hero attributes.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Potion extends Item {

    private double effectAmount;
    private List<Attribute> affectedAttributes;

    public Potion(String name, int price, int level, double effectAmount, List<Attribute> affectedAttributes) {
        super(name, price, level, 1);
        this.effectAmount = effectAmount;
        this.affectedAttributes = affectedAttributes;
    }

    public double getEffectAmount() { return effectAmount; }
    public List<Attribute> getAffectedAttributes() { return affectedAttributes; }

    public String describe() {
    return "A potion that increases " + affectedAttributes + " by " + effectAmount + ".";
}

}