import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaSwing extends JFrame {

    public VentanaSwing() {
        // Configuración de la ventana principal (JFrame)
        setTitle("Ejemplo de Swing");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(8, 1)); // Layout en forma de columnas

        // Botones para cada funcionalidad
        JButton btnJDialog = new JButton("Abrir JDialog");
        JButton btnShowMessageDialog = new JButton("Mostrar Mensaje");
        JButton btnShowConfirmDialog = new JButton("Confirmar Acción");
        JButton btnShowInputDialog = new JButton("Ingresar Dato");
        JButton btnShowOptionDialog = new JButton("Opciones Personalizadas");
        JButton btnJOptionPaneJDialog = new JButton("JOptionPane dentro de JDialog");

        // Acción para mostrar JDialog
        btnJDialog.addActionListener(e -> {
            JDialog dialogo = new JDialog(this, "Diálogo Personalizado", true);
            dialogo.setSize(300, 200);
            dialogo.setLocationRelativeTo(this);
            dialogo.add(new JLabel("Este es un JDialog", SwingConstants.CENTER));
            dialogo.setVisible(true);
        });

        // Acción para mostrar JOptionPane.showMessageDialog()
        btnShowMessageDialog.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Esto es un mensaje de información", "Información", JOptionPane.INFORMATION_MESSAGE));

        // Acción para mostrar JOptionPane.showConfirmDialog()
        btnShowConfirmDialog.addActionListener(e -> {
            int respuesta = JOptionPane.showConfirmDialog(this, "¿Deseas continuar?", "Confirmación", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, "Seleccionaste Sí.");
            } else {
                JOptionPane.showMessageDialog(this, "Seleccionaste No.");
            }
        });

        // Acción para mostrar JOptionPane.showInputDialog()
        btnShowInputDialog.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Ingresa tu nombre:");
            if (input != null) {
                JOptionPane.showMessageDialog(this, "Hola, " + input + "!");
            }
        });

        // Acción para mostrar JOptionPane.showOptionDialog()
        btnShowOptionDialog.addActionListener(e -> {
            String[] opciones = {"Opción 1", "Opción 2", "Opción 3"};
            int seleccion = JOptionPane.showOptionDialog(this, "Elige una opción:", "Opciones",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

            if (seleccion >= 0) {
                JOptionPane.showMessageDialog(this, "Elegiste: " + opciones[seleccion]);
            }
        });

        // Acción para mostrar JOptionPane dentro de un JDialog
        btnJOptionPaneJDialog.addActionListener(e -> {
            JDialog dialogo = new JDialog(this, "JOptionPane en JDialog", true);
            dialogo.setSize(350, 200);
            dialogo.setLayout(new BorderLayout());

            JOptionPane optionPane = new JOptionPane("Este es un JOptionPane dentro de un JDialog", JOptionPane.INFORMATION_MESSAGE);
            dialogo.add(optionPane, BorderLayout.CENTER);

            dialogo.setLocationRelativeTo(this);
            dialogo.setVisible(true);
        });

        // Agregar botones a la ventana
        add(btnJDialog);
        add(btnShowMessageDialog);
        add(btnShowConfirmDialog);
        add(btnShowInputDialog);
        add(btnShowOptionDialog);
        add(btnJOptionPaneJDialog);

        setVisible(true);
    }

    public static void main(String[] args) {
        new VentanaSwing();
    }
}
