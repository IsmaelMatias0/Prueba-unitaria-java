import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class pant6 extends JFrame {
    private JButton btnSalir;

    public pant6() {
        setTitle("Práctica 3-4");
        setSize(300, 200);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // Evita cierre inmediato

        // Botón Salir
        btnSalir = new JButton("Salir");
        add(btnSalir);

        // Evento del botón para salir
        btnSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(null, "¿Seguro que quieres salir?", "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        // Evento de cierre de ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(null, "¿Seguro que quieres cerrar la ventana?", "Confirmar salida", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new pant6().setVisible(true);
        });
    }
}
