package com.ismael.pantalla.registro;

import com.ismael.conexion.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Cliente extends JFrame {
    private JTextField txtNombre, txtCedula, txtTelefono;
    private JComboBox<String> comboTipoCliente;
    private JTable tablaConsulta;
    private DefaultTableModel modeloTablaConsulta;
    private JPanel panelRegistroModificar;
    private JPanel panelConsulta;
    private JButton btnGuardar, btnLimpiar;
    private JButton btnBuscarNombre, btnBuscarID, btnBuscarIDBtn, btnMostrarTodosConsulta, btnAceptarConsulta;
    private JTextField txtBuscarNombre, txtBuscarID;

    public Cliente() {
        setTitle("Registro de Cliente");
        // setSize(750, 500); // Se comenta o elimina esta línea
        setExtendedState(JFrame.MAXIMIZED_BOTH); // <-- SE AÑADE ESTA LÍNEA PARA PANTALLA COMPLETA
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Buena práctica para que el programa termine al cerrar la ventana
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        panelRegistroModificar = new JPanel(new BorderLayout());
        panelRegistroModificar.setBackground(Color.WHITE);

        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBackground(Color.WHITE);
        GridBagConstraints gbcCampos = new GridBagConstraints();
        gbcCampos.insets = new Insets(5, 10, 5, 10);
        gbcCampos.anchor = GridBagConstraints.WEST;
        gbcCampos.fill = GridBagConstraints.NONE;
        gbcCampos.weightx = 0.0;

        JLabel lblTituloRegistro = new JLabel("Registro de Cliente", JLabel.CENTER);
        lblTituloRegistro.setFont(new Font("Arial Black", Font.BOLD, 26));
        lblTituloRegistro.setForeground(new Color(217, 28, 42));
        panelRegistroModificar.add(lblTituloRegistro, BorderLayout.NORTH);

        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbcCampos.gridx = 0;
        gbcCampos.gridy = 0;
        panelCampos.add(lblNombre, gbcCampos);
        txtNombre = new JTextField(20);
        txtNombre.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbcCampos.gridx = 1;
        panelCampos.add(txtNombre, gbcCampos);

        JLabel lblCedula = new JLabel("Cédula:");
        lblCedula.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbcCampos.gridx = 0;
        gbcCampos.gridy = 1;
        panelCampos.add(lblCedula, gbcCampos);
        txtCedula = new JTextField(20);
        txtCedula.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbcCampos.gridx = 1;
        panelCampos.add(txtCedula, gbcCampos);

        JLabel lblTipoCliente = new JLabel("Tipo Cliente:");
        lblTipoCliente.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbcCampos.gridx = 0;
        gbcCampos.gridy = 2;
        panelCampos.add(lblTipoCliente, gbcCampos);
        comboTipoCliente = new JComboBox<>(new String[]{"Comun", "Marca"});
        comboTipoCliente.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbcCampos.gridx = 1;
        panelCampos.add(comboTipoCliente, gbcCampos);

        JLabel lblTelefono = new JLabel("Teléfono:");
        lblTelefono.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbcCampos.gridx = 0;
        gbcCampos.gridy = 3;
        panelCampos.add(lblTelefono, gbcCampos);
        txtTelefono = new JTextField(20);
        txtTelefono.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbcCampos.gridx = 1;
        panelCampos.add(txtTelefono, gbcCampos);

        panelRegistroModificar.add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotonesAccion = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotonesAccion.setBackground(Color.WHITE);

        btnGuardar = crearBoton("Guardar");
        btnLimpiar = crearBoton("Limpiar");

        panelBotonesAccion.add(btnGuardar);
        panelBotonesAccion.add(btnLimpiar);

        panelRegistroModificar.add(panelBotonesAccion, BorderLayout.SOUTH);

        // Panel de consulta
        panelConsulta = new JPanel(new BorderLayout());
        panelConsulta.setBackground(Color.LIGHT_GRAY);

        JPanel panelBusquedaConsulta = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusquedaConsulta.setBackground(Color.LIGHT_GRAY);

        JLabel lblBuscarNombreConsulta = new JLabel("Buscar por Nombre:");
        lblBuscarNombreConsulta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtBuscarNombre = new JTextField(15);
        txtBuscarNombre.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnBuscarNombre = crearBoton("Buscar");

        JLabel lblBuscarIDConsulta = new JLabel("Buscar por ID:");
        lblBuscarIDConsulta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtBuscarID = new JTextField(10);
        txtBuscarID.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnBuscarIDBtn = crearBoton("Buscar");

        panelBusquedaConsulta.add(lblBuscarNombreConsulta);
        panelBusquedaConsulta.add(txtBuscarNombre);
        panelBusquedaConsulta.add(btnBuscarNombre);
        panelBusquedaConsulta.add(lblBuscarIDConsulta);
        panelBusquedaConsulta.add(txtBuscarID);
        panelBusquedaConsulta.add(btnBuscarIDBtn);

        panelConsulta.add(panelBusquedaConsulta, BorderLayout.NORTH);

        String[] columnasConsulta = {"ClienteID", "Nombre", "Cédula", "Tipo Cliente", "Teléfono"};
        modeloTablaConsulta = new DefaultTableModel(columnasConsulta, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaConsulta = new JTable(modeloTablaConsulta);
        tablaConsulta.setRowHeight(22);
        tablaConsulta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaConsulta.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaConsulta.getTableHeader().setBackground(new Color(217, 28, 42));
        tablaConsulta.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPaneConsulta = new JScrollPane(tablaConsulta);
        panelConsulta.add(scrollPaneConsulta, BorderLayout.CENTER);

        JPanel panelBotonesConsulta = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotonesConsulta.setBackground(Color.LIGHT_GRAY);

        btnMostrarTodosConsulta = crearBoton("Mostrar Todos");
        btnAceptarConsulta = crearBoton("Aceptar");

        panelBotonesConsulta.add(btnMostrarTodosConsulta);
        panelBotonesConsulta.add(btnAceptarConsulta);

        panelConsulta.add(panelBotonesConsulta, BorderLayout.SOUTH);

        tabbedPane.addTab("Nuevo / Modificar", panelRegistroModificar);
        tabbedPane.addTab("Consulta", panelConsulta);

        getContentPane().add(tabbedPane, BorderLayout.CENTER);

        // Acciones
        btnGuardar.addActionListener(e -> guardarCliente());
        btnLimpiar.addActionListener(e -> limpiarCamposRegistro());

        btnBuscarNombre.addActionListener(e -> buscarClientePorNombre());
        btnBuscarIDBtn.addActionListener(e -> buscarClientePorID());
        btnMostrarTodosConsulta.addActionListener(e -> cargarTodosClientes());

        btnAceptarConsulta.addActionListener(e -> mostrarClienteSeleccionado(tabbedPane));

        tablaConsulta.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int fila = tablaConsulta.getSelectedRow();
                if (fila >= 0) {
                    tabbedPane.setSelectedIndex(0);
                    cargarClienteEnFormulario(fila);
                }
            }
        });

        // Cargar todos los clientes inicialmente
        cargarTodosClientes();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        boton.setBackground(new Color(217, 28, 42));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(120, 30));
        return boton;
    }

    private void limpiarCamposRegistro() {
        txtNombre.setText("");
        txtCedula.setText("");
        comboTipoCliente.setSelectedIndex(0);
        txtTelefono.setText("");
    }

    private boolean validarCedula(String cedula) {
        return cedula.matches("\\d{3}-\\d{7}-\\d");
    }

    private boolean validarTelefono(String telefono) {
        return telefono.matches("\\d{3}-\\d{3}-\\d{4}");
    }

    private void guardarCliente() {
        String nombre = txtNombre.getText().trim();
        String cedula = txtCedula.getText().trim();
        String tipoCliente = (String) comboTipoCliente.getSelectedItem();
        String telefono = txtTelefono.getText().trim();

        if (nombre.isEmpty() || cedula.isEmpty() || tipoCliente.isEmpty() || telefono.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.");
            return;
        }

        if (!validarCedula(cedula)) {
            JOptionPane.showMessageDialog(this, "Cédula inválida. Debe tener el formato 000-0000000-0");
            return;
        }

        if (!validarTelefono(telefono)) {
            JOptionPane.showMessageDialog(this, "Teléfono inválido. Debe tener el formato 000-000-0000");
            return;
        }

        try (Connection con = conexion.obtenerConexion()) {
            con.setAutoCommit(false);

            String sqlInsertTarjeta = "INSERT INTO [super].[dbo].[tarjeta_puntos] (puntos_acomulados, fecha_creacion, fecha_vencimiento, estado) VALUES (?, ?, ?, ?)";
            try (PreparedStatement psTarjeta = con.prepareStatement(sqlInsertTarjeta, PreparedStatement.RETURN_GENERATED_KEYS)) {
                psTarjeta.setBigDecimal(1, new java.math.BigDecimal("100.00"));
                Date fechaActual = new Date();
                java.sql.Date sqlFechaCreacion = new java.sql.Date(fechaActual.getTime());
                psTarjeta.setDate(2, sqlFechaCreacion);

                long cincoAniosMs = 5L * 365 * 24 * 60 * 60 * 1000;
                java.sql.Date sqlFechaVencimiento = new java.sql.Date(fechaActual.getTime() + cincoAniosMs);
                psTarjeta.setDate(3, sqlFechaVencimiento);

                psTarjeta.setString(4, "activo");

                int filasTarjeta = psTarjeta.executeUpdate();

                if (filasTarjeta == 0) {
                    con.rollback();
                    JOptionPane.showMessageDialog(this, "Error al crear la tarjeta de puntos.");
                    return;
                }

                int idTarjetaPuntos;
                try (ResultSet rsKeys = psTarjeta.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        idTarjetaPuntos = rsKeys.getInt(1);
                    } else {
                        con.rollback();
                        JOptionPane.showMessageDialog(this, "No se pudo obtener el ID de la tarjeta de puntos.");
                        return;
                    }
                }

                String sqlInsertCliente = "INSERT INTO [super].[dbo].[cliente] (nombre_completo, cedula, tipo_cliente, id_tarjeta_puntos, telefono) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psCliente = con.prepareStatement(sqlInsertCliente)) {
                    psCliente.setString(1, nombre);
                    psCliente.setString(2, cedula);
                    psCliente.setString(3, tipoCliente);
                    psCliente.setInt(4, idTarjetaPuntos);
                    psCliente.setString(5, telefono);

                    int filasCliente = psCliente.executeUpdate();

                    if (filasCliente == 0) {
                        con.rollback();
                        JOptionPane.showMessageDialog(this, "Error al crear el cliente.");
                        return;
                    }
                }
                con.commit();
                JOptionPane.showMessageDialog(this, "Cliente registrado correctamente.");
                limpiarCamposRegistro();
                cargarTodosClientes();
            } catch (SQLException ex) {
                con.rollback();
                JOptionPane.showMessageDialog(this, "Error en la base de datos: " + ex.getMessage());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al conectar a la base de datos: " + ex.getMessage());
        }
    }

    private void cargarTodosClientes() {
        modeloTablaConsulta.setRowCount(0);
        String sql = "SELECT id, nombre_completo, cedula, tipo_cliente, telefono FROM [super].[dbo].[cliente] ORDER BY id";
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] fila = {
                        rs.getInt("id"),
                        rs.getString("nombre_completo"),
                        rs.getString("cedula"),
                        rs.getString("tipo_cliente"),
                        rs.getString("telefono")
                };
                modeloTablaConsulta.addRow(fila);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + ex.getMessage());
        }
    }

    private void buscarClientePorNombre() {
        String nombre = txtBuscarNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un nombre para buscar.");
            return;
        }
        modeloTablaConsulta.setRowCount(0);
        String sql = "SELECT id, nombre_completo, cedula, tipo_cliente, telefono FROM [super].[dbo].[cliente] WHERE nombre_completo LIKE ? ORDER BY id";
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean encontrado = false;
                while (rs.next()) {
                    encontrado = true;
                    Object[] fila = {
                            rs.getInt("id"),
                            rs.getString("nombre_completo"),
                            rs.getString("cedula"),
                            rs.getString("tipo_cliente"),
                            rs.getString("telefono")
                    };
                    modeloTablaConsulta.addRow(fila);
                }
                if (!encontrado) {
                    JOptionPane.showMessageDialog(this, "Cliente no encontrado.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la búsqueda: " + ex.getMessage());
        }
    }

    private void buscarClientePorID() {
        String idStr = txtBuscarID.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un ID para buscar.");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un ID válido.");
            return;
        }
        modeloTablaConsulta.setRowCount(0);
        String sql = "SELECT id, nombre_completo, cedula, tipo_cliente, telefono FROM [super].[dbo].[cliente] WHERE id = ?";
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Object[] fila = {
                            rs.getInt("id"),
                            rs.getString("nombre_completo"),
                            rs.getString("cedula"),
                            rs.getString("tipo_cliente"),
                            rs.getString("telefono")
                    };
                    modeloTablaConsulta.addRow(fila);
                } else {
                    JOptionPane.showMessageDialog(this, "Cliente con ID " + id + " no encontrado.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la búsqueda: " + ex.getMessage());
        }
    }

    private void mostrarClienteSeleccionado(JTabbedPane tabbedPane) {
        int fila = tablaConsulta.getSelectedRow();
        if (fila >= 0) {
            tabbedPane.setSelectedIndex(0);
            cargarClienteEnFormulario(fila);
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente en la tabla de Consulta.");
        }
    }

    private void cargarClienteEnFormulario(int fila) {
        txtNombre.setText(modeloTablaConsulta.getValueAt(fila, 1).toString());
        txtCedula.setText(modeloTablaConsulta.getValueAt(fila, 2).toString());
        comboTipoCliente.setSelectedItem(modeloTablaConsulta.getValueAt(fila, 3).toString());
        txtTelefono.setText(modeloTablaConsulta.getValueAt(fila, 4).toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Cliente ventana = new Cliente();
            ventana.setVisible(true);
        });
    }
}