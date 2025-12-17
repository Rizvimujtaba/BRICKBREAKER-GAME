import javax.swing.JFrame;
public class BrickBreakerGame extends JFrame{
    public BrickBreakerGame(){
        initUI();
    }
    private void initUI(){

        // set up main window 
        setTitle("Brick Breaker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // create and add the game panel 
        GamePanel gamePanel = new GamePanel();
        add(gamePanel);
        // Pack the window to fit the preferred size of components
        pack();
        // Center the window on screen
        setLocationRelativeTo(null);

        // Make window visible
        setVisible(true);
    }

    public static void main(String[] args){
        // Runn the game on the Event Dispatch Thread(EDT)
          javax.swing.SwingUtilities.invokeLater(new Runnable(){            @Override
            public void run(){
                new BrickBreakerGame();
            }
          });
    }
}