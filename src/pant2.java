import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class pant2 extends JFrame {
    private JTextField campoTexto;
    private JLabel etiqueta;
    private JButton boton;
    private int contador = 0;  // Contador inicializado en 0

    public pant2() {
        setTitle("Incrementador de 3 en 3");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // Campo de texto para que el usuario ingrese el número inicial
        campoTexto = new JTextField();
        campoTexto.setBounds(100, 20, 100, 30);
        add(campoTexto);

        etiqueta = new JLabel("Número: " + contador);
        etiqueta.setBounds(100, 60, 150, 30);
        add(etiqueta);

        boton = new JButton("Incrementar");
        boton.setBounds(90, 100, 120, 30);
        add(boton);

        // Evento del botón
        boton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    // Si el campo de texto no está vacío, actualizar el contador
                    if (!campoTexto.getText().isEmpty()) {
                        contador = Integer.parseInt(campoTexto.getText());
                    }
                    contador += 3;  // Incrementamos el número en 3
                    etiqueta.setText("Número: " + contador);

                    // Limpiar el campo de texto para evitar que el usuario cambie el número base
                    campoTexto.setText("");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Por favor, ingrese un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new pant2();
    }
}
