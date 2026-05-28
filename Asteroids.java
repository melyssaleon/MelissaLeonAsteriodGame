package asteroids;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

class Asteroids extends Game {

    static int gameState = 0; //game over
    static int score     = 0; //current score
    static int topScore  = 0;
    static int level     = 1;

    Ship[]     ships = Ship.lives(4);
    int        live  = 0;

    List<Asteroid>  rocks      = new ArrayList<>();
    List<Explosion> explosions = new ArrayList<>();

    private int levelRockCount = 3;
    private int flashTimer     = 0;

    private static final int STAR_COUNT = 100;
    private int[]   starX    = new int[STAR_COUNT];
    private int[]   starY    = new int[STAR_COUNT];
    private int[]   starSize = new int[STAR_COUNT];
    private Color[] starColor = new Color[STAR_COUNT];

    public Asteroids() {
        super("Space Rocks!", 800, 600);
        this.setFocusable(true);
        this.requestFocus();
        for (int i = 0; i < ships.length; i++) {
            this.addKeyListener(ships[i]);
        }
        buildStars();
    }

    private void buildStars() {
        java.util.Random r = new java.util.Random(77);
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i]    = r.nextInt(800);
            starY[i]    = r.nextInt(600);
            starSize[i] = r.nextInt(3) + 1;
            int b = 130 + r.nextInt(126);
            int t = r.nextInt(3);
            if      (t == 0) starColor[i] = new Color(b, b, 255);
            else if (t == 1) starColor[i] = new Color(b - 30, b - 30, 255);
            else             starColor[i] = new Color(200, 220, 255);
        }
    }

    private void spawnLevel(int count) {
        rocks.clear();
        java.util.Random r = new java.util.Random();
        Color[] cols = {
            new Color(160, 100, 50), new Color(140, 140, 140),
            new Color(200, 70,  60), new Color(70,  170, 210),
            new Color(190, 160, 50)
        };
        for (int i = 0; i < count; i++) {
            rocks.add(new Asteroid(
                Asteroid.spawnEdge(), Asteroid.LARGE,
                cols[r.nextInt(cols.length)], r.nextInt(7) - 3
            ));
        }
    }

    public void paint(Graphics brush) {
        brush.setColor(new Color(5, 10, 40));
        brush.fillRect(0, 0, width, height);

        drawStars(brush);

        if (flashTimer > 0) {
            brush.setColor(new Color(255, 40, 40, Math.min(flashTimer * 14, 180)));
            brush.fillRect(0, 0, width, height);
            flashTimer--;
        }

        if      (gameState == 0) showStart(brush);
        else if (gameState == 1) showGame(brush);
        else                     showGameOver(brush);
    }

    private void drawStars(Graphics brush) {
        for (int i = 0; i < STAR_COUNT; i++) {
            brush.setColor(starColor[i]);
            brush.fillOval(starX[i], starY[i], starSize[i], starSize[i]);
        }
    }

    private void showStart(Graphics brush) {
        brush.setFont(new Font("Monospaced", Font.BOLD, 42));
        brush.setColor(new Color(80, 180, 255));
        brush.drawString("SPACE  ROCKS", 210, 175);

        brush.setFont(new Font("Monospaced", Font.PLAIN, 14));
        brush.setColor(new Color(100, 140, 220));
        brush.drawString("- - - - - - - - - - - - - - - - - - - - -", 210, 200);

        brush.setFont(new Font("Monospaced", Font.PLAIN, 15));
        brush.setColor(Color.WHITE);
        brush.drawString("UP ARROW     =  Thrust",            250, 245);
        brush.drawString("LEFT / RIGHT =  Rotate",            250, 268);
        brush.drawString("SPACE        =  Shoot",             250, 291);
        brush.drawString("SHIFT        =  Boost speed",       250, 314);

        brush.setColor(new Color(255, 200, 60));
        brush.setFont(new Font("Monospaced", Font.PLAIN, 14));
        brush.drawString("Shoot rocks to split them apart!", 218, 360);
        brush.drawString("Clear every rock to reach next level.", 205, 383);

        brush.setFont(new Font("Monospaced", Font.BOLD, 17));
        brush.setColor(new Color(100, 210, 255));
        brush.drawString("Press  DOWN  to  begin", 283, 440);

        if (ships[0].downKey) {
            gameState      = 1;
            level          = 1;
            score          = 0;
            levelRockCount = 3;
            spawnLevel(levelRockCount);
        }
    }

    private void showGame(Graphics brush) {
        if (live + 1 >= ships.length) { gameState = 2; return; }

        Ship ship = ships[live];
        ship.move();
        ship.updateBullets();
        ship.paintBullets(brush);
        ship.paint(brush);

        score++;

        List<Asteroid>  adding  = new ArrayList<>();
        List<Asteroid>  killing = new ArrayList<>();
        List<Bullet>    bullets = ship.getBullets();

        for (Asteroid rock : rocks) {
            if (!rock.isAlive()) { killing.add(rock); continue; }
            rock.move();
            rock.paint(brush);

            for (Bullet b : bullets) {
                if (!b.isAlive()) continue;
                if (rock.intersection(b)) {
                    b.kill();
                    Asteroid[] kids = rock.hit();
                    int parts = (rock.getSizeType() == Asteroid.LARGE) ? 20
                              : (rock.getSizeType() == Asteroid.MEDIUM) ? 12 : 8;
                    explosions.add(new Explosion(rock.position.x, rock.position.y, parts, rock.getSizeType() + 1));
                    for (Asteroid kid : kids) adding.add(kid);
                    score += Asteroid.POINTS[rock.getSizeType()];
                    break;
                }
            }

            if (rock.isAlive() && ship.intersection(rock)) {
                explosions.add(new Explosion(ship.position.x, ship.position.y, 25, 3));
                flashTimer = 18;
                live++;
                if (live + 1 < ships.length) ships[live].reset();
                break;
            }
        }

        rocks.removeAll(killing);
        rocks.addAll(adding);
        rocks.removeIf(a -> !a.isAlive());

        List<Explosion> deadEx = new ArrayList<>();
        for (Explosion ex : explosions) {
            ex.update();
            ex.paint(brush);
            if (!ex.isAlive()) deadEx.add(ex);
        }
        explosions.removeAll(deadEx);

        if (rocks.isEmpty()) {
            level++;
            levelRockCount += 2;
            spawnLevel(levelRockCount);
            brush.setColor(new Color(80, 255, 120, 60));
            brush.fillRect(0, 0, width, height);
        }

        drawHUD(brush, ship);
    }

    private void drawHUD(Graphics brush, Ship ship) {
        brush.setFont(new Font("Monospaced", Font.BOLD, 14));
        brush.setColor(new Color(80,  180, 255));
        brush.drawString("SCORE  " + score,                     10, 22);
        brush.setColor(new Color(255, 210, 80));
        brush.drawString("LEVEL  " + level,                     10, 42);
        brush.setColor(new Color(100, 255, 120));
        brush.drawString("LIVES  " + (ships.length - live - 1), 10, 62);
        brush.setColor(new Color(180, 180, 200));
        brush.drawString("ROCKS  " + rocks.size(),              10, 82);

        int livesLeft = ships.length - live - 1;
        for (int i = 0; i < livesLeft; i++) {
            brush.setColor(new Color(180, 220, 255));
            int bx = 775 - i * 22;
            int[] mx = { bx, bx - 8, bx - 8 };
            int[] my = { 20, 15, 25 };
            brush.drawPolygon(mx, my, 3);
        }

        if (ship.shiftKey && ship.upKey) {
            brush.setColor(new Color(80, 210, 255));
            brush.setFont(new Font("Monospaced", Font.BOLD, 12));
            brush.drawString(">> BOOST <<", 340, 580);
        }
    }

    private void showGameOver(Graphics brush) {
        brush.setFont(new Font("Monospaced", Font.BOLD, 48));
        brush.setColor(new Color(255, 60, 60));
        brush.drawString("GAME OVER", 230, 220);

        brush.setFont(new Font("Monospaced", Font.PLAIN, 18));
        brush.setColor(Color.WHITE);
        brush.drawString("Score :  " + score, 310, 270);
        brush.drawString("Level :  " + level, 310, 296);

        if (score > topScore) {  // player beat the high score celebrate it
            brush.setFont(new Font("Monospaced", Font.BOLD, 18));
            brush.setColor(new Color(255, 215, 0));
            brush.drawString("NEW HIGH SCORE: " + score, 245, 335);
        } else {
            brush.setFont(new Font("Monospaced", Font.PLAIN, 16));
            brush.setColor(new Color(160, 160, 160));
            brush.drawString("High Score : " + topScore, 295, 335);
        }

        brush.setFont(new Font("Monospaced", Font.BOLD, 15));
        brush.setColor(new Color(100, 200, 255));
        brush.drawString("Press any key to play again", 263, 400);

        if (ships[0].otherKey) {  // player pressed a key — restart everything
            if (score > topScore) topScore = score;
            score          = 0;
            level          = 1;
            live           = 0;
            gameState      = 0;
            levelRockCount = 3;
            rocks.clear();
            explosions.clear();
            for (int i = 0; i < ships.length; i++) ships[i].reset();
        }
    }

    public static void main(String[] args) {
        Asteroids game = new Asteroids();
        game.repaint();
    }
}