package asteroids;

import java.awt.Color;
import java.awt.Graphics;

class Polygon {
    private Point[] shape;   // the corner points that define what the shape looks like
    public Point position;   // where this shape is on screen right now
    public double rotation;  // the angle in degrees this shape is rotated to

    public Polygon(Point[] inShape, Point inPosition, double inRotation) {
        shape = inShape;        // make the shape template
        position = inPosition;  // make where it starts on screen
        rotation = inRotation;  // make the starting angle

        // shift the shape so its top-left corner is at (0,0) 
        Point origin = shape[0].clone();
        for (Point p : shape) {
            if (p.x < origin.x) origin.x = p.x;
            if (p.y < origin.y) origin.y = p.y;
        }
        for (Point p : shape) {
            p.x -= origin.x;
            p.y -= origin.y;
        }
    }

    public Point[] getPoints() {  // returns the actual screen positions of all corners after rotation is applied
        Point center = findCenter();  // find the middle of the shape — this is the spin pivot point
        Point[] pts = new Point[shape.length];
        for (int i = 0; i < shape.length; i++) {
            Point p = shape[i];
            
            // think of spinning a clock hand: cos and sin handle the circular movement
            double x = ((p.x - center.x) * Math.cos(Math.toRadians(rotation)))
                    - ((p.y - center.y) * Math.sin(Math.toRadians(rotation)))
                    + center.x / 2 + position.x;  // shift to actual screen position
            double y = ((p.x - center.x) * Math.sin(Math.toRadians(rotation)))
                    + ((p.y - center.y) * Math.cos(Math.toRadians(rotation)))
                    + center.y / 2 + position.y;
            pts[i] = new Point(x, y);
        }
        return pts;
    }

    public boolean contains(Point point) {  // returns true if point is inside this polygon
        Point[] pts = getPoints();
        double crossings = 0;  // shoot an imaginary laser right from the point and count how many edges it crosses
        for (int i = 0, j = 1; i < shape.length; i++, j = (j + 1) % shape.length) {
            if ((((pts[i].x < point.x) && (point.x <= pts[j].x)) ||
                 ((pts[j].x < point.x) && (point.x <= pts[i].x))) &&
                (point.y > pts[i].y + (pts[j].y - pts[i].y) /
                (pts[j].x - pts[i].x) * (point.x - pts[i].x))) {
                crossings++;  // this edge crosses the laser — count it
            }
        }
        return crossings % 2 == 1;  //  inside the shape, even = outside
    }

    public boolean intersection(Polygon other) {  // returns true if two shapes are overlapping
        for (Point p : other.getPoints())      // check each corner of the other shape
            if (this.contains(p)) return true; // if ANY corner of other is inside this, they're touching
        return false;  
    }

    public void rotate(int degrees) {
        rotation = (rotation + degrees) % 360;  // add degrees and wrap back to 0 after a full circle
    }

    private double findArea() {  // calculates the polygon's area — needed to find the center point
        double sum = 0;
        for (int i = 0, j = 1; i < shape.length; i++, j = (j + 1) % shape.length) {
            sum += shape[i].x * shape[j].y - shape[j].x * shape[i].y;
        }
        return Math.abs(sum / 2);
    }

    private Point findCenter() {  // everything rotates around
        Point sum = new Point(0, 0);
        for (int i = 0, j = 1; i < shape.length; i++, j = (j + 1) % shape.length) {
            sum.x += (shape[i].x + shape[j].x) * (shape[i].x * shape[j].y - shape[j].x * shape[i].y);
            sum.y += (shape[i].y + shape[j].y) * (shape[i].x * shape[j].y - shape[j].x * shape[i].y);
        }
        double area = findArea();
        return new Point(Math.abs(sum.x / (6 * area)), Math.abs(sum.y / (6 * area)));
    }

    public void paint(Graphics brush) {
        drawOutline(brush, Color.WHITE);  // draw the shape as a white outline
    }

    public void drawOutline(Graphics brush, Color c) {  // draw just the border of the shape in a given color
        Point[] pts = getPoints();
        int n = pts.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = (int) pts[i].x;  // Java's drawPolygon needs plain int arrays
            ys[i] = (int) pts[i].y;
        }
        brush.setColor(c);
        brush.drawPolygon(xs, ys, n);
    }

    public void drawFilled(Graphics brush, Color fill, Color outline) {  
        Point[] pts = getPoints();
        int n = pts.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = (int) pts[i].x;
            ys[i] = (int) pts[i].y;
        }
        brush.setColor(fill);
        brush.fillPolygon(xs, ys, n);   // fill the inside first
        brush.setColor(outline);
        brush.drawPolygon(xs, ys, n);   // then draw the border on top 
    }

    public void paintFilled(Graphics brush, Color c) {
        drawFilled(brush, c.darker(), c);  // fill with a darker shade, outline with original color
    }

    public void paintWithColor(Graphics brush, Color c) {
        drawOutline(brush, c);  // just the outline in the given color
    }
}