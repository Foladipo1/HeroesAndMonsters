package Valor.src.world;

/**
 * CommonSpace.java
 * Accessible space where battles can occur in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class CommonSpace extends Space {

    public CommonSpace(int row, int col) {
        super(row, col, 'P');
    }

    @Override
    public boolean canEnter() {
        return true;
    }
}
