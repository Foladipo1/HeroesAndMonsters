package Valor.src.item;

/**
 * Weapon.java
 * Weapon item class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Weapon extends Item {

    private double damage;

    public Weapon(String name, int price, int level, double damage, int usesRemaining) {
        super(name, price, level, usesRemaining);
        this.damage = damage;
    }

    @Override
    public String describe() {
        return "Weapon | Damage: " + String.format("%.1f", damage) + " | Uses: " + usesRemaining + "/" + maxUses;
    }

    public double getDamage() { return damage; }
}
