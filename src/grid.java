import javax.swing.*;
import java.awt.*;
public class grid extends JFrame {
    public grid() {
        setTitle("GridLayout Example");
        setSize(300, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(3, 3));

        for (int i = 1; i <= 9; i++) {
            add(new JButton("Botón " + i));
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new grid().setVisible(true));
    }
}
