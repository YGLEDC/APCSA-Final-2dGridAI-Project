import java.awt.Rectangle;

public class Player extends Agent
{
    private double x;
    private double y;
    private int hp;
    private int toxicLevel;
    private int sonarCount;
    private int adrenalineFrames;
    private String direction;
    private boolean silentWalking;

    private boolean blueKey;
    private boolean redKey;
    private boolean greenKey;
    private boolean yellowKey;
    private boolean purpleKey;
    private boolean orangeKey;
    private boolean whiteKey;
    private boolean antibodyAntidote;
    private boolean electricalSwitchOn;

    public Player(double startX, double startY)
    {
        super("Survivor Agent", 'P');
        x = startX;
        y = startY;
        hp = 5;
        toxicLevel = 0;
        sonarCount = 0;
        adrenalineFrames = 0;
        direction = "down";
        silentWalking = false;

        blueKey = false;
        redKey = false;
        greenKey = false;
        yellowKey = false;
        purpleKey = false;
        orangeKey = false;
        whiteKey = false;
        antibodyAntidote = false;
        electricalSwitchOn = false;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getHp() { return hp; }
    public int getToxicLevel() { return toxicLevel; }
    public int getSonarCount() { return sonarCount; }
    public int getAdrenalineFrames() { return adrenalineFrames; }
    public String getDirection() { return direction; }
    public boolean isSilentWalking() { return silentWalking; }

    public boolean hasBlueKey() { return blueKey; }
    public boolean hasRedKey() { return redKey; }
    public boolean hasGreenKey() { return greenKey; }
    public boolean hasYellowKey() { return yellowKey; }
    public boolean hasPurpleKey() { return purpleKey; }
    public boolean hasOrangeKey() { return orangeKey; }
    public boolean hasWhiteKey() { return whiteKey; }
    public boolean hasAntibodyAntidote() { return antibodyAntidote; }
    public boolean isElectricalSwitchOn() { return electricalSwitchOn; }

    public boolean hasAllOldKeys() { return blueKey && redKey && greenKey; }
    public boolean canEnterFloor2() { return blueKey && redKey; }
    public boolean canEnterFloor3() { return greenKey && yellowKey && purpleKey; }
    public boolean canEnterElectricalRoom() { return orangeKey && whiteKey; }
    public boolean canEscape() { return antibodyAntidote && electricalSwitchOn; }

    public void setSilentWalking(boolean value) { silentWalking = value; }
    public void setDirection(String newDirection) { direction = newDirection; }
    public void setPosition(double newX, double newY) { x = newX; y = newY; }

    public void updateBuffs()
    {
        if (adrenalineFrames > 0) adrenalineFrames--;
    }

    public boolean hasAdrenaline() { return adrenalineFrames > 0; }

    public void heal(int amount)
    {
        hp += amount;
        if (hp > 5) hp = 5;
    }

    public void increaseToxic(int amount)
    {
        toxicLevel += amount;
        if (toxicLevel > 5) toxicLevel = 5;
    }

    public void decreaseToxic(int amount)
    {
        toxicLevel -= amount;
        if (toxicLevel < 0) toxicLevel = 0;
    }

    public void startAdrenaline() { adrenalineFrames = 360; }
    public void addSonar() { sonarCount++; }

    public boolean useSonar()
    {
        if (sonarCount <= 0) return false;
        sonarCount--;
        return true;
    }

    public void addKey(char key)
    {
        if (key == 'B') blueKey = true;
        else if (key == 'R') redKey = true;
        else if (key == 'G') greenKey = true;
        else if (key == 'Y') yellowKey = true;
        else if (key == 'P') purpleKey = true;
        else if (key == 'O') orangeKey = true;
        else if (key == 'W') whiteKey = true;
    }

    public void addAntibodyAntidote() { antibodyAntidote = true; }
    public void activateElectricalSwitch() { electricalSwitchOn = true; }

    public void damage(int amount)
    {
        hp -= amount;
        if (hp < 0) hp = 0;
    }

    public Rectangle getHitBox()
    {
        return new Rectangle((int)x - 12, (int)y - 12, 24, 24);
    }

    public void act(World world, Player player)
    {
        // The player agent is controlled by keyboard input in GamePanel.
        // This method is included so Player clearly participates in the Agent hierarchy.
    }

    public void move(double dx, double dy, World world)
    {
        double newX = x + dx;
        double newY = y + dy;
        if (world.canPlayerStandAt(newX, y, this)) x = newX;
        if (world.canPlayerStandAt(x, newY, this)) y = newY;
    }
}
