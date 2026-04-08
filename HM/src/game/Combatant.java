
/**
 * Combatant.java
 * Interface used to describe a combatant in this game.
 * 
 * @author Mofolaoluwarera Oladipo
 * 
 */
package src.game;


public interface Combatant {

    // Apply damage to this combatant.
    void takeDamage(double amount);

    // Returns true if this combatant successfully dodges an incoming attack.
    boolean dodge();

    // Returns true if this combatant still has HP > 0.
    boolean isAlive();

    String getName();

    int getLevel();
}