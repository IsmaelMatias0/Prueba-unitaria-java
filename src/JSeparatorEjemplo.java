import javax.swing.*;
import java.awt.*;

public class JSeparatorEjemplo extends JFrame {
    public JSeparatorEjemplo() {
        setTitle("Ejemplo de JSeparator");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel superior con etiqueta
        JPanel panelSuperior = new JPanel();
        panelSuperior.add(new JLabel("Sección Superior"));

        // Separador horizontal
        JSeparator separador1 = new JSeparator();
        separador1.setPreferredSize(new Dimension(350, 5)); // Ancho 350, alto 5

        // Panel inferior con etiqueta y botón
        JPanel panelInferior = new JPanel();
        panelInferior.add(new JLabel("Sección Inferior"));
        JButton boton = new JButton("Click aquí");
        panelInferior.add(boton);

        // Agregar componentes a la ventana
        add(panelSuperior, BorderLayout.NORTH);
        add(separador1, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        setVisible(true);
    }

    public static void main(String[] args) {
        new JSeparatorEjemplo();
    }
}
