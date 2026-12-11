import java.awt.*;
import javax.swing.*;


public class GUI extends JFrame {
    private CardLayout cardlayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardlayout);

    public GUI() {
        setSize(800,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Supermarket Together");

        mainPanel.add(supermarketPanel(),"panel");
    }
    private JPanel introPanel() {
        JPanel panel = new JPanel(null);

        JButton startButton = new JButton("Click here to start");
        startButton.setBounds(300,300,200,200);
        startButton.addActionListener(e -> {
            cardlayout.show(supermarketPanel(),"panel");
        });

        return panel;
    }
    private JPanel supermarketPanel() {
        JPanel panel = new JPanel(null);

        return panel;
    }
}

// TIM IF YOU ARE READING THIS, THIS IS A GENERAL GUI FRAME