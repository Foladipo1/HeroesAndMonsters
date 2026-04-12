package Valor.src.world;

/**
 * MarketSpace.java
 * Market space where heroes can buy/sell items in Legends of Valor.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class MarketSpace extends Space {

    private Market market;

    public MarketSpace(int row, int col) {
        super(row, col, 'M');
        this.market = new Market();
    }

    @Override
    public boolean canEnter() {
        return true;
    }

    @Override
    public boolean isMarket() {
        return true;
    }

    public Market getMarket() { return market; }
}
