package Valor.src.world;

/**
 * Obstacle cells block movement until removed by a hero action.
 */
public class ObstacleSpace extends Space {

    public ObstacleSpace(int row, int col) {
        super(row, col, 'O');
    }

    @Override
    public boolean canEnter() {
        return false;
    }

    @Override
    public boolean isObstacle() {
        return true;
    }
}
