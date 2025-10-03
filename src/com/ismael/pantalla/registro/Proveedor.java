package com.ismael.pantalla.registro;

import com.ismael.conexion.conexion; // Asumiendo que esta clase maneja tu conexión a la base de datos

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class Proveedor extends JFrame {
    private JTextField campoNombre, campoTelefono, campoEmail;
    private JTextField campoProvincia, campoCiudad, campoSector, campoBarrio, campoCalle, campoCasa;
    private JComboBox<String> comboTipo;

    private JTable tablaProveedores;
    private DefaultTableModel modeloTabla;

    private JTextField txtBuscarPorNombre;
    private JTextField txtBuscarPorTipo;
    private JTextField txtBuscarPorId;

    // Se hace miembro de la clase para poder acceder a las pestañas
    private JTabbedPane pestañas;

    // Colores (extraídos de la clase Venta para consistencia visual si se desea)
    private final Color COLOR_BOTON = new Color(217, 28, 42);
    private final Color COLOR_TEXTO_BOTON = Color.WHITE;
    private final Color COLOR_FONDO_PRINCIPAL = new Color(248, 249, 250);
    private final Color COLOR_HEADER_TABLA = new Color(217, 28, 42);
    private final Color COLOR_HEADER_TEXTO_TABLA = Color.black; // Changed to black for better contrast
    private final Color COLOR_TITULO_APP = new Color(217, 28, 42);
    private final Color COLOR_BORDE_PANEL = new Color(0, 0, 0);
    private final Color COLOR_FONDO_CONSULTA_PANEL = new Color(235, 238, 241); // Used for Consulta tab background
    private final Color COLOR_TEXTO_ETIQUETA_CONSULTA = new Color(33, 37, 41); // Used for labels in Consulta
    private final Color COLOR_TEXTO_CELDA_TABLA_CONSULTA = new Color(50, 50, 50); // Used for table cell text
    private final Color COLOR_FILA_ALTERNADA_TABLA = new Color(220, 220, 220); // Light grey for alternate rows
    private final Color COLOR_TITULO_BORDE_PANEL = new Color(217, 28, 42);
    private final Color COLOR_SELECCION_FILA_FONDO = COLOR_BOTON.darker(); // Darker red for selected row background
    private final Color COLOR_SELECCION_FILA_TEXTO = Color.WHITE; // White text for selected row

    public Proveedor() {
        setTitle("Gestión de Proveedores");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        pestañas = new JTabbedPane(); // Se inicializa aquí
        pestañas.setFont(new Font("Segoe UI", Font.BOLD, 14));

        pestañas.addTab("<html><b>Registro de Proveedor</b></html>", crearPanelRegistro());
        pestañas.addTab("<html><b>Consulta de Proveedores</b></html>", crearPanelConsulta());

        add(pestañas);
        mostrarTodos(); // Cargar datos al iniciar
    }

    private JPanel crearPanelRegistro() {
        Color fondo = COLOR_FONDO_PRINCIPAL;
        Color rojoPrincipal = COLOR_TITULO_APP;
        Color texto = COLOR_TEXTO_ETIQUETA_CONSULTA;
        Font fuente = new Font("Segoe UI", Font.PLAIN, 14);
        Font fuenteTitulo = new Font("Segoe UI", Font.BOLD, 22);

        JPanel panelFormularioContenido = new JPanel();
        panelFormularioContenido.setBackground(fondo);
        panelFormularioContenido.setLayout(new BoxLayout(panelFormularioContenido, BoxLayout.Y_AXIS));
        panelFormularioContenido.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel titulo = new JLabel("Registro de Proveedor");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(fuenteTitulo);
        titulo.setForeground(rojoPrincipal);
        panelFormularioContenido.add(titulo);
        panelFormularioContenido.add(Box.createVerticalStrut(20));

        campoNombre = crearCampo(panelFormularioContenido, "Nombre del proveedor:", fuente, texto, fondo);
        panelFormularioContenido.add(Box.createVerticalStrut(10));
        campoTelefono = crearCampo(panelFormularioContenido, "Teléfono:", fuente, texto, fondo);
        panelFormularioContenido.add(Box.createVerticalStrut(10));
        campoEmail = crearCampo(panelFormularioContenido, "Email:", fuente, texto, fondo);
        panelFormularioContenido.add(Box.createVerticalStrut(10));

        JPanel panelTipo = new JPanel(new BorderLayout());
        panelTipo.setBackground(fondo);
        JLabel labelTipo = new JLabel("Tipo:");
        labelTipo.setFont(fuente);
        labelTipo.setForeground(texto);
        comboTipo = new JComboBox<>(new String[]{
                "Proveedor de frutas", "Proveedor de carnes", "Proveedor de bebidas",
                "Proveedor de embutidos", "Proveedor de panadería", "Proveedor de pescados",
                "Proveedor de productos congelados", "Proveedor de granos", "Proveedor de lácteos",
                "Proveedor de vegetales", "Proveedor de especias"
        });
        comboTipo.setFont(fuente);
        comboTipo.setBackground(Color.WHITE);
        panelTipo.add(labelTipo, BorderLayout.NORTH);
        panelTipo.add(comboTipo, BorderLayout.CENTER);
        panelFormularioContenido.add(panelTipo);
        panelFormularioContenido.add(Box.createVerticalStrut(10));

        campoProvincia = crearCampo(panelFormularioContenido, "Provincia:", fuente, texto, fondo);
        campoCiudad = crearCampo(panelFormularioContenido, "Ciudad:", fuente, texto, fondo);
        campoSector = crearCampo(panelFormularioContenido, "Sector:", fuente, texto, fondo);
        campoBarrio = crearCampo(panelFormularioContenido, "Barrio:", fuente, texto, fondo);
        campoCalle = crearCampo(panelFormularioContenido, "Calle:", fuente, texto, fondo);
        campoCasa = crearCampo(panelFormularioContenido, "Casa:", fuente, texto, fondo);

        panelFormularioContenido.add(Box.createVerticalStrut(20));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.setBackground(fondo);

        JButton btnRegistrar = crearBoton("REGISTRAR", COLOR_BOTON, COLOR_TEXTO_BOTON);
        btnRegistrar.addActionListener(e -> registrarProveedor());

        JButton btnLimpiar = crearBoton("LIMPIAR", COLOR_BOTON, COLOR_TEXTO_BOTON);
        btnLimpiar.addActionListener(e -> limpiarCampos());

        JButton btnSalir = crearBoton("SALIR", COLOR_BOTON, COLOR_TEXTO_BOTON);
        btnSalir.addActionListener(e -> dispose());

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnSalir);

        panelFormularioContenido.add(panelBotones);

        JScrollPane scrollPane = new JScrollPane(panelFormularioContenido);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel panelPrincipalRegistro = new JPanel(new BorderLayout());
        panelPrincipalRegistro.add(scrollPane, BorderLayout.CENTER);
        panelPrincipalRegistro.setBackground(fondo);

        return panelPrincipalRegistro;
    }

    private JPanel crearPanelConsulta() {
        JPanel panelConsultaGlobal = new JPanel(new BorderLayout(10, 15));
        panelConsultaGlobal.setBackground(COLOR_FONDO_CONSULTA_PANEL);
        panelConsultaGlobal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelBusqueda = new JPanel(new GridBagLayout());
        GridBagConstraints gbcBusqueda = new GridBagConstraints();
        panelBusqueda.setBackground(COLOR_FONDO_CONSULTA_PANEL);
        panelBusqueda.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Filtros de Búsqueda",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13), COLOR_TITULO_BORDE_PANEL
        ));

        gbcBusqueda.insets = new Insets(5, 8, 5, 8);
        gbcBusqueda.anchor = GridBagConstraints.WEST;

        gbcBusqueda.gridx = 0; gbcBusqueda.gridy = 0;
        JLabel lblBuscarNombre = new JLabel("Buscar por Nombre:");
        lblBuscarNombre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBuscarNombre.setForeground(COLOR_TEXTO_ETIQUETA_CONSULTA);
        panelBusqueda.add(lblBuscarNombre, gbcBusqueda);

        gbcBusqueda.gridx = 1;
        txtBuscarPorNombre = new JTextField(20);
        txtBuscarPorNombre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelBusqueda.add(txtBuscarPorNombre, gbcBusqueda);

        gbcBusqueda.gridx = 2;
        gbcBusqueda.fill = GridBagConstraints.HORIZONTAL;
        JButton btnBuscarNombre = crearBoton("Buscar Nombre", COLOR_BOTON.darker(), COLOR_TEXTO_BOTON);
        panelBusqueda.add(btnBuscarNombre, gbcBusqueda);
        gbcBusqueda.fill = GridBagConstraints.NONE;

        gbcBusqueda.gridx = 0; gbcBusqueda.gridy = 1;
        JLabel lblBuscarTipo = new JLabel("Buscar por Tipo:");
        lblBuscarTipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBuscarTipo.setForeground(COLOR_TEXTO_ETIQUETA_CONSULTA);
        panelBusqueda.add(lblBuscarTipo, gbcBusqueda);

        gbcBusqueda.gridx = 1;
        txtBuscarPorTipo = new JTextField(20);
        txtBuscarPorTipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelBusqueda.add(txtBuscarPorTipo, gbcBusqueda);

        gbcBusqueda.gridx = 2;
        gbcBusqueda.fill = GridBagConstraints.HORIZONTAL;
        JButton btnBuscarTipo = crearBoton("Buscar Tipo", COLOR_BOTON.darker(), COLOR_TEXTO_BOTON);
        panelBusqueda.add(btnBuscarTipo, gbcBusqueda);
        gbcBusqueda.fill = GridBagConstraints.NONE;

        gbcBusqueda.gridx = 0; gbcBusqueda.gridy = 2;
        JLabel lblBuscarId = new JLabel("Buscar por ID Proveedor:");
        lblBuscarId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBuscarId.setForeground(COLOR_TEXTO_ETIQUETA_CONSULTA);
        panelBusqueda.add(lblBuscarId, gbcBusqueda);

        gbcBusqueda.gridx = 1;
        txtBuscarPorId = new JTextField(20);
        txtBuscarPorId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ((javax.swing.text.AbstractDocument) txtBuscarPorId.getDocument()).setDocumentFilter(new NumberFilter());
        panelBusqueda.add(txtBuscarPorId, gbcBusqueda);

        gbcBusqueda.gridx = 2;
        gbcBusqueda.fill = GridBagConstraints.HORIZONTAL;
        JButton btnBuscarId = crearBoton("Buscar ID", COLOR_BOTON.darker(), COLOR_TEXTO_BOTON);
        panelBusqueda.add(btnBuscarId, gbcBusqueda);
        gbcBusqueda.fill = GridBagConstraints.NONE;

        panelConsultaGlobal.add(panelBusqueda, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{"ID Proveedor", "Nombre", "Teléfono", "Email", "Tipo", "ID Dirección"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaProveedores = new JTable(modeloTabla) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? COLOR_FONDO_CONSULTA_PANEL : COLOR_FILA_ALTERNADA_TABLA);
                    c.setForeground(COLOR_TEXTO_CELDA_TABLA_CONSULTA);
                } else {
                    c.setBackground(COLOR_SELECCION_FILA_FONDO);
                    c.setForeground(COLOR_SELECCION_FILA_TEXTO);
                }
                return c;
            }
        };

        // ===== LISTENER PARA CARGAR DATOS AL HACER CLIC =====
        tablaProveedores.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    cargarProveedorSeleccionado();
                }
            }
        });

        tablaProveedores.getTableHeader().setReorderingAllowed(false);
        tablaProveedores.setAutoCreateRowSorter(true);
        configurarTabla(tablaProveedores, new int[]{80, 150, 100, 150, 120, 80});

        JScrollPane scroll = new JScrollPane(tablaProveedores);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Proveedores Registrados",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13), COLOR_TITULO_BORDE_PANEL
        ));
        scroll.getViewport().setBackground(COLOR_FONDO_CONSULTA_PANEL);

        panelConsultaGlobal.add(scroll, BorderLayout.CENTER);

        JPanel panelBotonesConsulta = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotonesConsulta.setBackground(COLOR_FONDO_CONSULTA_PANEL);

        JButton btnMostrarTodos = crearBoton("Mostrar Todos", COLOR_BOTON, COLOR_TEXTO_BOTON);
        btnMostrarTodos.addActionListener(e -> {
            mostrarTodos();
            txtBuscarPorNombre.setText("");
            txtBuscarPorTipo.setText("");
            txtBuscarPorId.setText("");
        });

        JButton btnAceptar = crearBoton("Aceptar", COLOR_BOTON, COLOR_TEXTO_BOTON);
        // ===== ACCIÓN DEL BOTÓN ACEPTAR ACTUALIZADA =====
        btnAceptar.addActionListener(e -> cargarProveedorSeleccionado());

        panelBotonesConsulta.add(btnMostrarTodos);
        panelBotonesConsulta.add(btnAceptar);

        panelConsultaGlobal.add(panelBotonesConsulta, BorderLayout.SOUTH);

        btnBuscarNombre.addActionListener(e -> buscarProveedores(txtBuscarPorNombre.getText(), "nombre"));
        btnBuscarTipo.addActionListener(e -> buscarProveedores(txtBuscarPorTipo.getText(), "tipo"));
        btnBuscarId.addActionListener(e -> buscarProveedores(txtBuscarPorId.getText(), "id"));

        return panelConsultaGlobal;
    }

    // ===== NUEVO MÉTODO PARA CENTRALIZAR LA CARGA DE DATOS =====
    private void cargarProveedorSeleccionado() {
        int filaSeleccionada = tablaProveedores.getSelectedRow();
        if (filaSeleccionada >= 0) {
            // Convertir el índice de la vista al índice del modelo en caso de que la tabla esté ordenada
            int indiceModelo = tablaProveedores.convertRowIndexToModel(filaSeleccionada);

            // Cambiar a la pestaña de registro
            pestañas.setSelectedIndex(0);

            // Llenar el formulario con los datos de la fila seleccionada
            campoNombre.setText(modeloTabla.getValueAt(indiceModelo, 1).toString());
            campoTelefono.setText(modeloTabla.getValueAt(indiceModelo, 2).toString());
            campoEmail.setText(modeloTabla.getValueAt(indiceModelo, 3).toString());
            comboTipo.setSelectedItem(modeloTabla.getValueAt(indiceModelo, 4).toString());

            // Limpiar campos de dirección porque no se pueden obtener de la tabla
            campoProvincia.setText("");
            campoCiudad.setText("");
            campoSector.setText("");
            campoBarrio.setText("");
            campoCalle.setText("");
            campoCasa.setText("");

        } else {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un proveedor de la tabla.", "Ninguna Fila Seleccionada", JOptionPane.WARNING_MESSAGE);
        }
    }


    private void buscarProveedores(String criterio, String tipoBusqueda) {
        String sql = "SELECT p.id, p.nombre, p.telefono, p.email, p.tipo, p.id_direccion " +
                "FROM [super].[dbo].[proveedor] p WHERE ";
        String finalCriterio = criterio.trim();

        if (finalCriterio.isEmpty()) {
            mostrarTodos();
            return;
        }

        switch (tipoBusqueda) {
            case "nombre":
                sql += "p.nombre LIKE ?";
                finalCriterio = "%" + finalCriterio + "%";
                break;
            case "tipo":
                sql += "p.tipo LIKE ?";
                finalCriterio = "%" + finalCriterio + "%";
                break;
            case "id":
                try {
                    Integer.parseInt(finalCriterio);
                    sql += "p.id = ?";
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "El ID del proveedor debe ser un número entero.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
            default:
                return;
        }

        sql += " ORDER BY p.id";

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (tipoBusqueda.equals("id")) {
                ps.setInt(1, Integer.parseInt(finalCriterio));
            } else {
                ps.setString(1, finalCriterio);
            }

            try (ResultSet rs = ps.executeQuery()) {
                modeloTabla.setRowCount(0);
                boolean found = false;
                while (rs.next()) {
                    modeloTabla.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("email"),
                            rs.getString("tipo"),
                            rs.getInt("id_direccion")
                    });
                    found = true;
                }

                if (!found) {
                    JOptionPane.showMessageDialog(this, "No se encontraron proveedores con el criterio: " + criterio, "Búsqueda sin resultados", JOptionPane.INFORMATION_MESSAGE);
                }
                if (modeloTabla.getRowCount() > 0) {
                    tablaProveedores.setRowSelectionInterval(0, 0);
                } else {
                    tablaProveedores.clearSelection();
                }

            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar proveedores: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }


    private JTextField crearCampo(JPanel panel, String etiqueta, Font fuente, Color texto, Color fondo) {
        JPanel panelCampo = new JPanel(new BorderLayout());
        panelCampo.setBackground(fondo);

        JLabel label = new JLabel(etiqueta);
        label.setFont(fuente);
        label.setForeground(texto);

        JTextField campo = new JTextField();
        campo.setFont(fuente);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        panelCampo.add(label, BorderLayout.NORTH);
        panelCampo.add(campo, BorderLayout.CENTER);
        panel.add(panelCampo);
        return campo;
    }

    private JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBackground(fondo);
        boton.setForeground(textoColor);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fondo.darker(), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        boton.setPreferredSize(new Dimension(150, 35));

        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                boton.setBackground(fondo.brighter());
            }
            public void mouseExited(MouseEvent evt) {
                boton.setBackground(fondo);
            }
        });

        return boton;
    }

    private void configurarTabla(JTable table, int[] anchos) {
        table.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        table.getTableHeader().setForeground(COLOR_HEADER_TEXTO_TABLA);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setGridColor(new Color(210, 210, 210));
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);

        if (anchos != null && table.getColumnCount() == anchos.length) {
            for (int i = 0; i < anchos.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            }
        }
    }

    private class NumberFilter extends javax.swing.text.DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string == null) return;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < string.length(); i++) {
                if (Character.isDigit(string.charAt(i))) {
                    sb.append(string.charAt(i));
                }
            }
            super.insertString(fb, offset, sb.toString(), attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text == null) return;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                if (Character.isDigit(text.charAt(i))) {
                    sb.append(text.charAt(i));
                }
            }
            super.replace(fb, offset, length, sb.toString(), attrs);
        }
    }


    private void registrarProveedor() {
        String nombre = campoNombre.getText().trim();
        String telefono = campoTelefono.getText().trim();
        String email = campoEmail.getText().trim();
        String tipo = (String) comboTipo.getSelectedItem();
        String provincia = campoProvincia.getText().trim();
        String ciudad = campoCiudad.getText().trim();
        String sector = campoSector.getText().trim();
        String barrio = campoBarrio.getText().trim();
        String calle = campoCalle.getText().trim();
        String casa = campoCasa.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty() || email.isEmpty() ||
                provincia.isEmpty() || ciudad.isEmpty() || sector.isEmpty() ||
                barrio.isEmpty() || calle.isEmpty() || casa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.");
            return;
        }

        try (Connection con = conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            int idPais = -1;

            try {
                idPais = insertarPais(con, "República Dominicana");
                int idProvincia = insertarProvincia(con, provincia, idPais);
                int idCiudad = insertarCiudad(con, ciudad, idProvincia);
                int idSector = insertarSector(con, sector, idCiudad);
                int idBarrio = insertarBarrio(con, barrio, idSector);
                int idCalle = insertarCalle(con, calle, idBarrio);
                insertarCasa(con, casa, idCalle);

                String sqlProveedor = "INSERT INTO [super].[dbo].[proveedor] " +
                        "(nombre, telefono, email, tipo, id_direccion) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlProveedor, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.setString(2, telefono);
                    ps.setString(3, email);
                    ps.setString(4, tipo);
                    ps.setInt(5, idPais);
                    ps.executeUpdate();
                }

                con.commit();
                mostrarTodos();
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Proveedor registrado correctamente.");

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al registrar el proveedor: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int insertarPais(Connection con, String pais) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[direccion] WHERE pais = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, pais);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[direccion] (pais) VALUES (?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pais);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating pais failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating pais failed, no ID obtained.");
            }
        }
    }

    private int insertarProvincia(Connection con, String provincia, int idPais) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[provincia] WHERE provincia = ? AND id_direccion = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, provincia);
            ps.setInt(2, idPais);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[provincia] (provincia, id_direccion) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, provincia);
            ps.setInt(2, idPais);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating provincia failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating provincia failed, no ID obtained.");
            }
        }
    }

    private int insertarCiudad(Connection con, String ciudad, int idProvincia) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[ciudad] WHERE ciudad = ? AND id_provincia = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, ciudad);
            ps.setInt(2, idProvincia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[ciudad] (ciudad, id_provincia, codigo_postal) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ciudad);
            ps.setInt(2, idProvincia);
            ps.setInt(3, 51001);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating ciudad failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating ciudad failed, no ID obtained.");
            }
        }
    }

    private int insertarSector(Connection con, String sector, int idCiudad) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[sector] WHERE sector = ? AND id_ciudad = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, sector);
            ps.setInt(2, idCiudad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[sector] (sector, id_ciudad) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sector);
            ps.setInt(2, idCiudad);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating sector failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating sector failed, no ID obtained.");
            }
        }
    }

    private int insertarBarrio(Connection con, String barrio, int idSector) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[barrio] WHERE barrio = ? AND id_sector = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, barrio);
            ps.setInt(2, idSector);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[barrio] (barrio, id_sector) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, barrio);
            ps.setInt(2, idSector);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating barrio failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating barrio failed, no ID obtained.");
            }
        }
    }

    private int insertarCalle(Connection con, String calle, int idBarrio) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[calle] WHERE calle = ? AND id_barrio = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, calle);
            ps.setInt(2, idBarrio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[calle] (calle, id_barrio) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, calle);
            ps.setInt(2, idBarrio);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating calle failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating calle failed, no ID obtained.");
            }
        }
    }

    private int insertarCasa(Connection con, String casa, int idCalle) throws SQLException {
        String selectSql = "SELECT TOP 1 id FROM [super].[dbo].[casa] WHERE casa = ? AND id_calle = ?";
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setString(1, casa);
            ps.setInt(2, idCalle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        String insertSql = "INSERT INTO [super].[dbo].[casa] (casa, id_calle) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, casa);
            ps.setInt(2, idCalle);
            if (ps.executeUpdate() == 0) throw new SQLException("Creating casa failed.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                else throw new SQLException("Creating casa failed, no ID obtained.");
            }
        }
    }

    private void mostrarTodos() {
        String sql = "SELECT p.id, p.nombre, p.telefono, p.email, p.tipo, p.id_direccion " +
                "FROM [super].[dbo].[proveedor] p " +
                "ORDER BY p.id";

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            modeloTabla.setRowCount(0);
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("email"),
                        rs.getString("tipo"),
                        rs.getInt("id_direccion")
                });
            }
            if (modeloTabla.getRowCount() > 0) {
                tablaProveedores.setRowSelectionInterval(0, 0);
            } else {
                tablaProveedores.clearSelection();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al mostrar todos los proveedores: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCampos() {
        campoNombre.setText("");
        campoTelefono.setText("");
        campoEmail.setText("");
        comboTipo.setSelectedIndex(0);
        campoProvincia.setText("");
        campoCiudad.setText("");
        campoSector.setText("");
        campoBarrio.setText("");
        campoCalle.setText("");
        campoCasa.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Proveedor().setVisible(true));
    }
}