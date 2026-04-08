package src.world;
/**
 * Space.java
 * Abstract base class for all spaces on the game grid.
 * @author Mofolaoluwarera Oladipo
 *
 */
public abstract class Space {

    protected int row;
    protected int col;

    public Space(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public abstract boolean canEnter();
    public abstract char getSymbol();

    public int getRow() { return row; }
    public int getCol() { return col; }
}