import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;


public class Paddle{
    private int x, y;
    private final int width = 100;
    private int heigth =  15;
    private int speed = 10;
    
    public Paddle(int x, int y){
        this.x = x;
        this.y = y;
    }

    public void draw(Graphics2D g2d){
        g2d.setColor(Color.GREEN);
        g2d.fillRoundRect(x, y, width, heigth, 10, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(x, y, width, heigth, 10, 10);
    }

    public void moveLeft(){
        x -= speed;
        if(x < 0){
            x = 0;
        }
    }
    public void moveRight(int panelWidth){
        x += speed;
        if(x + width > panelWidth){
            x = panelWidth - width;
        }
    }

    //Getters for collison detection
    public Rectangle getBounds(){
        return new Rectangle(x, y, width, heigth);
    }

    public int getX(){
        return x;
    }

    public int getY(){
        return y;
    }
    public int getWidth(){
        return width;
    }
    public int getHeight(){
        return heigth;
    }
    public void setX(int x){
        this.x = x;
    }
}