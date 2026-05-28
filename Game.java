package asteroids;

import java.awt.*;
import java.awt.event.*;

abstract class Game extends Canvas {
    protected boolean on = true;    // is the game running? setting false stops the loop
    protected int width, height;    // screen dimensions (800 × 600)
    protected Image buffer;         // hidden off-screen canvas used for double buffering


    public Game(String name, int inWidth, int inHeight) {
        width  = inWidth;
        height = inHeight;
        Frame frame = new Frame(name);   // create window with the given title
        frame.add(this);                 
        frame.setSize(width, height);    // set window size
        frame.setVisible(true);          // make the window appear on screen
        frame.setResizable(false);       // lock the size 
        this.setBackground(Color.BLACK);
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);          // clicking the X button closes the app cleanly
            }
        });
        buffer = createImage(width, height);  
    }


    abstract public void paint(Graphics brush);

    public void update(Graphics brush) {
        Graphics g = buffer.getGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, width, height);
        paint(g);
        brush.drawImage(buffer, 0, 0, this);
        if (on) { sleep(16); repaint(); }
    }

    private void sleep(int ms) {
        try { Thread.sleep(ms); } catch (Exception e) {}
    }
}