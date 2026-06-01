public class AggressiveGhost extends Ghost
{
    public AggressiveGhost(double startX, double startY)
    {
        super(startX, startY, "Aggressive Ghost");
    }

    public String getGhostType()
    {
        return "Aggressive";
    }

    // Floor 3 ghost: stronger final-floor hunter with better close hearing and faster pursuit.
    protected double getDistanceA() { return DISTANCE_A + 45.0; }
    protected double getWanderSpeed() { return WANDER_SPEED + 0.20; }
    protected double getHeardSpeed() { return HEARD_SPEED + 0.22; }
    protected double getCloseSpeed() { return CLOSE_SPEED + 0.30; }
    protected double getStageTwoBonus() { return STAGE_TWO_BONUS + 0.12; }

    protected int getListenCooldownAfterSound(Footstep f)
    {
        int base = super.getListenCooldownAfterSound(f);
        if (f.getSource().equals("sonar")) return base;
        return Math.max(60, base - 18);
    }
}
