package com.ismael.pantalla.registro;

import com.ismael.conexion.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import javax.swing.border.TitledBorder;
import javax.swing.ImageIcon;

public class RegistroEmpleado extends JFrame {
    private static HashMap<String, String> usuarios = new HashMap<>();
    private static HashMap<String, String> tiposUsuarios = new HashMap<>();
    private JTable tablaEmpleados;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombreCompleto, txtTelefono, txtEmail;
    private JComboBox<Integer> comboDepartamento, comboPuesto;
    private JTextField txtFechaIngreso, txtSueldo, txtFechaNacimiento,
            txtUsuario, txtDNI, txtProvincia, txtCiudad, txtSector, txtBarrio, txtCalle, txtCasa;
    private JPasswordField passwordField;
    private JRadioButton radioMasculino, radioFemenino, radioActivo, radioInactivo;
    private JTextField tipoUsuarioField;

    public RegistroEmpleado() {
        setTitle("Registro de Empleados");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // Cambiar la fuente de todo el JFrame a una fuente más "linda"
        Font niceFont = new Font("Segoe UI", Font.PLAIN, 14);
        // Aplicar fuente a UIManager para que afecte todos los componentes por defecto
        UIManager.put("Button.font", niceFont);
        UIManager.put("Label.font", niceFont);
        UIManager.put("TextField.font", niceFont);
        UIManager.put("TextArea.font", niceFont);
        UIManager.put("ComboBox.font", niceFont);
        UIManager.put("RadioButton.font", niceFont);
        UIManager.put("TabbedPane.font", niceFont);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(0xE0F2F7));
        JTabbedPane tabs = new JTabbedPane();

        // --- PESTAÑA REGISTRO ---
        JPanel panelRegistro = new JPanel(new BorderLayout());
        panelRegistro.setBackground(new Color(0xF5F5F5));
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(0xF5F5F5));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Panel para la primera columna
        JPanel col1Panel = new JPanel(new GridBagLayout());
        col1Panel.setBackground(new Color(0xF5F5F5));
        col1Panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0xD21919)), "Información Personal", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(0xD21919)));
        GridBagConstraints gbcCol1 = new GridBagConstraints();
        gbcCol1.insets = new Insets(5, 5, 5, 5);
        gbcCol1.fill = GridBagConstraints.HORIZONTAL;
        gbcCol1.weightx = 1.0;

        int yCol1 = 0;
        gbcCol1.gridx = 0; gbcCol1.gridy = yCol1++;

        gbcCol1.gridx = 0; gbcCol1.gridy = yCol1++;
        col1Panel.add(new JLabel("Nombre Completo: *"), gbcCol1);
        gbcCol1.gridx = 1;
        txtNombreCompleto = new JTextField(20);
        setLetterFilter(txtNombreCompleto);
        col1Panel.add(txtNombreCompleto, gbcCol1);

        gbcCol1.gridx = 0; gbcCol1.gridy = yCol1++;
        col1Panel.add(new JLabel("Cédula: *"), gbcCol1);
        gbcCol1.gridx = 1;
        txtDNI = new JTextField(20);
        // Allow digits and hyphen for cédula
        ((AbstractDocument) txtDNI.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[\\d-]+")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[\\d-]+")) super.replace(fb, offset, length, string, attr);
            }
        });
        col1Panel.add(txtDNI, gbcCol1);

        gbcCol1.gridx = 0; gbcCol1.gridy = yCol1++;
        col1Panel.add(new JLabel("Fecha de Nacimiento:"), gbcCol1);
        gbcCol1.gridx = 1;
        txtFechaNacimiento = new JTextField(20);
        setDateFilter(txtFechaNacimiento);
        col1Panel.add(txtFechaNacimiento, gbcCol1);

        gbcCol1.gridx = 0; gbcCol1.gridy = yCol1++;
        col1Panel.add(new JLabel("Sexo:"), gbcCol1);
        gbcCol1.gridx = 1;
        JPanel sexoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sexoPanel.setBackground(new Color(0xF5F5F5));
        ButtonGroup sexoGroup = new ButtonGroup();
        radioMasculino = new JRadioButton("Masculino", true);
        radioFemenino = new JRadioButton("Femenino");
        sexoGroup.add(radioMasculino); sexoGroup.add(radioFemenino);
        sexoPanel.add(radioMasculino); sexoPanel.add(radioFemenino);
        col1Panel.add(sexoPanel, gbcCol1);

        JPanel col1ContactoPanel = new JPanel(new GridBagLayout());
        col1ContactoPanel.setBackground(new Color(0xF5F5F5));
        col1ContactoPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0xD21919)), "Información de Contacto", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(0xD21919)));
        GridBagConstraints gbcCol1Contacto = new GridBagConstraints();
        gbcCol1Contacto.insets = new Insets(5, 5, 5, 5);
        gbcCol1Contacto.fill = GridBagConstraints.HORIZONTAL;
        gbcCol1Contacto.weightx = 1.0;
        int yCol1Contacto = 0;

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Teléfono:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        txtTelefono = new JTextField(20);
        // Allow digits and hyphen for phone number
        ((AbstractDocument) txtTelefono.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[\\d-]+")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[\\d-]+")) super.replace(fb, offset, length, string, attr);
            }
        });
        col1ContactoPanel.add(txtTelefono, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Email:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        txtEmail = new JTextField(20);
        col1ContactoPanel.add(txtEmail, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Provincia:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        setLetterFilter(txtProvincia = new JTextField(20));
        col1ContactoPanel.add(txtProvincia, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Ciudad:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        setLetterFilter(txtCiudad = new JTextField(20));
        col1ContactoPanel.add(txtCiudad, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Sector:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        setLetterFilter(txtSector = new JTextField(20));
        col1ContactoPanel.add(txtSector, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Barrio:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        setLetterFilter(txtBarrio = new JTextField(20));
        col1ContactoPanel.add(txtBarrio, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Calle:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        setLetterFilter(txtCalle = new JTextField(20));
        col1ContactoPanel.add(txtCalle, gbcCol1Contacto);

        gbcCol1Contacto.gridx = 0; gbcCol1Contacto.gridy = yCol1Contacto++;
        col1ContactoPanel.add(new JLabel("Casa:"), gbcCol1Contacto);
        gbcCol1Contacto.gridx = 1;
        txtCasa = new JTextField(20);
        // Accept digits, letters, and some characters for house number
        ((AbstractDocument) txtCasa.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[\\w\\s-]+")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[\\w\\s-]+")) super.replace(fb, offset, length, string, attr);
            }
        });
        col1ContactoPanel.add(txtCasa, gbcCol1Contacto);

        // Panel para la segunda columna
        JPanel col2Panel = new JPanel(new GridBagLayout());
        col2Panel.setBackground(new Color(0xF5F5F5));
        col2Panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0xD21919)), "Información Laboral", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(0xD21919)));
        GridBagConstraints gbcCol2 = new GridBagConstraints();
        gbcCol2.insets = new Insets(5, 5, 5, 5);
        gbcCol2.fill = GridBagConstraints.HORIZONTAL;
        gbcCol2.weightx = 1.0;

        int yCol2 = 0;
        gbcCol2.gridx = 0; gbcCol2.gridy = yCol2++;
        col2Panel.add(new JLabel("Fecha de Ingreso:"), gbcCol2);
        gbcCol2.gridx = 1;
        txtFechaIngreso = new JTextField(20);
        setDateFilter(txtFechaIngreso);
        col2Panel.add(txtFechaIngreso, gbcCol2);

        gbcCol2.gridx = 0; gbcCol2.gridy = yCol2++;
        col2Panel.add(new JLabel("Departamento:"), gbcCol2);
        gbcCol2.gridx = 1;
        comboDepartamento = new JComboBox<>();
        col2Panel.add(comboDepartamento, gbcCol2);

        gbcCol2.gridx = 0; gbcCol2.gridy = yCol2++;
        col2Panel.add(new JLabel("Puesto:"), gbcCol2);
        gbcCol2.gridx = 1;
        comboPuesto = new JComboBox<>();
        col2Panel.add(comboPuesto, gbcCol2);

        gbcCol2.gridx = 0; gbcCol2.gridy = yCol2++;
        col2Panel.add(new JLabel("Sueldo:"), gbcCol2);
        gbcCol2.gridx = 1;
        txtSueldo = new JTextField(20);
        setDecimalFilter(txtSueldo);
        col2Panel.add(txtSueldo, gbcCol2);

        JPanel col2AccesoPanel = new JPanel(new GridBagLayout());
        col2AccesoPanel.setBackground(new Color(0xF5F5F5));
        col2AccesoPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0xD21919)), "Información de Acceso", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(0xD21919)));
        GridBagConstraints gbcCol2Acceso = new GridBagConstraints();
        gbcCol2Acceso.insets = new Insets(5, 5, 5, 5);
        gbcCol2Acceso.fill = GridBagConstraints.HORIZONTAL;
        gbcCol2Acceso.weightx = 1.0;
        int yCol2Acceso = 0;

        gbcCol2Acceso.gridx = 0; gbcCol2Acceso.gridy = yCol2Acceso++;
        col2AccesoPanel.add(new JLabel("Usuario:"), gbcCol2Acceso);
        gbcCol2Acceso.gridx = 1;
        txtUsuario = new JTextField(20);
        col2AccesoPanel.add(txtUsuario, gbcCol2Acceso);

        gbcCol2Acceso.gridx = 0; gbcCol2Acceso.gridy = yCol2Acceso++;
        col2AccesoPanel.add(new JLabel("Contraseña:"), gbcCol2Acceso);
        gbcCol2Acceso.gridx = 1;
        passwordField = new JPasswordField(20);
        col2AccesoPanel.add(passwordField, gbcCol2Acceso);

        gbcCol2Acceso.gridx = 0; gbcCol2Acceso.gridy = yCol2Acceso++;
        col2AccesoPanel.add(new JLabel("Tipo de Usuario:"), gbcCol2Acceso);
        gbcCol2Acceso.gridx = 1;
        tipoUsuarioField = new JTextField("ADMINISTRADOR", 20);
        tipoUsuarioField.setEditable(false);
        col2AccesoPanel.add(tipoUsuarioField, gbcCol2Acceso);

        gbcCol2Acceso.gridx = 0; gbcCol2Acceso.gridy = yCol2Acceso++;
        JPanel estadoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        estadoPanel.setBackground(new Color(0xF5F5F5));
        ButtonGroup estadoGroup = new ButtonGroup();
        radioActivo = new JRadioButton("ACTIVO", true);
        radioInactivo = new JRadioButton("INACTIVO");
        estadoGroup.add(radioActivo); estadoGroup.add(radioInactivo);
        estadoPanel.add(radioActivo); estadoPanel.add(radioInactivo);
        col2AccesoPanel.add(new JLabel("Estado:"), gbcCol2Acceso);
        gbcCol2Acceso.gridx = 1;
        col2AccesoPanel.add(estadoPanel, gbcCol2Acceso);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 1;
        formPanel.add(col1Panel, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.gridwidth = 1;
        formPanel.add(col2Panel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(col1ContactoPanel, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(col2AccesoPanel, gbc);

        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        botonesPanel.setBackground(new Color(0xF5F5F5));
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        String[] btnNombres = {"Nuevo", "Guardar", "Modificar", "Cancelar", "Salir"};
        String[] iconPaths = {"/iconos/mas (1).png", "/iconos/disco-flexible.png", "/iconos/editar.png", "/iconos/cerrar-sesion.png", "/iconos/boton-x.png"};
        for (int i = 0; i < btnNombres.length; i++) {
            JButton btn = new JButton(btnNombres[i]);
            if (getClass().getResource(iconPaths[i]) != null) {
                btn.setIcon(new ImageIcon(getClass().getResource(iconPaths[i])));
                btn.setHorizontalTextPosition(SwingConstants.RIGHT);
                btn.setIconTextGap(10);
            }
            btn.setPreferredSize(new Dimension(140, 35));
            // Botones rojos con texto blanco
            btn.setBackground(new Color(0xD21919));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setFont(niceFont.deriveFont(Font.BOLD, 14f));
            botonesPanel.add(btn);

            if ("Guardar".equals(btnNombres[i])) {
                btn.addActionListener(e -> guardarEmpleado());
            } else if ("Salir".equals(btnNombres[i])) {
                btn.addActionListener(e -> dispose());
            } else if ("Nuevo".equals(btnNombres[i]) || "Modificar".equals(btnNombres[i]) || "Cancelar".equals(btnNombres[i])) {
                btn.addActionListener(e -> limpiarCampos());
            }
        }
        formPanel.add(botonesPanel, gbc);

        panelRegistro.add(formPanel, BorderLayout.CENTER);

        tabs.addTab("Nuevo / modificar", panelRegistro);

        // --- PESTAÑA CONSULTA ---
        JPanel panelConsulta = new JPanel(new BorderLayout());
        panelConsulta.setBackground(new Color(0xF5F5F5));
        JLabel tituloConsulta = new JLabel("Consulta de Empleados", JLabel.CENTER);
        tituloConsulta.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tituloConsulta.setForeground(new Color(0xD21919));
        panelConsulta.add(tituloConsulta, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre Completo", "Cédula", "Sueldo"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaEmpleados = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaEmpleados);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(new Color(0xF5F5F5));
        panelTabla.setBorder(BorderFactory.createLineBorder(new Color(0xD21919), 2));
        panelTabla.add(scrollPane, BorderLayout.CENTER);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.setBackground(new Color(0xFFFFFF));
        JLabel lblBuscarNombre = new JLabel("Buscar por Nombre (Primer Nombre):");
        JTextField txtBuscarNombre = new JTextField(20);
        JButton btnBuscarNombre = new JButton("Buscar");

        JLabel lblBuscarId = new JLabel("Buscar por ID:");
        JTextField txtBuscarId = new JTextField(10);
        setNumericFilter(txtBuscarId);
        JButton btnBuscarId = new JButton("Buscar");

        // Botones buscar estilo rojo con texto blanco y fuente linda
        btnBuscarNombre.setBackground(new Color(0xD21919));
        btnBuscarNombre.setForeground(Color.WHITE);
        btnBuscarNombre.setFont(niceFont.deriveFont(Font.BOLD, 14f));
        btnBuscarNombre.setFocusPainted(false);
        btnBuscarId.setBackground(new Color(0xD21919));
        btnBuscarId.setForeground(Color.WHITE);
        btnBuscarId.setFont(niceFont.deriveFont(Font.BOLD, 14f));
        btnBuscarId.setFocusPainted(false);

        panelBusqueda.add(lblBuscarNombre);
        panelBusqueda.add(txtBuscarNombre);
        panelBusqueda.add(btnBuscarNombre);
        panelBusqueda.add(lblBuscarId);
        panelBusqueda.add(txtBuscarId);
        panelBusqueda.add(btnBuscarId);

        panelConsulta.add(panelBusqueda, BorderLayout.NORTH);
        panelConsulta.add(panelTabla, BorderLayout.CENTER);

        JPanel panelBotonesConsulta = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotonesConsulta.setBackground(new Color(0xFFFFFF));
        JButton btnMostrar = new JButton("Mostrar Todos");
        JButton btnAceptar = new JButton("Aceptar");

        // Botones consulta estilo rojo con texto blanco y fuente linda
        btnMostrar.setBackground(new Color(0xD21919));
        btnMostrar.setForeground(Color.WHITE);
        btnMostrar.setFont(niceFont.deriveFont(Font.BOLD, 14f));
        btnMostrar.setFocusPainted(false);
        btnAceptar.setBackground(new Color(0xD21919));
        btnAceptar.setForeground(Color.WHITE);
        btnAceptar.setFont(niceFont.deriveFont(Font.BOLD, 14f));
        btnAceptar.setFocusPainted(false);

        panelBotonesConsulta.add(btnMostrar);
        panelBotonesConsulta.add(btnAceptar);

        panelConsulta.add(panelBotonesConsulta, BorderLayout.SOUTH);

        btnBuscarNombre.addActionListener(e -> {
            String termino = txtBuscarNombre.getText().trim();
            if (!termino.isEmpty()) {
                buscarEmpleadoPorPrimerNombre(termino);
            } else {
                JOptionPane.showMessageDialog(this, "Ingrese un nombre para buscar.");
            }
        });

        btnBuscarId.addActionListener(e -> {
            String termino = txtBuscarId.getText().trim();
            if (!termino.isEmpty()) {
                try {
                    int id = Integer.parseInt(termino);
                    buscarEmpleadoPorId(id);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Ingrese un ID válido.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Ingrese un ID para buscar.");
            }
        });

        btnMostrar.addActionListener(e -> cargarEmpleados());

        btnAceptar.addActionListener(e -> {
            // No selecciona nada específico, solo muestra la fila (ya está visible)
            int[] filas = tablaEmpleados.getSelectedRows();
            if (filas.length > 0) {
                StringBuilder mensaje = new StringBuilder();
                for (int fila : filas) {
                    String id = modeloTabla.getValueAt(fila, 0).toString();
                    String nombre = (String) modeloTabla.getValueAt(fila, 1);
                    String cedula = (String) modeloTabla.getValueAt(fila, 2);
                    String sueldo = modeloTabla.getValueAt(fila, 3) != null ? modeloTabla.getValueAt(fila, 3).toString() : "";
                    mensaje.append("ID: ").append(id)
                            .append(", Nombre: ").append(nombre)
                            .append(", Cédula: ").append(cedula)
                            .append(", Sueldo: ").append(sueldo)
                            .append("\n");
                }
                JOptionPane.showMessageDialog(this, mensaje.toString(), "Empleado(s) Seleccionado(s)", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione al menos un empleado.");
            }
        });

        tabs.addTab("Consulta", panelConsulta);

        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);

        // Populate departamentos and puestos combo boxes from DB
        cargarDepartamentos();
        cargarPuestos();

        // Load all employees initially
        cargarEmpleados();
    }

    private void cargarDepartamentos() {
        comboDepartamento.removeAllItems();
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement("SELECT id, nombre FROM [super].[dbo].[departamento] ORDER BY nombre");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                comboDepartamento.addItem(id);
            }
            // Renderer to display names
            comboDepartamento.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value != null) {
                        try (Connection con = conexion.obtenerConexion();
                             PreparedStatement ps = con.prepareStatement("SELECT nombre FROM [super].[dbo].[departamento] WHERE id = ?")) {
                            ps.setInt(1, (Integer) value);
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    setText(rs.getString("nombre"));
                                }
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                    return this;
                }
            });
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar departamentos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarPuestos() {
        comboPuesto.removeAllItems();
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement("SELECT id, puesto FROM [super].[dbo].[puesto] ORDER BY puesto");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                comboPuesto.addItem(id);
            }
            // Renderer to display names
            comboPuesto.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value != null) {
                        try (Connection con = conexion.obtenerConexion();
                             PreparedStatement ps = con.prepareStatement("SELECT puesto FROM [super].[dbo].[puesto] WHERE id = ?")) {
                            ps.setInt(1, (Integer) value);
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    setText(rs.getString("puesto"));
                                }
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                    return this;
                }
            });
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar puestos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarCamposObligatorios() {
        if (txtNombreCompleto.getText().trim().isEmpty() ||
                txtDNI.getText().trim().isEmpty() ||
                txtFechaNacimiento.getText().trim().isEmpty() ||
                txtTelefono.getText().trim().isEmpty() ||
                txtEmail.getText().trim().isEmpty() ||
                txtProvincia.getText().trim().isEmpty() ||
                txtCiudad.getText().trim().isEmpty() ||
                txtSector.getText().trim().isEmpty() ||
                txtBarrio.getText().trim().isEmpty() ||
                txtCalle.getText().trim().isEmpty() ||
                txtCasa.getText().trim().isEmpty() ||
                txtFechaIngreso.getText().trim().isEmpty() ||
                comboDepartamento.getSelectedIndex() < 0 ||
                comboPuesto.getSelectedIndex() < 0 ||
                txtSueldo.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos obligatorios.",
                    "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void guardarEmpleado() {
        if (!validarCamposObligatorios()) {
            return;
        }

        try (Connection con = conexion.obtenerConexion()) {
            con.setAutoCommit(false);

            int idDireccion = insertarDireccion(con, "República Dominicana");
            int idProvincia = insertarProvincia(con, txtProvincia.getText().trim(), idDireccion);
            int idCiudad = insertarCiudad(con, txtCiudad.getText().trim(), idProvincia);
            int idSector = insertarSector(con, txtSector.getText().trim(), idCiudad);
            int idBarrio = insertarBarrio(con, txtBarrio.getText().trim(), idSector);
            int idCalle = insertarCalle(con, txtCalle.getText().trim(), idBarrio);
            int idCasa = insertarCasa(con, txtCasa.getText().trim(), idCalle);

            String sql = "INSERT INTO [super].[dbo].[personal] " +
                    "(nombre_completo, telefono, email, id_departamento, id_puesto, id_direccion, cedula, fecha_nacimiento, sexo, fecha_ingreso, sueldo) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, txtNombreCompleto.getText().trim());
                stmt.setString(2, txtTelefono.getText().trim());
                stmt.setString(3, txtEmail.getText().trim());

                Integer departamento = (Integer) comboDepartamento.getSelectedItem();
                if (departamento != null) {
                    stmt.setInt(4, departamento);
                } else {
                    stmt.setNull(4, java.sql.Types.INTEGER);
                }

                Integer puesto = (Integer) comboPuesto.getSelectedItem();
                if (puesto != null) {
                    stmt.setInt(5, puesto);
                } else {
                    stmt.setNull(5, java.sql.Types.INTEGER);
                }

                stmt.setInt(6, idDireccion);
                stmt.setString(7, txtDNI.getText().trim());
                stmt.setString(8, txtFechaNacimiento.getText().trim());

                String sexo = radioMasculino.isSelected() ? "Masculino" : "Femenino";
                stmt.setString(9, sexo);

                stmt.setString(10, txtFechaIngreso.getText().trim());

                if (txtSueldo.getText().trim().isEmpty()) {
                    stmt.setNull(11, java.sql.Types.DECIMAL);
                } else {
                    stmt.setBigDecimal(11, new java.math.BigDecimal(txtSueldo.getText().trim()));
                }

                int filas = stmt.executeUpdate();
                if (filas > 0) {
                    JOptionPane.showMessageDialog(this, "Empleado registrado correctamente.");
                    con.commit();
                    limpiarCampos();
                    cargarEmpleados();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al registrar el empleado.", "Error", JOptionPane.ERROR_MESSAGE);
                    con.rollback();
                }
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException nfex) {
            JOptionPane.showMessageDialog(this, "Formato inválido en campos numéricos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Methods to insert each address component and return its generated id, or existing id if already present

    private int insertarDireccion(Connection con, String pais) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[direccion] WHERE pais = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, pais);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[direccion] (pais) VALUES (?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pais);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar direccion");
    }

    private int insertarProvincia(Connection con, String provincia, int idDireccion) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[provincia] WHERE provincia = ? AND id_direccion = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, provincia);
            ps.setInt(2, idDireccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[provincia] (provincia, id_direccion) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, provincia);
            ps.setInt(2, idDireccion);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar provincia");
    }

    private int insertarCiudad(Connection con, String ciudad, int idProvincia) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[ciudad] WHERE ciudad = ? AND id_provincia = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, ciudad);
            ps.setInt(2, idProvincia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        int codigoPostal = 51000 + (int)(Math.random() * 1000);
        String insertSql = "INSERT INTO [super].[dbo].[ciudad] (ciudad, codigo_postal, id_provincia) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ciudad);
            ps.setInt(2, codigoPostal);
            ps.setInt(3, idProvincia);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar ciudad");
    }

    private int insertarSector(Connection con, String sector, int idCiudad) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[sector] WHERE sector = ? AND id_ciudad = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, sector);
            ps.setInt(2, idCiudad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[sector] (sector, id_ciudad) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sector);
            ps.setInt(2, idCiudad);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar sector");
    }

    private int insertarBarrio(Connection con, String barrio, int idSector) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[barrio] WHERE barrio = ? AND id_sector = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, barrio);
            ps.setInt(2, idSector);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[barrio] (barrio, id_sector) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, barrio);
            ps.setInt(2, idSector);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar barrio");
    }

    private int insertarCalle(Connection con, String calle, int idBarrio) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[calle] WHERE calle = ? AND id_barrio = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, calle);
            ps.setInt(2, idBarrio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[calle] (calle, id_barrio) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, calle);
            ps.setInt(2, idBarrio);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar calle");
    }

    private int insertarCasa(Connection con, String casa, int idCalle) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[casa] WHERE casa = ? AND id_calle = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, casa);
            ps.setInt(2, idCalle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[casa] (casa, id_calle) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, casa);
            ps.setInt(2, idCalle);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo insertar casa");
    }

    private void limpiarCampos() {
        txtNombreCompleto.setText("");
        txtDNI.setText("");
        txtFechaNacimiento.setText("");
        radioMasculino.setSelected(true);
        txtTelefono.setText("");
        txtEmail.setText("");
        txtProvincia.setText("");
        txtCiudad.setText("");
        txtSector.setText("");
        txtBarrio.setText("");
        txtCalle.setText("");
        txtCasa.setText("");
        txtFechaIngreso.setText("");
        comboDepartamento.setSelectedIndex(-1);
        comboPuesto.setSelectedIndex(-1);
        txtSueldo.setText("");
        txtUsuario.setText("");
        passwordField.setText("");
        tipoUsuarioField.setText("ADMINISTRADOR");
        radioActivo.setSelected(true);
    }

    private void cargarEmpleados() {
        modeloTabla.setRowCount(0);
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("SELECT id, nombre_completo, cedula, sueldo FROM [super].[dbo].[personal] ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object[] fila = {
                        rs.getInt("id"),
                        rs.getString("nombre_completo"),
                        rs.getString("cedula"),
                        rs.getBigDecimal("sueldo")
                };
                modeloTabla.addRow(fila);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar empleados: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarEmpleadoPorPrimerNombre(String termino) {
        modeloTabla.setRowCount(0);
        String sql = "SELECT id, nombre_completo, cedula, sueldo FROM [super].[dbo].[personal] WHERE nombre_completo LIKE ? ORDER BY id";
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, termino + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean encontrado = false;
                while (rs.next()) {
                    encontrado = true;
                    Object[] fila = {
                            rs.getInt("id"),
                            rs.getString("nombre_completo"),
                            rs.getString("cedula"),
                            rs.getBigDecimal("sueldo")
                    };
                    modeloTabla.addRow(fila);
                }
                if (!encontrado) {
                    JOptionPane.showMessageDialog(this, "Empleado no encontrado.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la búsqueda: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarEmpleadoPorId(int id) {
        modeloTabla.setRowCount(0);
        String sql = "SELECT id, nombre_completo, cedula, sueldo FROM [super].[dbo].[personal] WHERE id = ?";
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Object[] fila = {
                            rs.getInt("id"),
                            rs.getString("nombre_completo"),
                            rs.getString("cedula"),
                            rs.getBigDecimal("sueldo")
                    };
                    modeloTabla.addRow(fila);
                } else {
                    JOptionPane.showMessageDialog(this, "Empleado con ID " + id + " no encontrado.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la búsqueda: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setNumericFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("\\d+")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("\\d+")) super.replace(fb, offset, length, string, attr);
            }
        });
    }

    private void setLetterFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[a-zA-ZáéíóúÁÉÍÓÚüÜñÑ ]+")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[a-zA-ZáéíóúÁÉÍÓÚüÜñÑ ]+")) super.replace(fb, offset, length, string, attr);
            }
        });
    }

    private void setDecimalFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("\\d*\\.?\\d{0,2}")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("\\d*\\.?\\d{0,2}")) super.replace(fb, offset, length, string, attr);
            }
        });
    }

    private void setDateFilter(JTextField field) {
        field.setToolTipText("Formato: yyyy-MM-dd");
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[0-9-]+")) super.insertString(fb, offset, string, attr);
            }
            public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[0-9-]+")) super.replace(fb, offset, length, string, attr);
            }
        });
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String text = field.getText();
                if (!text.isEmpty() && !text.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                    JOptionPane.showMessageDialog(null, "El formato de la fecha es incorrecto. Debe ser yyyy-MM-dd.", "Error de formato", JOptionPane.ERROR_MESSAGE);
                    field.requestFocus();
                }
            }
        });
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RegistroEmpleado ventana = new RegistroEmpleado();
            ventana.setVisible(true);
        });
    }
}

