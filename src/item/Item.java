package src.item;
/**
 * Item.java
 * Abstract base class for all items in the game.
 * @author Mofolaoluwarera Oladipo
 *
 */
public abstract class Item {

    protected String name;
    protected int price;
    protected int level;
    protected int usesRemaining;
    private int maxUses;
  
    public Item(String name, int price, int level, int usesRemaining) {
        this.name = name;
        this.price = price;
        this.level = level;
        this.usesRemaining = usesRemaining;
        this.maxUses = usesRemaining;
    }

    public boolean isUsable() {
        return usesRemaining > 0;
    }

    //uses an item and reduces number of uses 
    public void use() {
        if (!isUsable()) {
            System.out.println(name + " is broken and cannot be used!");
            return;
        }
        usesRemaining--;
    }

    //restores uses when called
    public void repair() {
    this.usesRemaining = maxUses;
    System.out.println(name + " has been fully repaired!");
    }

    
    public abstract String describe();
    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getLevel() { return level; }
    public int getUsesRemaining() { return usesRemaining; }
    public int getMaxUses() { return maxUses; }
}