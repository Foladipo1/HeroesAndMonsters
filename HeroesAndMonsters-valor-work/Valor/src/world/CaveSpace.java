package Valor.src.world;

/**
 * Cave grants agility bonus while occupied by a hero.
 */
public class CaveSpace extends Space {

    public CaveSpace(int row, int col) {
        super(row, col, 'C');
    }

    @Override
    public boolean canEnter() {
        return true;
    }
}
