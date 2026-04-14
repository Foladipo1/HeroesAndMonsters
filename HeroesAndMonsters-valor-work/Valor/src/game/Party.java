package Valor.src.game;

import Valor.src.entity.Hero;
import Valor.src.io.Color;
import java.util.*;

/**
 * Party.java
 * Manages the party of heroes.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Party {

    private List<Hero> heroes;
    private int row;
    private int col;
    public static final int MAX_SIZE = 3;

    public Party(int row, int col) {
        this.heroes = new ArrayList<>();
        this.row = row;
        this.col = col;
    }

    public void addHero(Hero hero) {
        if (heroes.size() < MAX_SIZE) {
            heroes.add(hero);
        }
    }

    public void move(int newRow, int newCol) {
        this.row = newRow;
        this.col = newCol;
    }

    public void display() {
        System.out.println("\n=== PARTY INFO ===");
        for (Hero hero : heroes) {
            System.out.println(Color.hero(hero.getName()) + " | Level: " + hero.getLevel() + 
                    " | HP: " + (int)hero.getHp() + "/" + (hero.getLevel() * 100) +
                    " | MP: " + String.format("%.1f", hero.getMp()) +
                    " | Gold: " + Color.gold(String.format("%.1f", hero.getGold())));
            System.out.println("  Str: " + String.format("%.1f", hero.getStrength()) +
                    " | Dex: " + String.format("%.1f", hero.getDexterity()) +
                    " | Agi: " + String.format("%.1f", hero.getAgility()));
        }
    }

    public List<Hero> getHeroes() { return heroes; }
    public int getRow() { return row; }
    public int getCol() { return col; }
}
