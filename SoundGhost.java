public class SoundGhost extends Ghost
{
    public SoundGhost(double startX, double startY)
    {
        super(startX, startY, "Sound Ghost");
    }

    public String getGhostType()
    {
        return "Sound";
    }

    // Floor 1 ghost: standard sound hunter. It is the easiest ghost and teaches the player the sound system.
    protected double getWanderSpeed() { return WANDER_SPEED; }
    protected double getHeardSpeed() { return HEARD_SPEED; }
    protected double getCloseSpeed() { return CLOSE_SPEED; }
}
