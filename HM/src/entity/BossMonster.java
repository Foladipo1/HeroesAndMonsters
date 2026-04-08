
/**
 * BossMonster.java
 * Represents a powerful boss monster at the end of each level.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
package src.entity;


public class BossMonster extends Monster {

    private String title;

    public BossMonster(String name, String title, int level, double baseDamage,
            double defense, int dodgeChance) {
        super(name, level, baseDamage, defense, dodgeChance);
        this.title = title;
        this.baseDamage *= 2;
        this.defense *= 2;
        this.hp *= 3;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return title + " " + name;
    }
}