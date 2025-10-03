import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class pant4 extends JFrame {
    private JTextField campo1, campo2;
    private JLabel resultadoLabel;

    public pant4() {
        setTitle("Suma y Resta");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        campo1 = new JTextField(5);
        campo2 = new JTextField(5);
        JButton sumarBtn = new JButton("Sumar");
        JButton restarBtn = new JButton("Restar");
        resultadoLabel = new JLabel("El resultado de la operación es: ");

        sumarBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                operar(true);
            }
        });

        restarBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                operar(false);
            }
        });

        add(campo1);
        add(campo2);
        add(sumarBtn);
        add(restarBtn);
        add(resultadoLabel);

        setVisible(true);
    }

    private void operar(boolean esSuma) {
        try {
            int num1 = Integer.parseInt(campo1.getText());
            int num2 = Integer.parseInt(campo2.getText());
            int resultado = esSuma ? num1 + num2 : num1 - num2;
            resultadoLabel.setText("El resultado de la operación es: " + resultado);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese números válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new pant4();
    }
}
