/**
 * Weapon.java
 * Represents a weapon item that a hero can equip and use to attack.
 * A weapon has a damage value and a number of hands required to wield it.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
package src.item;
public class Weapon extends Item {

    private double damage;
    private int handsRequired;

    public Weapon(String name, int price, int level, double damage, int handsRequired) {
        super(name, price, level, 20);
        this.damage = damage;
        this.handsRequired = handsRequired;
    }

    public double getDamage() { return damage; }
    public int getHandsRequired() { return handsRequired; }

    public String describe() {
    return "A weapon dealing " + damage + " base damage, requires " + handsRequired + " hand(s).";
}
}