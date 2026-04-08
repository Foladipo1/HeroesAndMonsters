package Valor.src.game;

import Valor.src.entity.BossMonster;
import Valor.src.io.Color;

/**
 * Level.java
 * Represents a level with a boss monster and level number.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Level {

    private int levelNumber;
    private int worldSize;
    private BossMonster boss;
    private Valor.src.world.World world;
    private boolean bossDefeated;

    public Level(int levelNumber, int worldSize, BossMonster boss) {
        this.levelNumber = levelNumber;
        this.worldSize = worldSize;
        this.boss = boss;
        this.world = new Valor.src.world.World(worldSize);
        this.bossDefeated = false;
    }

    public int getLevelNumber() { return levelNumber; }
    public BossMonster getBoss() { return boss; }
    public Valor.src.world.World getWorld() { return world; }
    public boolean isBossDefeated() { return bossDefeated; }
    public void setBossDefeated(boolean defeated) { this.bossDefeated = defeated; }
}
