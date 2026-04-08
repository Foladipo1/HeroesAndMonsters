package src.world;

/**
 * MarketSpace.java
 * A space that contains a market where heroes can buy and sell items.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class MarketSpace extends Space {

    private Market market;

    public MarketSpace(int row, int col) {
        super(row, col);
        this.market = new Market();
    }

    @Override
    public boolean canEnter() { return true; }

    @Override
    public char getSymbol() { return 'M'; }

    public Market getMarket() { return market; }
}