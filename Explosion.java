package asteroids;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

public class Explosion {

    private double[] px, py, vx, vy;
    private int[] size;
    private Color[] color;
    private int life, maxLife;
    private boolean alive = true;

    private static final Color[] COLORS = {
        new Color(255, 255, 200),
        new Color(255, 200, 50),
        new Color(255, 120, 20),
        new Color(200, 50, 10),
        new Color(180, 180, 180)
    };

    public Explosion(double x, double y, int count, int power) { // create explosion at (x,y) with "count" particles and "power" energy
        Random r = new Random();
        maxLife = 28 + r.nextInt(10);
        life = maxLife;
        px = new double[count]; py = new double[count];
        vx = new double[count]; vy = new double[count];
        size = new int[count];
        color = new Color[count];
        for (int i = 0; i < count; i++) {
            px[i] = x; py[i] = y;
            double angle = r.nextDouble() * 2 * Math.PI; 
            double speed = 1.0 + r.nextDouble() * power;
            vx[i] = speed * Math.cos(angle);
            vy[i] = speed * Math.sin(angle);
            size[i] = 2 + r.nextInt(4);
            color[i] = COLORS[r.nextInt(COLORS.length)];
        }
    }

    public boolean isAlive() { return alive; }

    public void update() {
        if (!alive) return;
        life--;
        if (life <= 0) { alive = false; return; } // explosion is finished 
        for (int i = 0; i < px.length; i++) {
            px[i] += vx[i]; py[i] += vy[i];
            vx[i] *= 0.92; vy[i] *= 0.92;
        }
    }

    public void paint(Graphics brush) {
        if (!alive) return;
        float fade = (float) life / maxLife;
        for (int i = 0; i < px.length; i++) {
            Color c = color[i];
            int alpha = (int)(255 * fade);
            int s = Math.max(1, (int)(size[i] * fade));
            brush.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            brush.fillOval((int) px[i] - s / 2, (int) py[i] - s / 2, s, s);
        }
    }
}