import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BoxLayoutDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            crearInterfaz();
        });
    }

    private static void crearInterfaz() {
        JFrame frame = new JFrame("BoxLayout Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 200);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(50, 90, 110));

        JButton btn1 = new JButton("Bienvenidos");
        JButton btn2 = new JButton("Salida");
        JButton btn3 = new JButton("Otras Opciones");

        btn1.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn2.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn3.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(10));
        panel.add(btn1);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btn2);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btn3);
        panel.add(Box.createVerticalStrut(10));

        btn3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarOpciones();
            }
        });

        frame.add(panel);
        frame.setVisible(true);
    }

    private static void mostrarOpciones() {
        JFrame opcionesFrame = new JFrame("Opciones");
        opcionesFrame.setSize(300, 200);
        opcionesFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 50, 80));

        JButton btnMantenimiento = new JButton("Mantenimientos");
        JButton btnProcesos = new JButton("Procesos");
        JButton btnConsultas = new JButton("Consultas");

        btnMantenimiento.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnProcesos.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConsultas.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(10));
        panel.add(btnMantenimiento);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnProcesos);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnConsultas);
        panel.add(Box.createVerticalStrut(10));

        opcionesFrame.add(panel);
        opcionesFrame.setVisible(true);
    }
}
