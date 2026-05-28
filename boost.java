package asteroids;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class boost {

    private static class Particle {
        double x, y, vx, vy;
        int life, maxLife, size;
        Color color;

        Particle(double x, double y, double vx, double vy, Color color, int life, int size) {
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
            this.color = color;
            this.life = life;
            this.maxLife = life;
            this.size = size;
        }

        boolean isAlive() { return life > 0; }

        void update() {
            x += vx; y += vy;
            vx *= 0.88; vy *= 0.88;
            life--;
        }

        void paint(Graphics brush) {
            if (!isAlive()) return;
            float fade = (float) life / maxLife;
            int alpha = (int)(255 * fade);
            int s = Math.max(1, (int)(size * fade));
            brush.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            brush.fillOval((int) x - s / 2, (int) y - s / 2, s, s);
        }
    }

    private static final Color[] TRAIL_COLORS = {
        new Color(80,  180, 255),
        new Color(120, 210, 255),
        new Color(200, 235, 255),
        new Color(160, 100, 255)
    };

    private List<Particle> particles = new ArrayList<>();
    private Random rng = new Random();
    private static final int SPAWN_RATE = 5;

    public void update(double x, double y, double rotation, boolean active) {
        if (active) {
            for (int i = 0; i < SPAWN_RATE; i++) {
                double angle = Math.toRadians(rotation + 180 + (rng.nextDouble() * 30 - 15));
                double speed = 1.5 + rng.nextDouble() * 2.5;
                double ox = rng.nextDouble() * 6 - 3;
                double oy = rng.nextDouble() * 6 - 3;
                Color col = TRAIL_COLORS[rng.nextInt(TRAIL_COLORS.length)];
                particles.add(new Particle(
                    x + ox, y + oy,
                    speed * Math.cos(angle), speed * Math.sin(angle),
                    col, 12 + rng.nextInt(10), 3 + rng.nextInt(4)
                ));
            }
        }
        List<Particle> dead = new ArrayList<>();
        for (Particle p : particles) {
            p.update();
            if (!p.isAlive()) dead.add(p);
        }
        particles.removeAll(dead);
    }

    public void paint(Graphics brush) {
        for (Particle p : particles) p.paint(brush);
    }

    public void reset() { particles.clear(); }
}