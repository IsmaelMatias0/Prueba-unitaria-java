import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;

public class Pantalla5 {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Registro de JCheckBox y JTable");
        frame.setSize(450, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(34, 40, 49));

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(10, 1, 5, 5));
        panel.setBackground(new Color(57, 62, 70));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Estado con JCheckBox
        JLabel estadoLabel = new JLabel("Estado:");
        estadoLabel.setForeground(Color.WHITE);
        JCheckBox activoCheck = new JCheckBox("Activo");
        JCheckBox procesoCheck = new JCheckBox("Proceso");
        JCheckBox inactivoCheck = new JCheckBox("Inactivo");
        activoCheck.setBackground(new Color(57, 62, 70));
        procesoCheck.setBackground(new Color(57, 62, 70));
        inactivoCheck.setBackground(new Color(57, 62, 70));
        activoCheck.setForeground(Color.WHITE);
        procesoCheck.setForeground(Color.WHITE);
        inactivoCheck.setForeground(Color.WHITE);
        JButton estadoButton = new JButton("ACEPTAR");
        estadoButton.setBackground(new Color(0, 173, 181));
        estadoButton.setForeground(Color.WHITE);
        JLabel estadoSalida = new JLabel("", SwingConstants.CENTER);
        estadoSalida.setForeground(Color.WHITE);
        estadoSalida.setBorder(BorderFactory.createLineBorder(Color.ORANGE));

        // Permitir solo un check seleccionado a la vez
        activoCheck.addActionListener(e -> {
            if (activoCheck.isSelected()) {
                procesoCheck.setSelected(false);
                inactivoCheck.setSelected(false);
            }
        });

        procesoCheck.addActionListener(e -> {
            if (procesoCheck.isSelected()) {
                activoCheck.setSelected(false);
                inactivoCheck.setSelected(false);
            }
        });

        inactivoCheck.addActionListener(e -> {
            if (inactivoCheck.isSelected()) {
                activoCheck.setSelected(false);
                procesoCheck.setSelected(false);
            }
        });

        estadoButton.addActionListener(e -> {
            String estadoSeleccionado = "";
            if (activoCheck.isSelected()) estadoSeleccionado += "Activo ";
            if (procesoCheck.isSelected()) estadoSeleccionado += "Proceso ";
            if (inactivoCheck.isSelected()) estadoSeleccionado += "Inactivo ";
            estadoSalida.setText(estadoSeleccionado.trim());
        });

        // Código, Descripción y Cantidad en una sola línea
        JPanel inputPanel = new JPanel(new GridLayout(1, 6, 5, 5));
        inputPanel.setBackground(new Color(57, 62, 70));

        JLabel codigoLabel = new JLabel("Código:");
        codigoLabel.setForeground(Color.WHITE);
        JTextField codigoField = new JTextField(5);

        JLabel descripcionLabel = new JLabel("Descripción:");
        descripcionLabel.setForeground(Color.WHITE);
        JTextField descripcionField = new JTextField(10);

        JLabel cantidadLabel = new JLabel("Cantidad:");
        cantidadLabel.setForeground(Color.WHITE);
        JTextField cantidadField = new JTextField(5);

        inputPanel.add(codigoLabel);
        inputPanel.add(codigoField);
        inputPanel.add(descripcionLabel);
        inputPanel.add(descripcionField);
        inputPanel.add(cantidadLabel);
        inputPanel.add(cantidadField);

        // Botón para agregar
        JButton agregarButton = new JButton("ACEPTAR");
        agregarButton.setBackground(new Color(0, 173, 181));
        agregarButton.setForeground(Color.WHITE);

        // Tabla
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Código", "Descripción", "Cantidad"}, 0);
        JTable table = new JTable(tableModel );
        JScrollPane scrollPane = new JScrollPane(table);
        

        agregarButton.addActionListener(e -> {
            String codigo = codigoField.getText();
            String descripcion = descripcionField.getText();
            String cantidad = cantidadField.getText();
            if (!codigo.isEmpty() && !descripcion.isEmpty() && !cantidad.isEmpty()) {
                tableModel.addRow(new Object[]{codigo, descripcion, cantidad});
                codigoField.setText("");
                descripcionField.setText("");
                cantidadField.setText("");
            } else {
                JOptionPane.showMessageDialog(frame, "Todos los campos deben estar llenos.");
            }
        });

        panel.add(estadoLabel);
        panel.add(activoCheck);
        panel.add(procesoCheck);
        panel.add(inactivoCheck);
        panel.add(estadoButton);
        panel.add(estadoSalida);
        panel.add(inputPanel);
        panel.add(agregarButton);
        panel.add(scrollPane);

        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }
}
