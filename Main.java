import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Geometry Dash IA - Prototype");
        GamePanel gamePanel = new GamePanel();
        
        frame.add(gamePanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack(); // Ajuste la taille de la fenêtre au JPanel
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}