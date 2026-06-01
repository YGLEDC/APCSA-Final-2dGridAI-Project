public abstract class Agent
{
    private String name;
    private char symbol;
    private boolean alive;

    public Agent(String name, char symbol)
    {
        this.name = name;
        this.symbol = symbol;
        this.alive = true;
    }

    public String getName()
    {
        return name;
    }

    public char getSymbol()
    {
        return symbol;
    }

    public boolean isAlive()
    {
        return alive;
    }

    public void die()
    {
        alive = false;
    }

    public void revive()
    {
        alive = true;
    }

    // Each type of agent can decide what to do each update.
    // In this graphical game, the Player is controlled by keyboard input,
    // while Ghost uses its own update method for sound-based AI.
    public abstract void act(World world, Player player);
}
