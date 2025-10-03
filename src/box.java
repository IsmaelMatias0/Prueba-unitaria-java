import javax.swing.*;
import java.awt.*;

public class box extends JFrame {
    public box() {
        setTitle("BoxLayout Example");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(new JButton("Botón 1"));
        panel.add(new JButton("Botón 2"));
        panel.add(new JButton("Botón 3"));

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new box().setVisible(true));
    }
}
