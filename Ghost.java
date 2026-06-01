import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

public class Ghost extends Agent
{
    protected double x;
    protected double y;
    protected double targetX;
    protected double targetY;
    protected int memoryFrames;
    protected int closeChaseFrames;
    protected int sonarFocusFrames;
    protected int listenCooldown;
    protected int attackCooldown;
    protected int attackStun;
    protected Random random;
    protected String state;

    protected final double DISTANCE_A = 340.0;
    protected final int MEMORY_TIME = 170;
    protected final int CLOSE_MEMORY_TIME = 14;
    protected final int SONAR_FOCUS_TIME = 210;
    protected final int LISTEN_COOLDOWN = 95;
    protected final int ATTACK_COOLDOWN = 95;
    protected final int ATTACK_STUN = 145;

    // Player speed in GamePanel is 3.7.
    protected final double PLAYER_SPEED = 3.7;
    protected final double WANDER_SPEED = 1.88;
    protected final double HEARD_SPEED = 3.42;
    protected final double CLOSE_SPEED = 3.98;
    protected final double STAGE_TWO_BONUS = 0.50;

    public Ghost(double startX, double startY)
    {
        this(startX, startY, "Sound-Hunting Ghost");
    }

    public Ghost(double startX, double startY, String name)
    {
        super(name, 'G');
        x = startX;
        y = startY;
        targetX = x;
        targetY = y;
        memoryFrames = 0;
        closeChaseFrames = 0;
        sonarFocusFrames = 0;
        listenCooldown = 0;
        attackCooldown = 0;
        attackStun = 0;
        random = new Random();
        state = "WANDERING";
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public String getState() { return state; }
    public int getMemoryFrames() { return memoryFrames; }
    public boolean isStunned() { return attackStun > 0; }
    public String getGhostType() { return "Sound"; }

    protected double getDistanceA() { return DISTANCE_A; }
    protected double getWanderSpeed() { return WANDER_SPEED; }
    protected double getHeardSpeed() { return HEARD_SPEED; }
    protected double getCloseSpeed() { return CLOSE_SPEED; }
    protected double getStageTwoBonus() { return STAGE_TWO_BONUS; }
    protected int getListenCooldownAfterSound(Footstep f)
    {
        return f.getSource().equals("sonar") ? LISTEN_COOLDOWN + 35 : LISTEN_COOLDOWN;
    }

    public Rectangle getHitBox()
    {
        return new Rectangle((int)x - 14, (int)y - 14, 28, 28);
    }

    public void act(World world, Player player)
    {
        // Main ghost decisions are handled by update(...), which also needs sound sources and stage information.
    }

    public void update(World world, Player player, ArrayList<Footstep> footsteps, boolean stageTwo)
    {
        if (attackCooldown > 0) attackCooldown--;
        if (listenCooldown > 0) listenCooldown--;
        if (memoryFrames > 0) memoryFrames--;
        if (closeChaseFrames > 0) closeChaseFrames--;
        if (sonarFocusFrames > 0) sonarFocusFrames--;

        if (attackStun > 0)
        {
            attackStun--;
            state = "ATTACK STUN";
            return;
        }

        // Sonar has the highest priority and can distract the ghost even during cooldown.
        Footstep bestHeard = null;
        double bestScore = 0.0;
        boolean closeSound = false;

        for (Footstep f : footsteps)
        {
            double d = distance(x, y, f.getX(), f.getY());
            double range = f.getHearingRange();

            if (f.getSource().equals("silent footstep") && d > getDistanceA())
            {
                continue;
            }

            if (listenCooldown > 0 && !f.canBypassCooldown())
            {
                continue;
            }

            if (d <= range)
            {
                double ageStrength = (double)f.getLife() / f.getMaxLife();
                double distanceStrength = 1.0 - (d / range);
                double soundStrength = f.getStrength() * ageStrength * Math.max(0.05, distanceStrength);
                double score = f.getPriority() * 10.0 + soundStrength;

                if (soundStrength > 0.05 && score > bestScore)
                {
                    bestScore = score;
                    bestHeard = f;
                    closeSound = d <= getDistanceA();
                }
            }
        }

        if (bestHeard != null)
        {
            targetX = bestHeard.getX();
            targetY = bestHeard.getY();
            memoryFrames = bestHeard.getSource().equals("sonar") ? MEMORY_TIME + 110 : MEMORY_TIME;
            listenCooldown = getListenCooldownAfterSound(bestHeard);

            if (bestHeard.getSource().equals("sonar"))
            {
                sonarFocusFrames = SONAR_FOCUS_TIME;
            }
            else if (closeSound)
            {
                closeChaseFrames = CLOSE_MEMORY_TIME;
            }
        }

        // Distance A is the ghost's strong hearing zone.
        // Normal walking inside Distance A gives continuous tracking.
        // Silent walking no longer gives perfect lock; the ghost only reacts to weaker silent footstep signals.
        double playerDistance = distance(x, y, player.getX(), player.getY());
        if (playerDistance <= getDistanceA() && sonarFocusFrames <= 0 && !player.isSilentWalking())
        {
            targetX = player.getX();
            targetY = player.getY();
            memoryFrames = CLOSE_MEMORY_TIME;
            closeChaseFrames = CLOSE_MEMORY_TIME;
            state = "CLOSE SOUND LOCK";
        }

        double speed;
        if (closeChaseFrames > 0)
        {
            state = "CLOSE SOUND LOCK";
            speed = getCloseSpeed();
        }
        else if (sonarFocusFrames > 0)
        {
            state = "DISTRACTED BY SONAR";
            speed = getHeardSpeed();
        }
        else if (memoryFrames > 0)
        {
            state = "INVESTIGATING SOUND";
            speed = getHeardSpeed();
        }
        else
        {
            state = "WANDERING";
            speed = getWanderSpeed();
            wander(world);
        }

        if (stageTwo) speed += getStageTwoBonus();
        moveTowardTarget(world, speed);

        if (memoryFrames > 0 && distance(x, y, targetX, targetY) < 24 && sonarFocusFrames <= 0 && closeChaseFrames <= 0)
        {
            memoryFrames = 0;
        }
        if (sonarFocusFrames > 0 && distance(x, y, targetX, targetY) < 24)
        {
            sonarFocusFrames = 0;
            memoryFrames = 0;
            closeChaseFrames = 0;
        }

        if (getHitBox().intersects(player.getHitBox()) && attackCooldown == 0)
        {
            player.damage(2);
            attackCooldown = ATTACK_COOLDOWN;
            attackStun = ATTACK_STUN;
            memoryFrames = 0;
            closeChaseFrames = 0;
            sonarFocusFrames = 0;
        }
    }

    protected void wander(World world)
    {
        if (distance(x, y, targetX, targetY) < 20)
        {
            int[] tile = world.getRandomFloorTile();
            targetX = world.tileCenterX(tile[1]);
            targetY = world.tileCenterY(tile[0]);
        }
    }

    protected void moveTowardTarget(World world, double speed)
    {
        int startRow = world.rowFromY(y);
        int startCol = world.colFromX(x);
        int goalRow = world.rowFromY(targetY);
        int goalCol = world.colFromX(targetX);

        int[] next = findNextTile(world, startRow, startCol, goalRow, goalCol);
        if (next == null) return;

        double nextX = world.tileCenterX(next[1]);
        double nextY = world.tileCenterY(next[0]);
        double dx = nextX - x;
        double dy = nextY - y;
        double length = Math.sqrt(dx * dx + dy * dy);

        if (length <= speed)
        {
            x = nextX;
            y = nextY;
        }
        else if (length > 0)
        {
            x += dx / length * speed;
            y += dy / length * speed;
        }
    }

    protected int[] findNextTile(World world, int startRow, int startCol, int goalRow, int goalCol)
    {
        if (!world.canGhostMoveToTile(goalRow, goalCol)) return null;

        boolean[][] visited = new boolean[world.getRows()][world.getCols()];
        int[][] prevRow = new int[world.getRows()][world.getCols()];
        int[][] prevCol = new int[world.getRows()][world.getCols()];

        for (int r = 0; r < world.getRows(); r++)
        {
            for (int c = 0; c < world.getCols(); c++)
            {
                prevRow[r][c] = -1;
                prevCol[r][c] = -1;
            }
        }

        Queue<int[]> queue = new LinkedList<int[]>();
        queue.add(new int[] {startRow, startCol});
        visited[startRow][startCol] = true;

        int[][] dirs = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        while (!queue.isEmpty())
        {
            int[] current = queue.remove();
            int r = current[0];
            int c = current[1];

            if (r == goalRow && c == goalCol) break;

            for (int i = 0; i < dirs.length; i++)
            {
                int nr = r + dirs[i][0];
                int nc = c + dirs[i][1];
                if (nr >= 0 && nr < world.getRows() && nc >= 0 && nc < world.getCols()
                    && !visited[nr][nc] && world.canGhostMoveToTile(nr, nc))
                {
                    visited[nr][nc] = true;
                    prevRow[nr][nc] = r;
                    prevCol[nr][nc] = c;
                    queue.add(new int[] {nr, nc});
                }
            }
        }

        if (!visited[goalRow][goalCol]) return null;

        int r = goalRow;
        int c = goalCol;
        while (!(prevRow[r][c] == startRow && prevCol[r][c] == startCol))
        {
            int pr = prevRow[r][c];
            int pc = prevCol[r][c];
            if (pr == -1 || pc == -1) return new int[] {startRow, startCol};
            r = pr;
            c = pc;
        }
        return new int[] {r, c};
    }

    protected double distance(double x1, double y1, double x2, double y2)
    {
        double dx = x1 - x2;
        double dy = y1 - y2;
        return Math.sqrt(dx * dx + dy * dy);
    }
}
