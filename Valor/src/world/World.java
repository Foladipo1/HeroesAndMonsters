package Valor.src.world;

import java.util.*;
import Valor.src.io.Color;

/**
 * World.java
 * Represents the game world as a square grid of spaces.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class World {

    private Space[][] grid;
    private int size;

    public World(int size) {
        this.size = size;
        generateGrid();
    }

    private void generateGrid() {
        do {
            placeSpaces();
        } while (!isBossReachable());
    }

    private void placeSpaces() {
        grid = new Space[size][size];
        int total = size * size;

        int numInaccessible = (int)(total * 0.20);
        int numMarket = (int)(total * 0.30);
        int numCommon = total - numInaccessible - numMarket;

        List<String> types = new ArrayList<>();
        for (int i = 0; i < numInaccessible; i++) types.add("I");
        for (int i = 0; i < numMarket; i++) types.add("M");
        for (int i = 0; i < numCommon; i++) types.add("C");

        Collections.shuffle(types);

        int index = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                String type = types.get(index++);
                if (type.equals("I")) grid[r][c] = new InaccessibleSpace(r, c);
                else if (type.equals("M")) grid[r][c] = new MarketSpace(r, c);
                else grid[r][c] = new CommonSpace(r, c);
            }
        }

        grid[0][0] = new CommonSpace(0, 0);
        if (!grid[0][1].canEnter() && !grid[1][0].canEnter()) {
            grid[0][1] = new CommonSpace(0, 1);
        }
    }

    private boolean isBossReachable() {
        boolean[][] visited = new boolean[size][size];
        return dfs(0, 0, visited);
    }

    private boolean dfs(int r, int c, boolean[][] visited) {
        if (r < 0 || r >= size || c < 0 || c >= size || visited[r][c] || !grid[r][c].canEnter()) return false;
        if (r == size - 1 && c == size - 1) return true;

        visited[r][c] = true;
        return dfs(r + 1, c, visited) || dfs(r - 1, c, visited) || 
               dfs(r, c + 1, visited) || dfs(r, c - 1, visited);
    }

    public boolean isValidMove(int row, int col) {
        if (row < 0 || row >= size || col < 0 || col >= size) return false;
        return grid[row][col].canEnter();
    }

    public Space getSpace(int row, int col) {
        return grid[row][col];
    }

    public void display(int partyRow, int partyCol) {
        System.out.println();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (r == partyRow && c == partyCol) System.out.print(Color.hero("[H]"));
                else if (r == size - 1 && c == size - 1) System.out.print(Color.lose(" B "));
                else if (grid[r][c] instanceof MarketSpace) System.out.print(Color.market(" $ "));
                else if (grid[r][c] instanceof InaccessibleSpace) System.out.print(Color.muted(" X "));
                else System.out.print(Color.BRIGHT_GREEN + " · " + Color.RESET);
            }
            System.out.println();
        }
    }

    public int getSize() { return size; }
}
