import javax.swing.*;
import java.awt.*;

public class gridbag extends JFrame {
    public gridbag() {
        setTitle("GridBagLayout Example");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JButton("Botón 1"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        add(new JButton("Botón 2"), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        add(new JButton("Grande"), gbc);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new gridbag().setVisible(true));
    }
}
