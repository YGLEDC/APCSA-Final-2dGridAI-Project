import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class FloatingText
{
    private String text;
    private double x;
    private double y;
    private Color color;
    private int life;
    private int maxLife;

    public FloatingText(String text, double x, double y, Color color)
    {
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
        this.life = 70;
        this.maxLife = 70;
    }

    public void update()
    {
        y -= 0.7;
        life--;
    }

    public boolean isGone()
    {
        return life <= 0;
    }

    public void draw(Graphics2D g2, double cameraX, double cameraY)
    {
        int alpha = (int)(255.0 * life / maxLife);
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;

        g2.setFont(new Font("Monospaced", Font.BOLD, 18));
        g2.setColor(new Color(0, 0, 0, alpha));
        g2.drawString(text, (int)(x - cameraX) + 2, (int)(y - cameraY) + 2);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.drawString(text, (int)(x - cameraX), (int)(y - cameraY));
    }
}
