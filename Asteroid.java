package asteroids;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

public class Asteroid extends Polygon {

	    public static final int SMALL  = 0;  // size code for small
	    public static final int MEDIUM = 1;  // size code for medium
	    public static final int LARGE  = 2;  // size code for large

	    public static final int[] POINTS = { 100, 50, 20 };  // points earned per size

	    private int sizeType;         // which size this rock is (0, 1, or 2)
	    private Color rockColor;      // this rock's color
	    private int spin;             // creates the spinning effect
	    private boolean alive = true; // false = this rock has been destroyed
	    private int health;           // hits remaining before it dies

	    private static final Color[] ROCK_COLORS = {
	        new Color(160, 100, 50),   // brownish orange
	        new Color(140, 140, 140),  // grey
	        new Color(200, 70, 60),    // reddish
	        new Color(70, 170, 210),   // icy blue
	        new Color(190, 160, 50)    // golden yellow
	    };

	    public Asteroid(Point pos, int size, Color color, int spin) {
	        super(makeShape(size), pos, calcRotation(pos));  
	        this.sizeType  = size;
	        this.rockColor = color;
	        this.spin      = spin;
	        this.health    = size + 1;  // small=1 hit, medium=2 hits, large=3 hits to destroy
	    }

	    public Asteroid(Point pos, int size, Color color, int spin, double rot) {  
	        super(makeShape(size), pos, rot);
	        this.sizeType  = size;
	        this.rockColor = color;
	        this.spin      = spin;
	        this.health    = size + 1;
	    }

	    private static Point[] makeShape(int size) {  // rock shape
	        Random r = new Random();
	        int base  = (size == SMALL) ? 12 : (size == LARGE) ? 42 : 25;  // base radius: small=12px, medium=25px, large=42px
	        int count = (size == LARGE) ? 10 : 8;  // large rocks have 10 corners, others have 8
	        Point[] pts = new Point[count];
	        for (int i = 0; i < count; i++) {
	            double angle  = (2.0 * Math.PI / count) * i;            // space corners evenly around a circle like hours on a clock
	            double wobble = base * 0.4;                              // each corner can vary by up to 40% of the base radius
	            double radius = base + r.nextInt((int)(wobble * 2) + 1) - (int) wobble;  
	            pts[i] = new Point(radius * Math.cos(angle), radius * Math.sin(angle));  // convert angle + radius into x,y
	        }
	        return pts;
	    }

	    public static Point spawnEdge() {  // picks a spot on one of the 4 screen edges — rocks always spawn at the edge so the player has time to react
	        Random r = new Random();
	        int side = r.nextInt(4);
	        if (side == 0) return new Point(0, r.nextInt(601));          // left wall
	        if (side == 1) return new Point(r.nextInt(801), 0);          // top wall
	        if (side == 2) return new Point(800, r.nextInt(601));        // right wall
	        return           new Point(r.nextInt(801), 600);             // bottom wall
	    }

	    public static double calcRotation(Point p) {  // calculates direction — always roughly toward the center so rocks cross the screen
	        Random r = new Random();
	        if (p.x < 400)  // spawned on the left — aim right
	            return (p.y < 300) ? r.nextInt(31) + 30 : r.nextInt(31) + 300;   // top-left → down-right | bottom-left → up-right
	        else            // spawned on the right — aim left
	            return (p.y < 300) ? r.nextInt(31) + 120 : r.nextInt(31) + 210;  // top-right → down-left | bottom-right → up-left
	    }

	    public boolean isAlive()  { return alive; }
	    public int getSizeType()  { return sizeType; }

	    public Asteroid[] hit() {  // called when a bullet hits this rock
	        health--;              // lose one hit point
	        if (health <= 0) {
	            alive = false;                               // rock is destroyed
	            if (sizeType > SMALL) return splitUp();     // if it wasn't small, break into two smaller pieces
	        }
	        return new Asteroid[0];  // rock survived the hit, or was small 
	    }

	    private Asteroid[] splitUp() {  // splits this rock into two smaller ones
	        Random r    = new Random();
	        int newSize = sizeType - 1;  // one size smaller
	        Color col   = ROCK_COLORS[r.nextInt(ROCK_COLORS.length)];
	        double d1   = rotation + 30 + r.nextInt(30);  // first flies slightly to the right of current direction
	        double d2   = rotation - 30 - r.nextInt(30);  // second flies slightly to the left
	        return new Asteroid[] {
	            new Asteroid(position.clone(), newSize, col, r.nextInt(7) - 3, d1),  //  1
	            new Asteroid(position.clone(), newSize, col, r.nextInt(7) - 3, d2)   //  2
	        };
	    }

	    public void reset() {  //  at the start of each level
	        position = spawnEdge();
	        rotation = calcRotation(position);
	        alive    = true;
	        health   = sizeType + 1;
	    }

	    public void paint(Graphics brush) {
	        if (!alive) return;  // don't draw dead rocks
	        rotation = (rotation + spin) % 360;  // spin the rock a little each frame, wrap back to 0 after full circle
	        Point[] pts = getPoints();
	        int n = pts.length;
	        int[] xs = new int[n];
	        int[] ys = new int[n];
	        for (int i = 0; i < n; i++) {
	            xs[i] = (int) pts[i].x;
	            ys[i] = (int) pts[i].y;
	        }
	        brush.setColor(rockColor.darker().darker());
	        brush.fillPolygon(xs, ys, n);   
	        brush.setColor(rockColor);
	        brush.drawPolygon(xs, ys, n);   // draw the colors
	        if (sizeType == LARGE && n > 0) {  // large rocks get a small 
	            brush.setColor(new Color(255, 255, 255, 80));
	            brush.fillOval(xs[0] - 4, ys[0] - 4, 8, 8);
	        }
	    }

	    public void move() {
	        if (!alive) return;  // dead rocks don't move
	        double prevX = position.x;
	        double prevY = position.y;
	        double speed = (sizeType == SMALL) ? 3.5 : (sizeType == LARGE) ? 1.2 : 2.2;  // small=fastest, large=slowest
	        position = new Point(
	            position.x + speed * Math.cos(Math.toRadians(rotation)),  // move horizontally in facing direction
	            position.y + speed * Math.sin(Math.toRadians(rotation))   // move vertically in facing direction
	        );
	        // screen wrapping — exit one edge, reappear on the opposite side
	        if (position.x > 800 && prevX < position.x) position = new Point(-10, position.y);    // off right → appear on left
	        else if (position.x < 0 && prevX > position.x) position = new Point(810, position.y); // off left → appear on right
	        if (position.y > 600 && prevY < position.y) position = new Point(position.x, -10);    // off bottom → appear on top
	        else if (position.y < 0 && prevY > position.y) position = new Point(position.x, 610); // off top → appear on bottom
	    }

	    public static Asteroid[] arrAst(int n) {  // creates an array of n random asteroids — used for spawning levels
	        Random r = new Random();
	        Asteroid[] arr = new Asteroid[n];
	        for (int i = 0; i < n; i++) {
	            arr[i] = new Asteroid(
	                spawnEdge(),
	                r.nextInt(3),  // size: 0, 1, or 2
	                ROCK_COLORS[r.nextInt(ROCK_COLORS.length)],
	                r.nextInt(7) - 3  // spin speed between -3 and +3
	            );
	        }
	        return arr;
	    }
	}