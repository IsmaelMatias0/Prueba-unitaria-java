import javax.swing.*;
import java.awt.*;
public class Border extends JFrame {
    public Border() {
        setTitle("BorderLayout Example");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(new JButton("Norte"), BorderLayout.NORTH);
        add(new JButton("Sur"), BorderLayout.SOUTH);
        add(new JButton("Oeste"), BorderLayout.WEST);
        add(new JButton("Este"), BorderLayout.EAST);
        add(new JButton("Centro"), BorderLayout.CENTER);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Border().setVisible(true));
    }
}
