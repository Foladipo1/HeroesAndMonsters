
package src.item;

import src.entity.Monster;
/**
 * FireSpell.java
 * A fire spell that reduces the target monster's defense.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class FireSpell extends Spell {

    public FireSpell(String name, int price, int level, double damage, int manaCost) {
        super(name, price, level, damage, manaCost, Attribute.DEFENSE);
    }

    @Override
    public void applyLingeringEffect(Monster target) {
        double reduction = target.getDefense() * 0.1;
        target.setDefense(target.getDefense() - reduction);
        System.out.println(name + " reduced " + target.getName() + "'s defense by " + reduction + "!");
    }
}