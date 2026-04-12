package Valor.src.world;

/**
 * Koulou grants strength bonus while occupied by a hero.
 */
public class KoulouSpace extends Space {

    public KoulouSpace(int row, int col) {
        super(row, col, 'K');
    }

    @Override
    public boolean canEnter() {
        return true;
    }
}
