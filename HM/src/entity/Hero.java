package src.entity;
import src.item.Item;
import src.item.Weapon;
import src.item.Armor;
import src.game.Inventory;
import java.util.List;

/**
 * Hero.java
 * Abstract base class for all heroes in the game.
 * Extends LivingEntity and adds hero-specific fields:
 * mp, strength, dexterity, agility, gold, exp,
 * equippedWeapon, equippedArmor, and inventory.
 * Each hero subclass (Warrior, Sorcerer, Paladin) must implement
 * applyFavoredBoosts() to define which stats get extra bonuses on level up.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public abstract class Hero extends LivingEntity {

    protected double mp;
    protected double strength;
    protected double dexterity;
    protected double agility;
    protected double gold;
    protected int exp;

    protected Weapon equippedWeapon;
    protected Armor equippedArmor;
    protected Inventory inventory;

    public Hero(String name, int level, double mp, double strength,
                double dexterity, double agility, double gold, int exp, List<Item> startingItems) {
        super(name, level * 100, level);
        this.mp = mp;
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

  //dodge chance is based on agility stat
    @Override
    public boolean dodge() {
        return Math.random() < agility * 0.00005;
    }

  //determines the damage the hero takes based on the armor they have on 
    public void takeDamageWithDefense(double amount) {
        double reduction = (equippedArmor != null) ? equippedArmor.getDamageReduction() : 0;
        double actualDamage = Math.max(0, amount - reduction);
        takeDamage(actualDamage);
    }

  // decides the increased stat boosts per class  
    protected abstract void applyFavoredBoosts();


    //levels up hero if they have enough exp
    public void checkLevelUp() {
        while (exp >= level * 10) {
            exp -= level * 10;
            level++;
            hp = level * 100;
            mp = mp * 1.1;
            strength *= 1.05;
            dexterity *= 1.05;
            agility *= 1.05;
            applyFavoredBoosts();
            System.out.println(name + " leveled up to level " + level + "!");
        }
    }

    //equips weapon and returns current held weapon to inventory
    public void equipWeapon(Weapon weapon) {
        if (this.equippedWeapon != null) {
            this.inventory.addItem(this.equippedWeapon);
            System.out.println(this.equippedWeapon.getName() + " returned to inventory.");
        }
        this.equippedWeapon = weapon;
        this.inventory.removeItem(weapon);
        System.out.println(name + " equipped " + weapon.getName() + "!");
    }


    //equipis armor and returns current held armor to inventory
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
    public double getStrength() { return strength; }
    public double getDexterity() { return dexterity; }
    public double getAgility() { return agility; }
    public double getGold() { return gold; }
    public int getExp() { return exp; }
    public Weapon getEquippedWeapon() { return equippedWeapon; }
    public Armor getEquippedArmor() { return equippedArmor; }
    public Inventory getInventory() { return inventory; }


    public void setMp(double mp) { this.mp = mp; }
    public void setStrength(double strength) { this.strength = strength; }
    public void setDexterity(double dexterity) { this.dexterity = dexterity; }
    public void setAgility(double agility) { this.agility = agility; }
    public void setGold(double gold) { this.gold = gold; }
    public void setExp(int exp) { this.exp = exp; }

    public void setEquippedWeapon(Weapon weapon) { this.equippedWeapon = weapon; }
}