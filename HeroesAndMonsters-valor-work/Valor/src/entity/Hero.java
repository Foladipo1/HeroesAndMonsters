package Valor.src.entity;

import Valor.src.item.Item;
import Valor.src.item.Weapon;
import Valor.src.item.Armor;
import Valor.src.game.Inventory;
import java.util.List;

/**
 * Hero.java
 * Abstract base class for all heroes in Legends of Valor.
 * Extends LivingEntity with hero-specific attributes.
 *
 * @author Mofolaoluwarera Oladipo
 */
public abstract class Hero extends LivingEntity {

    protected double mp;
    protected double maxMp;
    protected double strength;
    protected double dexterity;
    protected double agility;
    protected double gold;
    protected int exp;
    protected int index;

    protected Weapon equippedWeapon;
    protected Armor equippedArmor;
    protected Inventory inventory;

    public Hero(String name, int level, double mp, double strength,
                double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
        super(name, level * 100, level);
        this.mp = mp;
        this.maxMp = mp;
        this.strength = strength;
        this.dexterity = dexterity;
        this.agility = agility;
        this.gold = gold + 500;
        this.exp = exp;
        this.equippedWeapon = null;
        this.equippedArmor = null;
        this.inventory = new Inventory();
        for (Item item : startingItems) {
            this.inventory.addItem(item);
            if (item instanceof Weapon && this.equippedWeapon == null) {
                this.equippedWeapon = (Weapon) item;
            }
        }
    }

    @Override
    public boolean dodge() {
        return Math.random() < agility * 0.00005;
    }

    public void takeDamageWithDefense(double amount) {
        double reduction = (equippedArmor != null) ? equippedArmor.getDamageReduction() : 0;
        double actualDamage = Math.max(0, amount - reduction);
        takeDamage(actualDamage);
    }

    protected abstract void applyFavoredBoosts();

    public void checkLevelUp() {
        while (exp >= level * 10) {
            exp -= level * 10;
            level++;
            hp = level * 100;
            maxMp = maxMp * 1.1;
            mp = maxMp;
            strength *= 1.05;
            dexterity *= 1.05;
            agility *= 1.05;
            applyFavoredBoosts();
            System.out.println(name + " leveled up to level " + level + "!");
        }
    }

    public void equipWeapon(Weapon weapon) {
        if (this.equippedWeapon != null) {
            this.inventory.addItem(this.equippedWeapon);
            System.out.println(this.equippedWeapon.getName() + " returned to inventory.");
        }
        this.equippedWeapon = weapon;
        this.inventory.removeItem(weapon);
        System.out.println(name + " equipped " + weapon.getName() + "!");
    }

    public void equipArmor(Armor armor) {
        if (this.equippedArmor != null) {
            this.inventory.addItem(this.equippedArmor);
            System.out.println(this.equippedArmor.getName() + " returned to inventory.");
        }
        this.equippedArmor = armor;
        this.inventory.removeItem(armor);
        System.out.println(name + " equipped " + armor.getName() + "!");
    }

    public double getMp() { return mp; }
    public double getMaxMp() { return maxMp; }
    public double getStrength() { return strength; }
    public double getDexterity() { return dexterity; }
    public double getAgility() { return agility; }
    public double getGold() { return gold; }
    public int getExp() { return exp; }
    public void setGold(double gold) { this.gold = gold; }
    public void setMp(double mp) { this.mp = Math.max(0, Math.min(mp, maxMp)); }
    public void addExp(int exp) { this.exp += exp; }
    public Weapon getEquippedWeapon() { return equippedWeapon; }
    public Armor getEquippedArmor() { return equippedArmor; }
    public Inventory getInventory() { return inventory; }

    public void setStrength(double strength) { this.strength = strength; }
    public void setDexterity(double dexterity) { this.dexterity = dexterity; }
    public void setAgility(double agility) { this.agility = agility; }

    public void clearBrokenWeapon() {
        this.equippedWeapon = null;
    }
}
