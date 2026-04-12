package Valor.src.world;

/**
 * Space.java
 * Abstract base class for all spaces in the world grid.
 *
 * @author Mofolaoluwarera Oladipo
 */
public abstract class Space {

    protected int row;
    protected int col;
    protected char symbol;

    public Space(int row, int col, char symbol) {
        this.row = row;
        this.col = col;
        this.symbol = symbol;
    }

    public abstract boolean canEnter();

    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getSymbol() { return symbol; }

    public boolean isHeroNexus() { return false; }
    public boolean isMonsterNexus() { return false; }
    public boolean isMarket() { return false; }
    public boolean isObstacle() { return false; }
}
