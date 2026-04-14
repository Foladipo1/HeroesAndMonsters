package src.world;
import java.util.*;
import src.io.Color;

/**
 * World.java
 * Represents the game world as a square grid of spaces.
 * @author Mofolaoluwarera Oladipo
 *
 */
public class World {

    private Space[][] grid;
    private int size;

    public World(int size) {
        this.size = size;
        generateGrid();
    }

    //generates grid and ensures boss is reachable 
    private void generateGrid() {
    do {
        placeSpaces();
    } while (!isBossReachable());
    }




    // generates the grids randomly 
    private void placeSpaces() {
        grid = new Space[size][size];
        int total = size * size;

        //get numbers of different tiles
        int numInaccessible = (int)(total * 0.20);
        int numMarket       = (int)(total * 0.30);
        int numCommon       = total - numInaccessible - numMarket;

        // creates a list of all the types for randomization
        List<String> types = new ArrayList<>();
        for (int i = 0; i < numInaccessible; i++) types.add("I");
        for (int i = 0; i < numMarket; i++)      types.add("M");
        for (int i = 0; i < numCommon; i++)       types.add("C");

        //shuffles to randomize
        Collections.shuffle(types);


        int index = 0;
        //fill up grid wtih shuffled order 
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                String type = types.get(index++);
                if (type.equals("I")) 
                  {grid[r][c] = new InaccessibleSpace(r, c);}
                else if (type.equals("M"))
                   {grid[r][c] = new MarketSpace(r, c);}
                else                       
                  {grid[r][c] = new CommonSpace(r, c);}
            }
        }

    //ensures heroes start at commonspace and aren't blocked off at beginning
    grid[0][0] = new CommonSpace(0, 0);
    if (!grid[0][1].canEnter() && !grid[1][0].canEnter()) {
        grid[0][1] = new CommonSpace(0, 1);
    }
    }

    //ensures the postion is valid 
    public boolean isValidMove(int row, int col) {
        if (row < 0 || row >= size || col < 0 || col >= size) return false;
        return grid[row][col].canEnter();
    }

    public Space getSpace(int row, int col) {
        return grid[row][col];
    }

    
    //Displays the world grid 
  public void display(int partyRow, int partyCol) {
      System.out.println();
      for (int r = 0; r < size; r++) {
          for (int c = 0; c < size; c++) {
              if (r == partyRow && c == partyCol) {
                  System.out.print(Color.hero("[H]"));
              } else if (r == size-1 && c == size-1) {
                  System.out.print(Color.lose(" B "));
              } else if (grid[r][c] instanceof MarketSpace) {
                  System.out.print(Color.market(" $ "));
              } else if (grid[r][c] instanceof InaccessibleSpace) {
                  System.out.print(Color.muted(" X "));
              } else {
                  System.out.print(Color.BRIGHT_GREEN + " · " + Color.RESET);
              }
          }
          System.out.println();
      }

      System.out.println();
      System.out.println(Color.hero(" [H] ") + "=You  " +
                        Color.lose(" B ") + "=Boss  " +
                        Color.market(" $ ") + "=Market  " +
                        Color.BRIGHT_GREEN + " · " + Color.RESET + "=Common  " +
                        Color.muted(" X ") + "=Blocked");
  }

    public int getSize() {
       return size;
       }


    //Uses BFS to check if Boss is reachable
  private boolean isBossReachable() {
      boolean[][] visited = new boolean[size][size];
      Queue<int[]> queue = new LinkedList<>();
      queue.add(new int[]{0, 0});
      visited[0][0] = true;

      int[] dRow = {-1, 1, 0, 0};
      int[] dCol = {0, 0, -1, 1};

      while (!queue.isEmpty()) {
          int[] curr = queue.poll();
          int r = curr[0], c = curr[1];

          if (r == size - 1 && c == size - 1) return true;

          for (int d = 0; d < 4; d++) {
              int nr = r + dRow[d];
              int nc = c + dCol[d];
              if (nr >= 0 && nr < size && nc >= 0 && nc < size 
                      && !visited[nr][nc] && grid[nr][nc].canEnter()) {
                  visited[nr][nc] = true;
                  queue.add(new int[]{nr, nc});
              }
          }
      }
      return false;
  }

  //ensures boss is at bottom corner 
  public void setBossCorner() {
    grid[size-1][size-1] = new CommonSpace(size-1, size-1);
  }
}