import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Brick {
    private int x, y;
    private int width, height;
    private boolean visible;
    private Color color;

    public Brick(int x, int y, int width, int height){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.visible = true;
        // Assign color based on position or other criteria
        this.color = new Color(
            (int)(Math.random() * 200 + 55),
            (int)(Math.random() * 200 + 55),
            (int)(Math.random() * 200 + 55)
        );
    }

    public void draw(Graphics2D g2d){
        if(visible){
            g2d.setColor(color);
            g2d.fillRect(x, y, width, height);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(x, y, width, height);
        }
    }

    //Getter and setter 
    public Rectangle getBounds(){
        return new Rectangle(x, y, width, height);
    }
    public boolean isVisible(){
        return visible;
    }
    public void setVisible(boolean visible){
        this.visible = visible;
    }
}

