package Valor.src.world;

/**
 * Nexus cell for either heroes or monsters.
 */
public class NexusSpace extends Space {

    private final boolean heroNexus;

    public NexusSpace(int row, int col, boolean heroNexus) {
        super(row, col, heroNexus ? 'H' : 'N');
        this.heroNexus = heroNexus;
    }

    @Override
    public boolean canEnter() {
        return true;
    }

    @Override
    public boolean isHeroNexus() {
        return heroNexus;
    }

    @Override
    public boolean isMonsterNexus() {
        return !heroNexus;
    }

    @Override
    public boolean isMarket() {
        return heroNexus;
    }
}
