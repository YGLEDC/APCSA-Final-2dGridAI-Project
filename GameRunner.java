import javax.swing.JFrame;

public class GameRunner
{
    public static void main(String[] args)
    {
        JFrame window = new JFrame("Echo Ward - Demo V9");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);

        GamePanel panel = new GamePanel();
        window.add(panel);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        panel.requestFocusInWindow();
    }
}
