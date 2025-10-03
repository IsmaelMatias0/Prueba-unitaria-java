import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class pant3 extends JFrame {
    private int actual = 10; // Número inicial
    private int anterior = 9; // Número anterior
    private int siguiente = 11; // Número siguiente

    private JLabel etiqueta;
    private JButton botonSuma, botonResta;

    public pant3() {
        setTitle("Suma y Resta de Números");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        etiqueta = new JLabel("Número actual: " + actual);
        etiqueta.setBounds(100, 30, 200, 30);
        add(etiqueta);

        botonSuma = new JButton("SUMA");
        botonSuma.setBounds(50, 80, 100, 30);
        add(botonSuma);

        botonResta = new JButton("RESTA");
        botonResta.setBounds(180, 80, 100, 30);
        add(botonResta);

        // Acción del botón SUMA
        botonSuma.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actual = actual + siguiente;
                actualizarNumeros();
            }
        });

        // Acción del botón RESTA
        botonResta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actual = actual - anterior;
                actualizarNumeros();
            }
        });

        setVisible(true);
    }

    private void actualizarNumeros() {
        anterior = actual - 1;
        siguiente = actual + 1;
        etiqueta.setText("Número actual: " + actual);
    }

    public static void main(String[] args) {
        new pant3();
    }
}
