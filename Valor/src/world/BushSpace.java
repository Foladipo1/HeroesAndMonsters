package Valor.src.world;

/**
 * Bush grants dexterity bonus while occupied by a hero.
 */
public class BushSpace extends Space {

    public BushSpace(int row, int col) {
        super(row, col, 'B');
    }

    @Override
    public boolean canEnter() {
        return true;
    }
}
