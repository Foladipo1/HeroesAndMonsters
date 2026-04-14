package src.game;
import src.entity.Hero;
import java.util.ArrayList;
import java.util.List;
/**
 * Party.java
 * Represents the party of heroes moving through the world.
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Party {

    public static final int MAX_SIZE = 3;

    private List<Hero> heroes;
    private int row;
    private int col;

    public Party(int startRow, int startCol) {
        this.heroes = new ArrayList<>();
        this.row = startRow;
        this.col = startCol;
    }

    //adds a hero to party
    public boolean addHero(Hero hero) {
        if (heroes.size() >= MAX_SIZE) {
            System.out.println("Party is full! Maximum size is " + MAX_SIZE + ".");
            return false;
        }
        heroes.add(hero);
        System.out.println(hero.getName() + " joined the party!");
        return true;
    }

    public void removeHero(Hero hero) {
        heroes.remove(hero);
        System.out.println(hero.getName() + " left the party.");
    }

    //moves all heros to a positon 
    public void move(int newRow, int newCol) {
        this.row = newRow;
        this.col = newCol;
    }

    //display all curretn party members and thier conditon
    public void display() {
        System.out.println("=== Party ===");
        for (Hero hero : heroes) {
            System.out.println("Name: " + hero.getName() +
                    " | Class: " + hero.getClass().getSimpleName() +
                    " | Level: " + hero.getLevel() +
                    " | HP: " + String.format("%.1f", hero.getHp()) +
                    " | MP: " + String.format("%.1f", hero.getMp()) +
                    " | EXP: " + hero.getExp() +
                    " | Gold: " + String.format("%.1f", hero.getGold()));
        }
    }

    //checks if whole team is wiped 
    public boolean isWiped() {
        for (Hero hero : heroes) {
            if (hero.isAlive()) return false;
        }
        return true;
    }

    public List<Hero> getHeroes() { return heroes; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int size() { return heroes.size(); }
}