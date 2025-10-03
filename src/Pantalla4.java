import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Pantalla4 {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Registro de JTextArea y JPasswordField");
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(34, 40, 49));

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(8, 1, 5, 5));
        panel.setBackground(new Color(57, 62, 70));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel labelFrase = new JLabel("Frase:");
        labelFrase.setForeground(Color.WHITE);
        JTextArea textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JButton buttonFrase = new JButton("ACEPTAR");
        buttonFrase.setBackground(new Color(0, 173, 181));
        buttonFrase.setForeground(Color.WHITE);
        JLabel labelFraseSalida = new JLabel("", SwingConstants.CENTER);
        labelFraseSalida.setForeground(Color.WHITE);
        labelFraseSalida.setBorder(BorderFactory.createLineBorder(Color.ORANGE));

        JLabel labelPass = new JLabel("Contraseña:");
        labelPass.setForeground(Color.WHITE);
        JPasswordField passwordField = new JPasswordField(10);
        JButton buttonPass = new JButton("ACEPTAR");
        buttonPass.setBackground(new Color(0, 173, 181));
        buttonPass.setForeground(Color.WHITE);
        JLabel labelPassSalida = new JLabel("", SwingConstants.CENTER);
        labelPassSalida.setForeground(Color.WHITE);
        labelPassSalida.setBorder(BorderFactory.createLineBorder(Color.ORANGE));

        buttonFrase.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                labelFraseSalida.setText(textArea.getText());
            }
        });

        buttonPass.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                labelPassSalida.setText(new String(passwordField.getPassword()));
            }
        });

        panel.add(labelFrase);
        panel.add(textArea);
        panel.add(buttonFrase);
        panel.add(labelFraseSalida);
        panel.add(labelPass);
        panel.add(passwordField);
        panel.add(buttonPass);
        panel.add(labelPassSalida);

        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }
}
