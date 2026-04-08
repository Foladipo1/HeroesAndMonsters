package src.game;
import src.entity.Hero;
import src.item.Item;
import src.item.Potion;
import java.util.ArrayList;
import java.util.List;
import src.item.*;
/**
 * Inventory.java
 * Manages a hero's collection of items.
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Inventory {
    private List<Item> items;

    public Inventory() {
        this.items = new ArrayList<>();
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    //uses an item and applies it's effect
    public void useItem(Item item, Hero hero) 
    {
        if (!items.contains(item)) {
            System.out.println("Item not in inventory!");
            return;
        }
        if (!item.isUsable()) {
            System.out.println(item.getName() + " has no uses remaining!");
            return;
        }
        item.use();
        applyEffect(item, hero);
        if (!item.isUsable()) {
            items.remove(item);
            System.out.println(item.getName() + " has been used up and removed from inventory.");
        }
    }

    //applies the effect of the used item to the hero
    private void applyEffect(Item item, Hero hero) 
    {
        if (item instanceof Potion) {
            Potion potion = (Potion) item;
            //gets all affected attributes for a specific potion
            for (Attribute attr : potion.getAffectedAttributes()) {
                switch (attr) {
                    case HP:       hero.setHp(hero.getHp() + potion.getEffectAmount()); break;
                    case MP:       hero.setMp(hero.getMp() + potion.getEffectAmount()); break;
                    case STRENGTH: hero.setStrength(hero.getStrength() + potion.getEffectAmount()); break;
                    case DEXTERITY:hero.setDexterity(hero.getDexterity() + potion.getEffectAmount()); break;
                    case AGILITY:  hero.setAgility(hero.getAgility() + potion.getEffectAmount()); break;
                    default: break;
                }
            }
            System.out.println(hero.getName() + " used " + item.getName() + "!");
        }
    }

    //Returns all items in the inventory.
    public List<Item> getItems() {
        return items;
    }

    // Returns items filtered by type uses generic type as there many types of items
    public <T extends Item> List<T> getItemsByType(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Item item : items) {
            if (type.isInstance(item)) {
                result.add(type.cast(item));
            }
        }
        return result;
    }

    //display current inventory
    public void display() {
        if (items.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }
        System.out.println("=== Inventory ===");
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ". " + item.getName() +
                    " | Level: " + item.getLevel() +
                    " | Uses: " + item.getUsesRemaining());
        }
    }

    public int count() { return items.size(); }
}