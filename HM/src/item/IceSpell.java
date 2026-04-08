package src.item;
import src.entity.Monster;
/**
 * IceSpell.java
 * An ice spell that reduces the target monster's base damage.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class IceSpell extends Spell {

    public IceSpell(String name, int price, int level, double damage, int manaCost) {
        super(name, price, level, damage, manaCost, Attribute.DAMAGE);
    }

    @Override
    public void applyLingeringEffect(Monster target) {
        double reduction = target.getBaseDamage() * 0.1;
        target.setBaseDamage(target.getBaseDamage() - reduction);
        System.out.println(name + " reduced " + target.getName() + "'s damage by " + reduction + "!");
    }
}