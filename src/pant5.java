import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class pant5 extends JFrame {
    private JLabel etiqueta;
    private JButton boton;
    private JTextArea areaTexto;

    public pant5 () {
        setTitle("Práctica 3-3");
        setSize(400, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Crear la etiqueta
        etiqueta = new JLabel("Etiqueta");
        etiqueta.setBounds(50, 30, 200, 30);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(Color.CYAN);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        add(etiqueta);

        // Crear el botón
        boton = new JButton("Pincha aquí");
        boton.setBounds(50, 80, 120, 30);
        add(boton);

        // Crear el área de texto
        areaTexto = new JTextArea();
        areaTexto.setBounds(50, 130, 300, 100);
        areaTexto.setEditable(false);
        add(areaTexto);

        // Eventos de la etiqueta
        etiqueta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                areaTexto.append("Mouse ha entrado en la etiqueta\n");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                areaTexto.append("Mouse ha salido de la etiqueta\n");
            }
        });

        // Evento del botón
        boton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                areaTexto.append("Botón presionado\n");
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new pant5 ().setVisible(true);
        });
    }
}
