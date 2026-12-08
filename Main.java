import javax.swing.*;
import java.awt.*;

public class Main {
     public static void main(String[] args) {
        JFrame frame = new JFrame();
        JPanel menupanel = new JPanel();
        menupanel.setLayout(new BoxLayout(menupanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Mini Games");
        JButton memorybtn = new JButton("Memory Card");
        JButton exitbtn = new JButton("Exit");
        JButton flappybtn = new JButton("Flappy Bird");
        JButton xoxbtn = new JButton("Tic Tac Toe");
        CardLayout cardLayout = new CardLayout();
        JPanel container = new JPanel(cardLayout);
        container.setBackground(Theme.BACKGROUND);

        JPanel memoryGamePanel = new memorypanel();
        
        JPanel flappyGamePanel = new flappypanel();

        JPanel xoxpanel = new xoxpanel();

        container.add(menupanel, "MENU");
        container.add(memoryGamePanel, "MEMORY");
        container.add(xoxpanel, "TICTACTOE");
        container.add(flappyGamePanel, "FLAPPYBIRD");

        addbackbtn(memoryGamePanel, cardLayout, container);
        addbackbtn(flappyGamePanel, cardLayout, container);
        addbackbtn(xoxpanel, cardLayout, container);

        menupanel.add(Box.createVerticalGlue());

        frame.setTitle("Games");
        frame.setSize(480, 640);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        menupanel.add(title);
        menupanel.add(Box.createVerticalStrut(40));
        menupanel.add(memorybtn);
        menupanel.add(Box.createVerticalStrut(5));
        frame.add(container);
        menupanel.add(Box.createVerticalStrut(20));
        menupanel.add(xoxbtn);
        menupanel.add(Box.createVerticalStrut(20));
        menupanel.add(flappybtn);
        menupanel.add(Box.createVerticalStrut(20));
        menupanel.add(exitbtn);
        

        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        menupanel.setBackground(Theme.BACKGROUND);
        title.setForeground(Theme.TEXT);

        for (JButton button : new JButton[] {memorybtn, flappybtn, xoxbtn, exitbtn}) {
            button.setBackground(Theme.SURFACE);
            button.setForeground(Theme.TEXT);
            button.setFocusPainted(false);
            button.setOpaque(true);
        }

        memorybtn.setMaximumSize(new Dimension(260, 50));
        flappybtn.setMaximumSize(new Dimension(260, 50));
        exitbtn.setMaximumSize(new Dimension(260, 50));
        xoxbtn.setMaximumSize(new Dimension(260, 50));

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        memorybtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitbtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        flappybtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        xoxbtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        memorybtn.addActionListener(e -> {
            cardLayout.show(container, "MEMORY");
        });

        exitbtn.addActionListener(e -> {
            System.exit(0);
        });

        flappybtn.addActionListener(e -> {
            cardLayout.show(container, "FLAPPYBIRD");
        });

        xoxbtn.addActionListener(e -> {
            cardLayout.show(container, "TICTACTOE");
        });

        menupanel.add(Box.createVerticalGlue());
        frame.setVisible(true);
    }

    static void addbackbtn(JPanel panel, CardLayout cardLayout, JPanel container) {
        JButton backbtn = new JButton("Back To Menu");
        backbtn.setBackground(Theme.ACCENT);
        backbtn.setForeground(Theme.BACKGROUND);
        backbtn.setFocusPainted(false);
        backbtn.setOpaque(true);
        backbtn.addActionListener(e -> {
            cardLayout.show(container, "MENU");
        });
        panel.add(Box.createVerticalStrut(5));
        panel.add(backbtn);
        backbtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

}