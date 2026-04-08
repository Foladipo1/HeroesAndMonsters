package src.item;
import src.entity.Monster;
/**
 * LightningSpell.java
 * A lightning spell that reduces the target monster's dodge chance.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class LightningSpell extends Spell {

    public LightningSpell(String name, int price, int level, double damage, int manaCost) {
        super(name, price, level, damage, manaCost, Attribute.DODGE);
    }

    @Override
    public void applyLingeringEffect(Monster target) {
        double reduction = target.getDodgeChance() * 0.1;
        target.setDodgeChance((int)(target.getDodgeChance() - reduction));
        System.out.println(name + " reduced " + target.getName() + "'s dodge chance by " + reduction + "!");
    }
}
