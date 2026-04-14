package Valor.src.world;

/**
 * InaccessibleSpace.java
 * Blocked space that cannot be entered in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class InaccessibleSpace extends Space {

    public InaccessibleSpace(int row, int col) {
        super(row, col, 'X');
    }

    @Override
    public boolean canEnter() {
        return false;
    }
}
