package Valor.src.entity;

/**
 * LivingEntity.java
 * Abstract base class for all living entities (heroes and monsters).
 *
 * @author Mofolaoluwarera Oladipo
 */
public abstract class LivingEntity {

    protected String name;
    protected double hp;
    protected int level;

    public LivingEntity(String name, double hp, int level) {
        this.name = name;
        this.hp = hp;
        this.level = level;
    }

    public void takeDamage(double amount) {
        hp -= amount;
        if (hp < 0) hp = 0;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public abstract boolean dodge();

    public String getName() { return name; }
    public double getHp() { return hp; }
    public int getLevel() { return level; }
    public void setHp(double hp) { this.hp = hp; }
    public void setLevel(int level) { this.level = level; }
}
