package src.entity;

/**
 * Exoskeleton.java
 * Represents an Exoskeleton monster.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Exoskeleton extends Monster {

    public Exoskeleton(String name, int level, double baseDamage, double defense, int dodgeChance) {
        super(name, level, baseDamage, defense, dodgeChance);
        this.defense *= 1.10;
    }
}