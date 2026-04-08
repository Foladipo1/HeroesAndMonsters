/**
 * InaccessibleSpace.java
 * A space that heroes cannot enter.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
package src.world;
public class InaccessibleSpace extends Space {

    public InaccessibleSpace(int row, int col) {
        super(row, col);
    }

    @Override
    public boolean canEnter() { return false; }

    @Override
    public char getSymbol() { return 'X'; }
}