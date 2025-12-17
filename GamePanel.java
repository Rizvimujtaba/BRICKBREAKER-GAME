import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;

import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener {

    // Game constants
    private static final int PANEL_WIDTH = 800;
    private static final int PANEL_HEIGHT = 600;
    private static final int DELAY = 10;

    // Game state 
    private boolean gameRunning = false;
    private boolean gameOver = false;
    private int score = 0;
    private int lives = 3;
    private int level = 1;

    // Game objects
    private Paddle paddle;
    private Ball ball;
    private Brick[][] bricks;

    // Game timer for the game loop
    private Timer gameTimer;

    public GamePanel() {
        initPanel();
        initGame();
        initKeyListeners();
    }

    private void initPanel(){
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        requestFocusInWindow();
    }

    private void initGame(){
        // Initialize game objects
        paddle = new Paddle(PANEL_WIDTH / 2 - 50, PANEL_HEIGHT - 50);
        ball = new Ball(PANEL_WIDTH / 2, PANEL_HEIGHT / 2);
        initBricks();
        // Set up game timer 
        gameTimer = new Timer(DELAY, this);
    }

    private void initBricks(){
        // Create a grid of bricks
        int rows = 5;
        int cols = 10;
        bricks = new Brick[rows][cols];

        int brickWidth = 70;
        int brickHeight = 20;
        int brickPadding = 5;
        int topMargin = 50;

        for (int row = 0; row < rows; row++){
            for (int col = 0; col < cols; col++){
                int x = col * (brickWidth + brickPadding) + brickPadding;
                int y = row * (brickHeight + brickPadding) + topMargin;
                bricks[row][col] = new Brick(x, y, brickWidth, brickHeight);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for smoother graphics 
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw game objects
        if (gameRunning || gameOver){
            paddle.draw(g2d);
            ball.draw(g2d);
            drawBricks(g2d);
            drawGameInfo(g2d);
        } else {
            drawStartScreen(g2d);
        }
    }

    private void drawBricks(Graphics2D g2d){
        for (int row = 0; row < bricks.length; row++){
            for (int col = 0; col < bricks[row].length; col++){
                Brick brick = bricks[row][col];
                if (brick.isVisible()){
                    brick.draw(g2d);
                }
            }
        }
    }

    private void drawGameInfo(Graphics2D g2d){
        g2d.setColor(Color.WHITE);
        g2d.drawString("Score: " + score, 10, 20);
        g2d.drawString("Lives: " + lives, 100, 20);
        g2d.drawString("Level: " + level, 190, 20);

        if (gameOver){
            g2d.setFont(g2d.getFont().deriveFont(30f));
            g2d.drawString("GAME OVER", PANEL_WIDTH / 2 - 80, PANEL_HEIGHT / 2);
            g2d.drawString("Final Score: " + score, PANEL_WIDTH / 2 - 80, PANEL_HEIGHT / 2 + 40);
        }
    }

    private void drawStartScreen(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(g2d.getFont().deriveFont(30f));
        g2d.drawString("BRICK BREAKER", PANEL_WIDTH / 2 - 120, PANEL_HEIGHT / 2 - 50);
        g2d.setFont(g2d.getFont().deriveFont(20f));
        g2d.drawString("Press SPACE to Start", PANEL_WIDTH / 2 - 100, PANEL_HEIGHT / 2);
        g2d.drawString("Use \u2190 \u2192 arrows to move paddle", PANEL_WIDTH / 2 - 120, PANEL_HEIGHT / 2 + 40);
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if (gameRunning && !gameOver){
            // Update game state
            updateGame();
            checkCollisions();
            repaint();
        }
    }

    private void updateGame() {
        ball.move();
        checkBoundaries();
    }

    private void checkBoundaries(){
        // Ball collision with walls
        if (ball.getX() <= 0 || ball.getX() >= PANEL_WIDTH - ball.getDiameter()){
            ball.reverseX();
        }

        if (ball.getY() <= 0){
            ball.reverseY();
        }

        // Ball goes below paddle
        if (ball.getY() >= PANEL_HEIGHT){
            lives--;
            if (lives <= 0){
                gameOver = true;
                gameTimer.stop();
            } else {
                resetBall();
            }
        }
    }

    private void resetBall(){
        ball.reset(PANEL_WIDTH / 2, PANEL_HEIGHT / 2);
    }

    private void checkCollisions(){
        // Ball and paddle collision
        if (ball.getBounds().intersects(paddle.getBounds())){
            ball.reverseY();
            // Add some horizontal direction based on where it hits the paddle
            int paddleCenter = paddle.getX() + paddle.getWidth() / 2;
            int ballCenter = ball.getX() + ball.getDiameter() / 2;
            int distance = ballCenter - paddleCenter;
            ball.setXDirection(distance / 10);
        }
        // Ball and bricks collision
        for (int row = 0; row < bricks.length; row++){
            for (int col = 0; col < bricks[row].length; col++){
                Brick brick = bricks[row][col];
                if (brick.isVisible() && ball.getBounds().intersects(brick.getBounds())){
                    brick.setVisible(false);
                    ball.reverseY();
                    score += 10;
                    // Check if all bricks are destroyed
                    if (isLevelComplete()){
                        nextLevel();
                    }
                }
            }
        }
    }

    private boolean isLevelComplete(){
        for (int row = 0; row < bricks.length; row++){
            for (int col = 0; col < bricks[row].length; col++){
                if (bricks[row][col].isVisible()){
                    return false;
                }
            }
        }
        return true;
    }

    private void nextLevel(){
        level++;
        initBricks();
        resetBall();
        // Increase ball speed slightly
        ball.increaseSpeed(2);
    }

    // Public methods to control game 
    public void startGame(){
        if (!gameRunning){
            gameRunning = true;
            gameOver = false;
            gameTimer.start();
            requestFocusInWindow();
        }
    }

    public void pauseGame(){
        if (gameRunning){
            gameRunning = false;
            gameTimer.stop();
        } else {
            gameRunning = true;
            gameTimer.start();
        }
    }

    public void resetGame(){
        score = 0;
        lives = 3;
        level = 1;
        gameOver = false;
        initBricks();
        resetBall();
    }

    // Getters for game objects (for input handling)
    public Paddle getPaddle(){
        return paddle;
    }

    public boolean isGameRunning(){
        return gameRunning;
    }

    private void initKeyListeners() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();

                if (key == KeyEvent.VK_SPACE) {
                    if (!gameRunning && !gameOver) {
                        startGame();
                    }
                }

                if (key == KeyEvent.VK_P) {
                    pauseGame();
                }

                if (key == KeyEvent.VK_R && gameOver) {
                    resetGame();
                    startGame();
                }

                if (gameRunning && !gameOver) {
                    if (key == KeyEvent.VK_LEFT) {
                        paddle.moveLeft();
                    }

                    if (key == KeyEvent.VK_RIGHT) {
                        paddle.moveRight(getWidth());
                    }
                }
            }
        });
        // Ensure arrow keys are captured immediately
        setFocusTraversalKeysEnabled(false);
    }
}

class Ball {
    private int x, y;
    private int xDirection, yDirection;
    private int diameter;

    public Ball(int x, int y) {
        this.x = x;
        this.y = y;
        this.xDirection = 5;  // Changed from 3 to 5
        this.yDirection = -5; // Changed from -3 to -5
        this.diameter = 20;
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
        this.xDirection = 5;  // Changed from 3 to 5
        this.yDirection = -5; // Changed from -3 to -5
    }

    public void increaseSpeed(int increment) {
        xDirection += (xDirection > 0 ? increment : -increment);
        yDirection += (yDirection > 0 ? increment : -increment);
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

    public void setXDirection(int dir) {
        xDirection = dir;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, diameter, diameter);
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.fillOval(x, y, diameter, diameter);
    }
}

class Paddle {
    private int x, y;
    private int width, height;
    private int speed;

    public Paddle(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 100;
        this.height = 20;
        this.speed = 15;
    }

    public void moveLeft() {
        x -= speed;
        if (x < 0) x = 0;
    }

    public void moveRight(int panelWidth) {
        x += speed;
        if (x > panelWidth - width) x = panelWidth - width;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.fillRect(x, y, width, height);
    }
}

class Brick {
    private int x, y;
    private int width, height;
    private boolean visible;

    public Brick(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.visible = true;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2d) {
        if (visible) {
            g2d.setColor(Color.RED);
            g2d.fillRect(x, y, width, height);
        }
    }
}