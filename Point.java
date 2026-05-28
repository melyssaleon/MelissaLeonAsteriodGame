package asteroids;

class Point implements Cloneable {
    double x, y;  // x = left/right position on screen, y = up/down position

    public Point(double x, double y) {  // called when you create a new Point
        this.x = x;  // the x value
        this.y = y;  // make the y value
    }

    public Point clone() {  // without this, two objects sharing a Point would move together accidentally
        return new Point(x, y);  // new Point with the same coordinates
    }
}
// why double instead of int? Because objects move in tiny fractions each frame for smooth animation