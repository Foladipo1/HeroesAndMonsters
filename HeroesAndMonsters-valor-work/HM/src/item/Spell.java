
package src.item;
import src.entity.Monster;
/**
 * Spell.java
 * Abstract base class for all spells in the game.
 * @author Mofolaoluwarera Oladipo
 *
 */
public abstract class Spell extends Item {

    protected double damage;
    protected int manaCost;
    protected Attribute lingeringAttribute;

    public Spell(String name, int price, int level, double damage, int manaCost, Attribute lingeringAttribute) {
        super(name, price, level, 3);
        this.damage = damage;
        this.manaCost = manaCost;
        this.lingeringAttribute = lingeringAttribute;
    }

    //allows users with higher dexterity to ave more spell uses
    public void scaleUsesToDexterity(double dexterity) {
        this.usesRemaining = 3 + (int)(dexterity / 100);
    }

    //applies effect from spell 
    public abstract void applyLingeringEffect(Monster target);

    public double getDamage() { return damage; }
    public int getManaCost() { return manaCost; }
    public Attribute getLingeringAttribute() { return lingeringAttribute; }


    public String describe() {
    return "A spell dealing " + damage + " base damage, costs " + manaCost + " mana. Affects: " + lingeringAttribute + ".";
}
}