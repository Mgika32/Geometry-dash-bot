
public class Player {
    public double x = 100, y = 0;
    public int size = 26; // Plus petit que le bloc (32) pour éviter les accrocs
    public double velY = 0;
    public double gravity = 0.9;
    public boolean isGrounded = false, dead = false;
    public int fitness = 0;
    public Brain brain;

    public Player(Brain brain) { this.brain = brain; }

    public void update(int[][] map, int worldOffset) {
        if (dead) return;

        // IA Décision
        boolean onOrb = checkOrb(map, worldOffset);
        if (brain.shouldJump(map, (int)x, (int)y, worldOffset)) {
            if (isGrounded || onOrb) {
                velY = -13;
                isGrounded = false;
            }
        }

        // Physique
        velY += gravity;
        double nextY = y + velY;

        // Détection de collision verticale (Sol/Plafond)
        if (!checkCollisionAt(map, (int)x + worldOffset, (int)nextY)) {
            y = nextY;
            isGrounded = false;
        } else {
            if (velY > 0) { // On tombe
                y = ((int)(y + size + velY) / 32) * 32 - size;
                isGrounded = true;
            }
            velY = 0;
        }

        // Détection frontale (Mort si on touche un mur ou un pic)
        if (checkDeath(map, worldOffset)) dead = true;
        
        fitness = worldOffset;
        if (y > 600 || y < -100) dead = true;
    }

    private boolean checkCollisionAt(int[][] map, int ox, int oy) {
        // Vérifie les 4 coins du cube
        int[][] corners = {{ox + 2, oy}, {ox + size - 2, oy}, {ox + 2, oy + size}, {ox + size - 2, oy + size}};
        for (int[] c : corners) {
            int gx = c[0] / 32;
            int gy = c[1] / 32;
            if (gx >= 0 && gx < map.length && gy >= 0 && gy < map[0].length) {
                if (map[gx][gy] == 1) return true;
            }
        }
        return false;
    }

    private boolean checkDeath(int[][] map, int worldOffset) {
        int[][] points = {
            {(int)x + worldOffset + size, (int)y + 5}, // Devant haut
            {(int)x + worldOffset + size, (int)y + size - 5}, // Devant bas
            {(int)x + worldOffset + 5, (int)y + size} // Dessous (pics)
        };
        for (int[] p : points) {
            int gx = p[0] / 32;
            int gy = p[1] / 32;
            if (gx >= 0 && gx < map.length && gy >= 0 && gy < map[0].length) {
                if (map[gx][gy] == 2) return true; // Touche un pic
                if (p[0] % 32 > 28 && map[gx][gy] == 1) return true; // Mur frontal
            }
        }
        return false;
    }

    private boolean checkOrb(int[][] map, int worldOffset) {
        int gx = (int)(x + size/2 + worldOffset) / 32;
        int gy = (int)(y + size/2) / 32;
        return (gx >= 0 && gx < map.length && gy >= 0 && gy < map[0].length && map[gx][gy] == 3);
    }
}