package src.entity;
import src.io.Color;
/**
 * Monster.java
 * Abstract base class for all monsters in the game.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public abstract class Monster extends LivingEntity {

    protected double baseDamage;
    protected double defense;
    protected int dodgeChance;

    public Monster(String name, int level, double baseDamage, double defense, int dodgeChance) {
        super(name, level * 100, level);
        //balancing damage at lower levels
        this.baseDamage = baseDamage * 0.3;
        this.defense = defense;
        this.dodgeChance = dodgeChance;
    }

    
      //Monster dodge is based on a raw dodgeChance value
    @Override
    public boolean dodge() {
        return Math.random() < dodgeChance * 0.01;
    }

    
    //Attacks a target combatant for baseDamage
    public void attack(Hero target) {
      //if the target eas unable to dodge
        if (!target.dodge()) {
            target.takeDamageWithDefense(baseDamage);
            System.out.println(Color.monster(name) + " attacked " + Color.hero(target.getName()) + " for " +  Color.damage(String.format("%.1f", baseDamage)) + " damage!");
        } else {
            System.out.println(target.getName() + " dodged " + name + "'s attack!");
        }
    }

    public double getBaseDamage() { return baseDamage; }
    public double getDefense() { return defense; }
    public int getDodgeChance() { return dodgeChance; }

    public void setBaseDamage(double baseDamage) { this.baseDamage = baseDamage; }
    public void setDefense(double defense) { this.defense = defense; }
    public void setDodgeChance(int dodgeChance) { this.dodgeChance = dodgeChance; }
}