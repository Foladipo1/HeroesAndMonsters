package src.game;
import src.entity.BossMonster;
import src.world.World;

/**
 * Level.java
 * Represents a game level with its own world and boss monster.
 *
 * @author Mofolaoluwarera Oladipo
 *
 */
public class Level {

    private int levelNumber;
    private World world;
    private BossMonster boss;
    private boolean bossDefeated;

    public Level(int levelNumber, int worldSize, BossMonster boss) {
        this.levelNumber = levelNumber;
        this.world = new World(worldSize);
        this.boss = boss;
        this.bossDefeated = false;
        // place boss at bottom-right corner
        world.setBossCorner();
    }

    
    public int getLevelNumber() { return levelNumber; }
    public World getWorld() { return world; }
    public BossMonster getBoss() { return boss; }
    public boolean isBossDefeated() { return bossDefeated; }
    public void setBossDefeated(boolean defeated) { this.bossDefeated = defeated; }
}