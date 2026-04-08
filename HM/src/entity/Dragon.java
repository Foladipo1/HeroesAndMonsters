package src.entity;


/**
 * Dragon.java
 * Represents a Dragon monster. 
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Dragon extends Monster {

    public Dragon(String name, int level, double baseDamage, double defense, int dodgeChance) {
        super(name, level, baseDamage, defense, dodgeChance);
        this.baseDamage *= 1.10;
    }
}