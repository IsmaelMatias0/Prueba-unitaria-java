import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
public class ejemp {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Jerarquía de Composición");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 150);
        frame.setLayout(new FlowLayout());
        JLabel label = new JLabel("Mensaje:");
        JButton aceptar = new JButton("Aceptar");
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose(); // Cierra la ventana
            }
        });
        aceptar.addActionListener(e -> JOptionPane.showMessageDialog(frame, "OK, usted aceptó"));
        frame.add(label);
        frame.add(aceptar);
        frame.add(cancelar);
        frame.setVisible(true);
    }
}
