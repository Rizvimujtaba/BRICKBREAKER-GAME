import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Ball {
    private int x, y;
    private int diameter = 20;
    private int xDirection = 3;
    private int yDirection = -3;

    public Ball(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.RED);
        g2d.fillOval(x, y, diameter, diameter);
        g2d.setColor(Color.WHITE);
        g2d.drawOval(x, y, diameter, diameter);
    }

    public void move() {
        x += xDirection;
        y += yDirection;
    }

    public void reverseX() {
        xDirection = -xDirection;
    }

    public void reverseY() {
        yDirection = -yDirection;
    }

    public void reset(int x, int y) {
        this.x = x;
        this.y = y;
        this.xDirection = 3;
        this.yDirection = -3;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, diameter, diameter);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getDiameter() {
        return diameter;
    }

    public void setXDirection(int direction) {
        this.xDirection = direction;
    }

    public void increaseSpeed(int increment) {
        if (xDirection > 0) {
            xDirection += increment;
        } else {
            xDirection -= increment;
        }
        if (yDirection > 0) {
            yDirection += increment;
        } else {
            yDirection -= increment;
        }
    }
}