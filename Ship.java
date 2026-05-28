package asteroids;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;

public class Ship extends Polygon implements KeyListener {

    boolean upKey    = false;  // UP arrow — forward
    boolean downKey  = false;  // DOWN arrow — start game (used on title screen)
    boolean leftKey  = false;  // LEFT arrow — rotate counter-clockwise
    boolean rightKey = false;  // RIGHT arrow — rotate clockwise
    boolean spaceKey = false;  // SPACE — shoot
    boolean shiftKey = false;  // SHIFT — activate boost
    boolean otherKey = false;  // any other key — restart game

    static Point[] shipShape = {  // the 8 corner points that make the ship's pointy shape
        new Point(22, 10), new Point(8, 4),
        new Point(2, 6),   new Point(-8, 1),
        new Point(0, 10),  new Point(-8, 19),
        new Point(2, 14),  new Point(8, 16)
    };

    static Point[] flameSmall = {  
        new Point(0, 7),   new Point(-5, 9),
        new Point(-16, 10), new Point(-5, 11), new Point(0, 13)
    };

    static Point[] flameBig = { 
        new Point(0, 7),   new Point(-5, 9),
        new Point(-28, 10), new Point(-5, 11), new Point(0, 13)
    };

    static double startRot = 0;
    static Point  startPos = new Point(390, 290);  

    Polygon fireSmall = new Polygon(flameSmall, new Point(startPos.x - 15, startPos.y), startRot);
    Polygon fireBig   = new Polygon(flameBig,   new Point(startPos.x - 15, startPos.y), startRot);

    private int tick = 0;  

    private static final Color[] FIRE_NORMAL = {
        new Color(255, 70, 0),   
        new Color(255, 150, 0),  
        new Color(255, 210, 60)   
    };
    private static final Color[] FIRE_BOOST = {
        new Color(80, 210, 255),   
        new Color(180, 80, 255)   
    };

    private static final Color SHIP_COLOR       = new Color(180, 220, 255);  
    private static final Color SHIP_BOOST_COLOR = new Color(80, 230, 255);   

    private boost trail    = new boost();      
    private List<Bullet> bullets = new ArrayList<>();
    private int cooldown   = 0;                
    private static final int FIRE_RATE = 12;  

    public Ship() {
        super(shipShape, startPos, startRot);  
    }

    public void reset() { 
        rotation = 0;
        position = new Point(390, 290);
        fireSmall = new Polygon(flameSmall, new Point(startPos.x - 15, startPos.y), startRot);
        fireBig   = new Polygon(flameBig,   new Point(startPos.x - 15, startPos.y), startRot);
        tick = 0; cooldown = 0;
        bullets.clear();
        trail.reset();
        upKey = false; downKey = false; leftKey = false;
        rightKey = false; spaceKey = false; shiftKey = false; otherKey = false;
    }

    public static Ship[] lives(int n) {  // game uses 4
        Ship[] arr = new Ship[n];
        for (int i = 0; i < n; i++) arr[i] = new Ship();
        return arr;
    }

    public List<Bullet> getBullets() { return bullets; }

    public void updateBullets() {  // move all bullets 
        if (cooldown > 0) cooldown--;
        List<Bullet> gone = new ArrayList<>();
        for (Bullet b : bullets) {
            b.move();
            if (!b.isAlive()) gone.add(b);  
        }
        bullets.removeAll(gone); 
    }

    public void paintBullets(Graphics brush) {
        for (Bullet b : bullets) b.paint(brush);  // draw every active bullet
    }

    private void shoot() {
        if (cooldown <= 0) {  // only fire if the cooldown has finished
            double nx = position.x + 22 * Math.cos(Math.toRadians(rotation));  
            double ny = position.y + 22 * Math.sin(Math.toRadians(rotation));
            bullets.add(new Bullet(nx, ny, rotation));  // new bullet heading the same direction as the ship
            cooldown = FIRE_RATE; 
        }
    }

    public void paint(Graphics brush) {
        tick++;  
        if (spaceKey) shoot(); 

        double nozzleX = position.x + (-15) * Math.cos(Math.toRadians(rotation));
        double nozzleY = position.y + (-15) * Math.sin(Math.toRadians(rotation));
        trail.update(nozzleX, nozzleY, rotation, shiftKey && upKey);  
        trail.paint(brush);

        if (upKey) {  
            Polygon flame;
            Color fc;
            if (shiftKey) { 
                flame = (tick % 6 < 3) ? fireBig : fireSmall; 
                fc    = FIRE_BOOST[tick % 2];                   
            } else {  
                flame = (tick % 6 < 3) ? fireSmall : fireBig; 
                fc    = FIRE_NORMAL[(tick / 3) % 3];        
            }
            flame.paintFilled(brush, fc);  
        }

        Color bodyColor = (shiftKey && upKey) ? SHIP_BOOST_COLOR : SHIP_COLOR; 
        paintWithColor(brush, bodyColor); 
    }

    public void move() {
        double prevX = position.x;
        double prevY = position.y;
        if (upKey) {
            int spd = shiftKey ? 6 : 2; 
            position = new Point(
                position.x + spd * Math.cos(Math.toRadians(rotation)),  
                position.y + spd * Math.sin(Math.toRadians(rotation))
            );
            syncFire();        
            wrap(prevX, prevY); 
        }
        if (leftKey)  { rotation -= 5; syncFire(); }  
        if (rightKey) { rotation += 5; syncFire(); }  
    }

    private void syncFire() {  // keeps the flame polygons locked to the back of the ship
        fireSmall.position = new Point(position.x - 15, position.y);
        fireBig.position   = new Point(position.x - 15, position.y);
        fireSmall.rotation = rotation;
        fireBig.rotation   = rotation;
    }

    private void wrap(double px, double py) {  // teleport ship to the opposite edge if it goes off-screen
        if (position.x > 800 && px < position.x) position = new Point(-10, position.y);    // off right → appear on left
        else if (position.x < 0 && px > position.x) position = new Point(810, position.y); // off left → appear on right
        if (position.y > 600 && py < position.y) position = new Point(position.x, -10);    // off bottom → appear on top
        else if (position.y < 0 && py > position.y) position = new Point(position.x, 610); // off top → appear on bottom
    }

    public void keyPressed(KeyEvent e) { 
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    upKey    = true; break;
            case KeyEvent.VK_DOWN:  downKey  = true; break;
            case KeyEvent.VK_LEFT:  leftKey  = true; break;
            case KeyEvent.VK_RIGHT: rightKey = true; break;
            case KeyEvent.VK_SPACE: spaceKey = true; break;
            case KeyEvent.VK_SHIFT: shiftKey = true; break;
            default:                otherKey = true; break;  // any other key used to restart on game over screen
        }
    }

    public void keyReleased(KeyEvent e) { 
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    upKey    = false; break;
            case KeyEvent.VK_DOWN:  downKey  = false; break;
            case KeyEvent.VK_LEFT:  leftKey  = false; break;
            case KeyEvent.VK_RIGHT: rightKey = false; break;
            case KeyEvent.VK_SPACE: spaceKey = false; break;
            case KeyEvent.VK_SHIFT: shiftKey = false; break;
            default:                otherKey = false; break;
        }
    }

    public void keyTyped(KeyEvent e) {}
}