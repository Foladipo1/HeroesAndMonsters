package src.entity;
import src.game.Combatant; 
/**
 * LivingEntity.java
 * Abstract base class for all living entities in the game (Heroes and Monsters).
 * @author Mofolaoluwarera Oladipo
 *
 */
public abstract class LivingEntity implements Combatant {

    protected String name;
    protected double hp;
    protected int level;

    public LivingEntity(String name, double hp, int level) {
        this.name = name;
        this.hp = hp;
        this.level = level;
    }

    @Override
    public void takeDamage(double amount) {
        this.hp -= amount;
        if (this.hp < 0) this.hp = 0;
    }

    @Override
    public boolean isAlive() {
        return this.hp > 0;
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getLevel() { return level; }

    public double getHp() { return hp; }

    public void setHp(double hp) { this.hp = hp; }
}