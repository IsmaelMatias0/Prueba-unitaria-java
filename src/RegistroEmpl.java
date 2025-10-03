import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class RegistroEmpl extends JFrame {

    private JTextField txtNombre, txtCedula, txtFechaNac, txtTelefono, txtEmail;
    private JTextField txtProvincia, txtMunicipio, txtSector, txtBarrio, txtCalle, txtNumeroCasa;
    private JTextField txtFechaIngreso, txtPuesto, txtSueldo;
    private JRadioButton rbMasculino, rbFemenino;
    private JComboBox<String> cbDepartamento;
    private ButtonGroup grupoSexo;

    public RegistroEmpl() {
        setTitle("Registro de Empleado");
        setSize(800, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;

        txtNombre = new JTextField(20);
        txtCedula = new JTextField(20);
        txtFechaNac = new JTextField(20);
        txtTelefono = new JTextField(20);
        txtEmail = new JTextField(20);
        txtProvincia = new JTextField(20);
        txtMunicipio = new JTextField(20);
        txtSector = new JTextField(20);
        txtBarrio = new JTextField(20);
        txtCalle = new JTextField(20);
        txtNumeroCasa = new JTextField(20);
        txtFechaIngreso = new JTextField(20);
        txtPuesto = new JTextField(20);
        txtSueldo = new JTextField(20);

        rbMasculino = new JRadioButton("Masculino");
        rbFemenino = new JRadioButton("Femenino");
        grupoSexo = new ButtonGroup();
        grupoSexo.add(rbMasculino);
        grupoSexo.add(rbFemenino);

        cbDepartamento = new JComboBox<>(new String[]{"Administración", "Ventas", "TI", "RRHH", "Finanzas"});

        // Método para agregar un label y un campo
        addRow(panel, gbc, y++, "Nombre Completo:", txtNombre);
        addRow(panel, gbc, y++, "Cédula (024-4567890-1):", txtCedula);
        addRow(panel, gbc, y++, "Fecha de Nacimiento (YYYY-MM-DD):", txtFechaNac);

        gbc.gridx = 0;
        gbc.gridy = y;
        panel.add(new JLabel("Sexo:"), gbc);
        gbc.gridx = 1;
        JPanel sexoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        sexoPanel.add(rbMasculino);
        sexoPanel.add(rbFemenino);
        panel.add(sexoPanel, gbc);
        y++;

        addRow(panel, gbc, y++, "Teléfono (809-111-2233):", txtTelefono);
        addRow(panel, gbc, y++, "Email:", txtEmail);
        addRow(panel, gbc, y++, "Provincia:", txtProvincia);
        addRow(panel, gbc, y++, "Municipio:", txtMunicipio);
        addRow(panel, gbc, y++, "Sector:", txtSector);
        addRow(panel, gbc, y++, "Barrio:", txtBarrio);
        addRow(panel, gbc, y++, "Calle:", txtCalle);
        addRow(panel, gbc, y++, "Número de casa:", txtNumeroCasa);
        addRow(panel, gbc, y++, "Fecha de Ingreso (YYYY-MM-DD):", txtFechaIngreso);

        gbc.gridx = 0;
        gbc.gridy = y;
        panel.add(new JLabel("Departamento:"), gbc);
        gbc.gridx = 1;
        panel.add(cbDepartamento, gbc);
        y++;

        addRow(panel, gbc, y++, "Puesto:", txtPuesto);
        addRow(panel, gbc, y++, "Sueldo:", txtSueldo);

        // Botones
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnSalir = new JButton("Salir");

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnNuevo);
        btnPanel.add(btnGuardar);
        btnPanel.add(btnCancelar);
        btnPanel.add(btnSalir);

        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);

        // Eventos
        btnNuevo.addActionListener(e -> limpiarCampos());
        btnCancelar.addActionListener(e -> limpiarCampos());
        btnSalir.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int y, String label, JTextField textField) {
        gbc.gridx = 0;
        gbc.gridy = y;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(textField, gbc);
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtCedula.setText("");
        txtFechaNac.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtProvincia.setText("");
        txtMunicipio.setText("");
        txtSector.setText("");
        txtBarrio.setText("");
        txtCalle.setText("");
        txtNumeroCasa.setText("");
        txtFechaIngreso.setText("");
        txtPuesto.setText("");
        txtSueldo.setText("");
        grupoSexo.clearSelection();
        cbDepartamento.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegistroEmpl());
    }
}
