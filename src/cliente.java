import com.ismael.conexion.conexion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class cliente extends JFrame {
    private JTextField txtId, txtNombre, txtCedula, txtTipoCliente, txtIdTarjeta;
    private JButton btnGuardar;

    // Conexión a SQL Server
    private Connection conn;

    public cliente() {
        setTitle("Registro de Cliente");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 2));

        // Crear campos
        add(new JLabel("ID:"));
        txtId = new JTextField();
        add(txtId);

        add(new JLabel("Nombre Completo:"));
        txtNombre = new JTextField();
        add(txtNombre);

        add(new JLabel("Cédula:"));
        txtCedula = new JTextField();
        add(txtCedula);

        add(new JLabel("Tipo de Cliente:"));
        txtTipoCliente = new JTextField();
        add(txtTipoCliente);

        add(new JLabel("ID Tarjeta Puntos:"));
        txtIdTarjeta = new JTextField();
        add(txtIdTarjeta);

        btnGuardar = new JButton("Guardar Cliente");
        add(btnGuardar);

        // Espacio vacío para cuadrar bien
        add(new JLabel(""));

        // Conectar a la base de datos
        conectarBD();

        // Acción del botón
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarCliente();
            }
        });
    }

    private void conectarBD() {
        try {
            conn = conexion.obtenerConexion();  // <-- AHORA se entiende bien: 'com.ismael.conexion.conexion' es la clase
            System.out.println("Conexión exitosa desde ClienteFormulario.");
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }

    private void guardarCliente() {
        try {
            String sql = "INSERT INTO cliente (id, nombre_completo, cedula, tipo_cliente, id_tarjeta_puntos) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement statement = conn.prepareStatement(sql);

            statement.setInt(1, Integer.parseInt(txtId.getText()));
            statement.setString(2, txtNombre.getText());
            statement.setString(3, txtCedula.getText());
            statement.setString(4, txtTipoCliente.getText());
            statement.setInt(5, Integer.parseInt(txtIdTarjeta.getText()));

            int filasInsertadas = statement.executeUpdate();
            if (filasInsertadas > 0) {
                JOptionPane.showMessageDialog(this, "Cliente guardado exitosamente.");
                limpiarCampos();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar cliente: " + ex.getMessage());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID y ID Tarjeta deben ser números enteros.");
        }
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtCedula.setText("");
        txtTipoCliente.setText("");
        txtIdTarjeta.setText("");
    }

    public static void main(String[] args) {
        cliente formulario = new cliente();
        formulario.setVisible(true);
    }
}
