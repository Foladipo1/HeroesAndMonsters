package Valor.src.entity;

/**
 * BossMonster.java
 * Boss monster class in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class BossMonster extends Monster {

    private String title;

    public BossMonster(String name, String title, int level, double baseDamage, double defense, int dodgeChance) {
        super(name, level, baseDamage, defense, dodgeChance);
        this.title = title;
    }

    public String getTitle() { return title; }
}
