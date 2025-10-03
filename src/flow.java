import javax.swing.*;
import java.awt.*;

public class flow extends JFrame {
    public flow () {
        setTitle("FlowLayout Example");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new FlowLayout());
        for (int i = 1; i <= 5; i++) {
            add(new JButton("Botón " + i));
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new flow ().setVisible(true));
    }
}
