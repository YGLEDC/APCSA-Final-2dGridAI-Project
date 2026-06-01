public class SonarDevice
{
    private double x;
    private double y;
    private double dx;
    private double dy;
    private int life;
    private boolean landed;
    private boolean soundCreated;

    public SonarDevice(double startX, double startY, String direction)
    {
        x = startX;
        y = startY;
        double speed = 8.0;
        dx = 0;
        dy = 0;

        if (direction.equals("up")) dy = -speed;
        else if (direction.equals("down")) dy = speed;
        else if (direction.equals("left")) dx = -speed;
        else dx = speed;

        life = 42;
        landed = false;
        soundCreated = false;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isLanded() { return landed; }
    public boolean hasCreatedSound() { return soundCreated; }
    public void markSoundCreated() { soundCreated = true; }

    public void update(World world)
    {
        if (landed) return;

        double nextX = x + dx;
        double nextY = y + dy;

        if (life <= 0 || !world.canStandAt(nextX, nextY))
        {
            landed = true;
            return;
        }

        x = nextX;
        y = nextY;
        life--;
    }
}
