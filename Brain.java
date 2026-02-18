import java.util.*;

public class Brain {
    public static class Sensor {
        int dx, dy, targetType;
        boolean isNegative;
        public Sensor(int dx, int dy, int type, boolean isNegative) {
            this.dx = dx; this.dy = dy; this.targetType = type;
            this.isNegative = isNegative;
        }
    }

    public List<List<Sensor>> networks = new ArrayList<>();
    private static final Random R = new Random();

    public Brain() { addRandomNetwork(); }

    public void addRandomNetwork() {
        List<Sensor> net = new ArrayList<>();
        int count = R.nextInt(2) + 1;
        for(int i=0; i<count; i++) {
            net.add(new Sensor(R.nextInt(280) + 20, R.nextInt(160) - 80, R.nextInt(4), R.nextBoolean()));
        }
        networks.add(net);
    }

    public boolean shouldJump(int[][] map, int playerX, int playerY, int worldOffset) {
        for (List<Sensor> net : networks) {
            boolean allMatch = true;
            for (Sensor s : net) {
                int cx = (playerX + worldOffset + s.dx) / 32;
                int cy = (playerY + s.dy) / 32;
                int found = (cx >= 0 && cx < map.length && cy >= 0 && cy < map[0].length) ? map[cx][cy] : 0;
                boolean match = s.isNegative ? (found != s.targetType) : (found == s.targetType);
                if (!match) { allMatch = false; break; }
            }
            if (allMatch) return true;
        }
        return false;
    }

    public Brain copyAndMutate() {
        Brain child = new Brain();
        child.networks.clear();
        for (List<Sensor> net : this.networks) {
            List<Sensor> newNet = new ArrayList<>();
            for (Sensor s : net) {
                if (R.nextDouble() < 0.2) {
                    newNet.add(new Sensor(s.dx + R.nextInt(41)-20, s.dy + R.nextInt(41)-20, R.nextInt(4), R.nextBoolean()));
                } else {
                    newNet.add(new Sensor(s.dx, s.dy, s.targetType, s.isNegative));
                }
            }
            child.networks.add(newNet);
        }
        if (R.nextDouble() < 0.1 && child.networks.size() < 6) child.addRandomNetwork();
        return child;
    }
}