public class Footstep
{
    private double x;
    private double y;
    private int life;
    private int maxLife;
    private double hearingRange;
    private double strength;
    private String source;
    private int priority;
    private boolean bypassCooldown;

    public Footstep(double x, double y, double hearingRange, double strength, int maxLife, String source)
    {
        this(x, y, hearingRange, strength, maxLife, source, 1, false);
    }

    public Footstep(double x, double y, double hearingRange, double strength, int maxLife, String source, int priority, boolean bypassCooldown)
    {
        this.x = x;
        this.y = y;
        this.hearingRange = hearingRange;
        this.strength = strength;
        this.maxLife = maxLife;
        this.life = maxLife;
        this.source = source;
        this.priority = priority;
        this.bypassCooldown = bypassCooldown;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getLife() { return life; }
    public int getMaxLife() { return maxLife; }
    public double getHearingRange() { return hearingRange; }
    public double getStrength() { return strength; }
    public String getSource() { return source; }
    public int getPriority() { return priority; }
    public boolean canBypassCooldown() { return bypassCooldown; }

    public void update()
    {
        life--;
    }

    public boolean isGone()
    {
        return life <= 0;
    }
}
