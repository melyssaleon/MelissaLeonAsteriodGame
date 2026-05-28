package asteroids;

import java.awt.Color;
import java.awt.Graphics;

public class Bullet extends Polygon {
    private int life = 45;       // bullet disappears after 45 frames (0.75 seconds at 60fps)
    private boolean alive = true;// is this bullet still active?
    private double vx, vy;       // velocity — pixels moved per frame in x and y direction

    private static Point[] shape = {  // small diamond shape — 4 corners
        new Point(0, 2), new Point(2, 0),
        new Point(0, -2), new Point(-2, 0)
    };

    private static final Color[] COLORS = {
        new Color(255, 255, 255),  // white  — fresh bullet (life 30-45)
        new Color(255, 240, 100),  // yellow — aging bullet (life 15-30)
        new Color(255, 140, 30)    // orange — about to expire (life 0-15)
    };

    public Bullet(double x, double y, double rot) {  // create a bullet at (x,y) heading in direction rot
        super(shape, new Point(x, y), rot);
        double spd = 10.0;                   // fixed speed — always 10px/frame regardless of ship speed
        vx = spd * Math.cos(Math.toRadians(rot));  // split speed into x component
        vy = spd * Math.sin(Math.toRadians(rot));  // split speed into y component
    }

    public boolean isAlive() { return alive; }
    public void kill()       { alive = false; }  // called when the bullet hits a rock

    public void move() {
        if (!alive) return;       // already dead — do nothing
        life--;                   // count down the life timer
        if (life <= 0) { alive = false; return; }  // timer hit zero — bullet expires
        position = new Point(position.x + vx, position.y + vy);  // move forward
        // screen wrapping — bullet exits one side on the opposite side
        if (position.x > 800) position = new Point(0, position.y);
        if (position.x < 0)   position = new Point(800, position.y);
        if (position.y > 600) position = new Point(position.x, 0);
        if (position.y < 0)   position = new Point(position.x, 600);
    }

    public void paint(Graphics brush) {
        if (!alive) return;
        int idx = (life > 30) ? 0 : (life > 15) ? 1 : 2;  // pick color based on remaining life: 0=white, 1=yellow, 2=orange
        Point[] pts = getPoints();
        int n = pts.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = (int) pts[i].x;
            ys[i] = (int) pts[i].y;
        }
        brush.setColor(COLORS[idx]);
        brush.fillPolygon(xs, ys, n);                                 
        brush.setColor(Color.WHITE);
        brush.fillOval((int) position.x - 2, (int) position.y - 2, 4, 4);
    }
}