package Valor.src.game;

import Valor.src.item.*;
import Valor.src.entity.Hero;
import java.util.*;

/**
 * Inventory.java
 * Manages a hero's inventory of items.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Inventory {

    private List<Item> items;
    private static final int MAX_ITEMS = 20;

    public Inventory() {
        this.items = new ArrayList<>();
    }

    public void addItem(Item item) {
        if (items.size() < MAX_ITEMS) {
            items.add(item);
        } else {
            System.out.println("Inventory is full!");
        }
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public void display() {
        System.out.println("\n=== Inventory ===");
        if (items.isEmpty()) {
            System.out.println("Empty");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ". " + item.getName() + " | " + item.describe());
        }
    }

    public <T extends Item> List<T> getItemsByType(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Item item : items) {
            if (type.isInstance(item)) {
                result.add(type.cast(item));
            }
        }
        return result;
    }

    public void useItem(Item item, Hero hero) {
        if (item instanceof Potion) {
            Potion potion = (Potion) item;
            hero.setHp(Math.min(hero.getHp() + potion.getEffectAmount(), hero.getLevel() * 100));
            potion.use();
            if (!potion.isUsable()) removeItem(potion);
            System.out.println(hero.getName() + " used " + potion.getName() + "!");
        }
    }

    public List<Item> getItems() { return items; }
}
