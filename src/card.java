import javax.swing.*;
import java.awt.*;

public class card extends JFrame {
    private JPanel cardPanel;
    private CardLayout cardLayout;

    public card () {
        setTitle("CardLayout Example");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        JButton btn1 = new JButton("Tarjeta 1");
        JButton btn2 = new JButton("Tarjeta 2");
        JButton btn3 = new JButton("Tarjeta 3");

        cardPanel.add(btn1, "1");
        cardPanel.add(btn2, "2");
        cardPanel.add(btn3, "3");

        btn1.addActionListener(e -> cardLayout.show(cardPanel, "2"));
        btn2.addActionListener(e -> cardLayout.show(cardPanel, "3"));
        btn3.addActionListener(e -> cardLayout.show(cardPanel, "1"));

        add(cardPanel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new card().setVisible(true));
    }
}
