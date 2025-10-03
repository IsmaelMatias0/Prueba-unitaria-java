import javax.swing.*;

public class spring extends JFrame {
    public spring() {
        setTitle("SpringLayout Example");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new SpringLayout());
        SpringLayout layout = (SpringLayout) panel.getLayout();

        JButton btn1 = new JButton("Botón 1");
        JButton btn2 = new JButton("Botón 2");

        panel.add(btn1);
        panel.add(btn2);

        layout.putConstraint(SpringLayout.WEST, btn1, 10, SpringLayout.WEST, panel);
        layout.putConstraint(SpringLayout.NORTH, btn1, 10, SpringLayout.NORTH, panel);

        layout.putConstraint(SpringLayout.WEST, btn2, 20, SpringLayout.EAST, btn1);
        layout.putConstraint(SpringLayout.NORTH, btn2, 10, SpringLayout.NORTH, panel);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new spring().setVisible(true));
    }
}
