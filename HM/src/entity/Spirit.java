/**
 * Spirit.java
 * Represents a Spirit monster.
 *
 * @author Mofolaoluwarera Oladipo
 */
package src.entity;
public class Spirit extends Monster {

    public Spirit(String name, int level, double baseDamage, double defense, int dodgeChance) {
        super(name, level, baseDamage, defense, dodgeChance);
        this.dodgeChance *= 1.10;
    }
}