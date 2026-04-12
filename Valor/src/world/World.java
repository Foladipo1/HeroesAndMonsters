package Valor.src.world;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * 8x8 Legends of Valor board with fixed lanes and random terrain in lane interiors.
 */
public class World {

    public static final int SIZE = 8;
    private static final int[] WALL_COLS = {2, 5};
    private static final int[][] LANE_COLS = {{0, 1}, {3, 4}, {6, 7}};

    private final Space[][] grid;

    public World() {
        this.grid = new Space[SIZE][SIZE];
        generate();
    }

    private void generate() {
        do {
            fillBaseLayout();
            fillInteriorLaneTiles();
        } while (!allLanesReachable());
    }

    private void fillBaseLayout() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (isWallColumn(c)) {
                    grid[r][c] = new InaccessibleSpace(r, c);
                } else if (r == 0) {
                    grid[r][c] = new NexusSpace(r, c, false);
                } else if (r == SIZE - 1) {
                    grid[r][c] = new NexusSpace(r, c, true);
                } else {
                    grid[r][c] = new CommonSpace(r, c);
                }
            }
        }
    }

    private void fillInteriorLaneTiles() {
        List<Space> bag = new ArrayList<>();

        for (int i = 0; i < 6; i++) bag.add(new ObstacleSpace(-1, -1));
        for (int i = 0; i < 12; i++) bag.add(new CommonSpace(-1, -1));
        for (int i = 0; i < 6; i++) bag.add(new BushSpace(-1, -1));
        for (int i = 0; i < 6; i++) bag.add(new CaveSpace(-1, -1));
        for (int i = 0; i < 6; i++) bag.add(new KoulouSpace(-1, -1));

        Collections.shuffle(bag);

        int idx = 0;
        for (int r = 1; r <= SIZE - 2; r++) {
            for (int lane = 0; lane < LANE_COLS.length; lane++) {
                for (int c : LANE_COLS[lane]) {
                    Space sample = bag.get(idx++);
                    grid[r][c] = instantiateAt(sample, r, c);
                }
            }
        }
    }

    private Space instantiateAt(Space sample, int row, int col) {
        if (sample instanceof ObstacleSpace) return new ObstacleSpace(row, col);
        if (sample instanceof BushSpace) return new BushSpace(row, col);
        if (sample instanceof CaveSpace) return new CaveSpace(row, col);
        if (sample instanceof KoulouSpace) return new KoulouSpace(row, col);
        return new CommonSpace(row, col);
    }

    private boolean allLanesReachable() {
        for (int lane = 0; lane < 3; lane++) {
            int heroSpawnCol = lane == 0 ? 0 : lane == 1 ? 3 : 6;
            int monsterNexusCol = lane == 0 ? 0 : lane == 1 ? 3 : 6;
            if (!isReachable(SIZE - 1, heroSpawnCol, 0, monsterNexusCol)) {
                return false;
            }
        }
        return true;
    }

    private boolean isReachable(int sr, int sc, int tr, int tc) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sr, sc});
        visited[sr][sc] = true;

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (cur[0] == tr && cur[1] == tc) return true;

            for (int i = 0; i < 4; i++) {
                int nr = cur[0] + dr[i];
                int nc = cur[1] + dc[i];
                if (!inBounds(nr, nc) || visited[nr][nc]) continue;
                if (!grid[nr][nc].canEnter()) continue;
                visited[nr][nc] = true;
                q.add(new int[]{nr, nc});
            }
        }
        return false;
    }

    private boolean isWallColumn(int c) {
        return c == WALL_COLS[0] || c == WALL_COLS[1];
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public boolean isValidMove(int row, int col) {
        return inBounds(row, col) && grid[row][col].canEnter();
    }

    public int laneFromCol(int col) {
        if (col <= 1) return 0;
        if (col <= 4) return 1;
        return 2;
    }

    public Space getSpace(int row, int col) {
        return grid[row][col];
    }

    public void clearObstacle(int row, int col) {
        if (grid[row][col] instanceof ObstacleSpace) {
            grid[row][col] = new CommonSpace(row, col);
        }
    }

    public int getSize() {
        return SIZE;
    }
}
