public class PatrolGhost extends Ghost
{
    private int patrolIndex;

    public PatrolGhost(double startX, double startY)
    {
        super(startX, startY, "Patrol Ghost");
        patrolIndex = 0;
    }

    public String getGhostType()
    {
        return "Patrol";
    }

    // Floor 2 ghost: patrols hospital rooms more steadily when it has not heard the player.
    protected double getWanderSpeed() { return WANDER_SPEED + 0.12; }
    protected double getHeardSpeed() { return HEARD_SPEED + 0.05; }
    protected double getCloseSpeed() { return CLOSE_SPEED + 0.05; }

    protected void wander(World world)
    {
        if (distance(x, y, targetX, targetY) < 24)
        {
            int[][] patrolTiles = world.getPatrolTiles();
            if (patrolTiles.length > 0)
            {
                int[] tile = patrolTiles[patrolIndex % patrolTiles.length];
                patrolIndex++;
                targetX = world.tileCenterX(tile[1]);
                targetY = world.tileCenterY(tile[0]);
            }
            else
            {
                super.wander(world);
            }
        }
    }
}
