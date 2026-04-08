package Valor.src.item;

/**
 * Spell.java
 * Abstract base class for all spell types in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public abstract class Spell extends Item {

    protected double damage;
    protected double manaCost;

    public Spell(String name, int price, int level, double damage, double manaCost, int usesRemaining) {
        super(name, price, level, usesRemaining);
        this.damage = damage;
        this.manaCost = manaCost;
    }

    public void scaleUsesToDexterity(double dexterity) {
        int scaled = (int)(usesRemaining * (1 + dexterity * 0.01));
        usesRemaining = scaled;
        maxUses = (int)(maxUses * (1 + dexterity * 0.01));
    }

    @Override
    public abstract String describe();

    public double getDamage() { return damage; }
    public double getManaCost() { return manaCost; }
}
