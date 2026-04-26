import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.ArrayList;

public class GamePanel extends JPanel implements Runnable, KeyListener {
    private int[][] map = new int[5000][20];
    private ArrayList<Player> players = new ArrayList<>();
    private int generation = 1, worldOffset = 0, currentPlayerIdx = 0;
    private Brain bestBrain = null;
    private boolean fastMode = false;
    private int spawnY = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(800, 500));
        setBackground(new Color(10, 10, 20));
        setFocusable(true);
        addKeyListener(this);
        loadMap();
        startGeneration();
        new Thread(this).start();
    }

    private void loadMap() {
        try {
            java.util.List<String> lines = Files.readAllLines(Paths.get("map.txt"));
            for (int y = 0; y < lines.size() && y < 20; y++) {
                String row = lines.get(y);
                for (int x = 0; x < row.length() && x < 5000; x++) {
                    map[x][y] = Character.getNumericValue(row.charAt(x));
                }
            }
            for (int y = 0; y < 20; y++) if (map[10][y] == 1) { spawnY = (y * 32) - 32; break; }
        } catch (Exception e) { System.out.println("map.txt error"); }
    }

    private void startGeneration() {
        players.clear();
        for (int i = 0; i < 100; i++) {
            Player p = new Player(bestBrain == null ? new Brain() : bestBrain.copyAndMutate());
            p.y = spawnY;
            players.add(p);
        }
        worldOffset = 0;
        currentPlayerIdx = 0;
    }

    private void findLivePlayer(int dir) {
        int start = currentPlayerIdx;
        do {
            currentPlayerIdx = (currentPlayerIdx + dir + players.size()) % players.size();
            if (!players.get(currentPlayerIdx).dead) return;
        } while (currentPlayerIdx != start);
    }

    public void run() {
        while (true) {
            int cycles = fastMode ? 100 : 1;
            for (int i = 0; i < cycles; i++) {
                boolean allDead = true;
                for (Player p : players) {
                    if (!p.dead) { p.update(map, worldOffset); allDead = false; }
                }
                if (allDead) { 
                    reset(); 
                    break; 
                }
                worldOffset += 8;
            }
            repaint();
            System.out.println("pute");
            try { Thread.sleep(16); } catch (Exception e) {}
        }
    }

    private void reset() {
        Player win = players.get(0);
        for (Player p : players) if (p.fitness > win.fitness) win = p;
        bestBrain = win.brain;
        generation++;
        startGeneration();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (fastMode) {
            g.setColor(Color.WHITE);
            g.drawString("TURBO TRAINING GEN: " + generation, 330, 250);
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        // Rendu Map
        for (int i = 0; i < 40; i++) {
            int ix = (worldOffset / 32) + i;
            if (ix >= 5000) break;
            for (int iy = 0; iy < 20; iy++) {
                int sx = (ix * 32) - worldOffset, sy = iy * 32;
                if (map[ix][iy] == 1) { g2.setColor(Color.GRAY); g2.fillRect(sx, sy, 32, 32); }
                else if (map[ix][iy] == 2) { g2.setColor(Color.RED); g2.fillPolygon(new int[]{sx, sx+16, sx+32}, new int[]{sy+32, sy, sy+32}, 3); }
                else if (map[ix][iy] == 3) { g2.setColor(Color.YELLOW); g2.fillOval(sx+8, sy+8, 16, 16); }
            }
        }
        // Caméra automatique sur vivant
        if (players.get(currentPlayerIdx).dead) findLivePlayer(1);
        
        Player p = players.get(currentPlayerIdx);
        g2.setColor(Color.GREEN); g2.fillRect((int)p.x, (int)p.y, p.size, p.size);
        drawSensors(g2, p);
        
        g2.setColor(Color.WHITE);
        g2.drawString("GEN: " + generation + " | ROBOT: " + (currentPlayerIdx+1) + " | DIST: " + worldOffset/32, 20, 30);
    }

    private void drawSensors(Graphics2D g2, Player p) {
        for (java.util.List<Brain.Sensor> net : p.brain.networks) {
            for (Brain.Sensor s : net) {
                int sx = (int)p.x + s.dx, sy = (int)p.y + s.dy;
                g2.setColor(s.targetType == 1 ? Color.GREEN : (s.targetType == 2 ? Color.RED : (s.targetType == 3 ? Color.YELLOW : Color.CYAN)));
                if (s.isNegative) g2.drawOval(sx-6, sy-6, 12, 12); else g2.fillOval(sx-4, sy-4, 8, 8);
                g2.drawLine((int)p.x+13, (int)p.y+13, sx, sy);
            }
        }
    }

    @Override public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) fastMode = !fastMode;
        if (!fastMode) {
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) findLivePlayer(1);
            if (e.getKeyCode() == KeyEvent.VK_LEFT) findLivePlayer(-1);
        }
    }
    @Override public void keyReleased(KeyEvent e) {} @Override public void keyTyped(KeyEvent e) {}
}