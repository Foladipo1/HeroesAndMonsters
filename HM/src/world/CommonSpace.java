/**
 * CommonSpace.java
 * A space where heroes can move and battles can occur.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
package src.world;
public class CommonSpace extends Space {

    public CommonSpace(int row, int col) {
        super(row, col);
    }

    @Override
    public boolean canEnter() { return true; }

    @Override
    public char getSymbol() { return 'C'; }
}