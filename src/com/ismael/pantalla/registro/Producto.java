package com.ismael.pantalla.registro;

import com.ismael.conexion.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;

public class Producto extends JFrame {
    private JTextField txtNombre, txtDescripcion, txtCantidad, txtFechaIngreso, txtFechaVencimiento, txtItbis, txtPrecioVenta;
    private JComboBox<String> comboCategoria, comboUnidad, comboTipo;
    private JTable tablaConsulta;
    private DefaultTableModel modeloConsulta;
    private JButton btnGuardar, btnEditar, btnLimpiar;
    private JButton btnBuscarNombre, btnBuscarID, btnMostrarTodos, btnAceptar;
    private JTextField txtBuscarNombre, txtBuscarID;
    private JTabbedPane tabs; // Movido aquí para ser accesible en toda la clase

    public Producto() {
        setTitle("JUMBO - Gestión de Productos");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Tus UIManager settings originales
        UIManager.put("Button.arc", 20);
        UIManager.put("Component.arc", 15);
        UIManager.put("ProgressBar.arc", 15);
        UIManager.put("TextComponent.arc", 15);

        tabs = new JTabbedPane();

        // PANEL REGISTRO (Sin cambios de estilo)
        JPanel panelRegistro = new JPanel(new BorderLayout());
        panelRegistro.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Registro de Producto", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial Black", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(217, 28, 42));
        panelRegistro.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new GridLayout(10, 2, 10, 5));
        panelCampos.setBackground(Color.WHITE);
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        txtNombre = crearCampo(panelCampos, "Nombre:");
        txtDescripcion = crearCampo(panelCampos, "Descripción:");
        txtCantidad = crearCampo(panelCampos, "Cantidad Stock:");
        txtFechaIngreso = crearCampo(panelCampos, "Fecha Ingreso (yyyy-mm-dd):");
        txtFechaVencimiento = crearCampo(panelCampos, "Fecha Vencimiento (yyyy-mm-dd):");

        comboCategoria = new JComboBox<>(cargarCategorias());
        panelCampos.add(new JLabel("Categoría:"));
        panelCampos.add(comboCategoria);

        comboUnidad = new JComboBox<>(cargarUnidades());
        panelCampos.add(new JLabel("Unidad:"));
        panelCampos.add(comboUnidad);

        comboTipo = new JComboBox<>(new String[]{"Prefabricado", "Manofactura"});
        panelCampos.add(new JLabel("Tipo:"));
        panelCampos.add(comboTipo);

        txtItbis = crearCampo(panelCampos, "ITBIS:");
        txtPrecioVenta = crearCampo(panelCampos, "Precio Venta:");

        panelRegistro.add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.setBackground(Color.WHITE);
        btnGuardar = crearBoton("Guardar");
        btnEditar = crearBoton("Editar");
        btnLimpiar = crearBoton("Limpiar");
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnLimpiar);
        panelRegistro.add(panelBotones, BorderLayout.SOUTH);

        // PANEL CONSULTA (Sin cambios de estilo)
        JPanel panelConsulta = new JPanel(new BorderLayout());
        panelConsulta.setBackground(new Color(245, 245, 245));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.setBackground(new Color(245, 245, 245));
        txtBuscarNombre = new JTextField(15);
        txtBuscarID = new JTextField(10);
        btnBuscarNombre = crearBoton("Buscar");
        btnBuscarID = crearBoton("Buscar");

        panelBusqueda.add(new JLabel("Buscar por Nombre:"));
        panelBusqueda.add(txtBuscarNombre);
        panelBusqueda.add(btnBuscarNombre);
        panelBusqueda.add(new JLabel("Buscar por ID:"));
        panelBusqueda.add(txtBuscarID);
        panelBusqueda.add(btnBuscarID);

        panelConsulta.add(panelBusqueda, BorderLayout.NORTH);

        String[] columnas = {
                "Nombre", "Descripción", "Cantidad", "Ingreso", "Vencimiento",
                "Categoría", "Unidad", "Tipo", "ITBIS", "Precio Venta", "ID"
        };
        modeloConsulta = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaConsulta = new JTable(modeloConsulta);
        tablaConsulta.getTableHeader().setBackground(new Color(217, 28, 42));
        tablaConsulta.getTableHeader().setForeground(Color.WHITE);
        tablaConsulta.setRowHeight(22);
        tablaConsulta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaConsulta.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelConsulta.add(new JScrollPane(tablaConsulta), BorderLayout.CENTER);

        JPanel panelBotonesConsulta = new JPanel();
        panelBotonesConsulta.setBackground(new Color(245, 245, 245));
        btnMostrarTodos = crearBoton("Mostrar Todos");
        btnAceptar = crearBoton("Aceptar");
        panelBotonesConsulta.add(btnMostrarTodos);
        panelBotonesConsulta.add(btnAceptar);
        panelConsulta.add(panelBotonesConsulta, BorderLayout.SOUTH);

        tabs.addTab("Registro / Modificar", panelRegistro);
        tabs.addTab("Consulta", panelConsulta);
        add(tabs, BorderLayout.CENTER);

        // ===== ACCIONES (AQUÍ ESTÁN LOS CAMBIOS) =====
        btnGuardar.addActionListener(e -> guardarProducto());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnEditar.addActionListener(e -> cargarProductoSeleccionado()); // Acción corregida

        btnBuscarNombre.addActionListener(e -> buscarPorNombre());
        btnBuscarID.addActionListener(e -> buscarPorID());
        btnMostrarTodos.addActionListener(e -> mostrarTodos());
        btnAceptar.addActionListener(e -> cargarProductoSeleccionado()); // Acción actualizada

        // Listener para que al hacer clic en la tabla se carguen los datos
        tablaConsulta.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 1) { // Un solo clic es suficiente
                    cargarProductoSeleccionado();
                }
            }
        });

        mostrarTodos();
    }

    // Método para centralizar la carga del producto seleccionado
    private void cargarProductoSeleccionado() {
        int fila = tablaConsulta.getSelectedRow();
        if (fila != -1) {
            tabs.setSelectedIndex(0); // Cambia a la primera pestaña
            cargarProductoEnFormulario(fila);
        } else {
            // Opcional: mostrar un mensaje si no hay nada seleccionado
            // JOptionPane.showMessageDialog(this, "Por favor, seleccione un producto.");
        }
    }

    // Método que rellena el formulario con los datos de la fila
    private void cargarProductoEnFormulario(int fila) {
        // Los indices de columna corresponden a tu DefaultTableModel
        txtNombre.setText(modeloConsulta.getValueAt(fila, 0).toString());
        txtDescripcion.setText(modeloConsulta.getValueAt(fila, 1).toString());
        txtCantidad.setText(modeloConsulta.getValueAt(fila, 2).toString());
        txtFechaIngreso.setText(modeloConsulta.getValueAt(fila, 3).toString());
        txtFechaVencimiento.setText(modeloConsulta.getValueAt(fila, 4).toString());
        comboCategoria.setSelectedItem(modeloConsulta.getValueAt(fila, 5).toString());
        comboUnidad.setSelectedItem(modeloConsulta.getValueAt(fila, 6).toString());
        comboTipo.setSelectedItem(modeloConsulta.getValueAt(fila, 7).toString());
        txtItbis.setText(modeloConsulta.getValueAt(fila, 8).toString());
        txtPrecioVenta.setText(modeloConsulta.getValueAt(fila, 9).toString());
    }

    private JTextField crearCampo(JPanel panel, String etiqueta) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lbl);
        panel.add(campo);
        return campo;
    }

    private JButton crearBoton(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(217, 28, 42));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return btn;
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtCantidad.setText("");
        txtFechaIngreso.setText("");
        txtFechaVencimiento.setText("");
        comboCategoria.setSelectedIndex(0);
        comboUnidad.setSelectedIndex(0);
        comboTipo.setSelectedIndex(0);
        txtItbis.setText("");
        txtPrecioVenta.setText("");
    }

    private String[] cargarCategorias() {
        ArrayList<String> categorias = new ArrayList<>();
        try (Connection con = conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT categoria FROM [super].[dbo].[categoria] ORDER BY id")) {
            while (rs.next()) {
                categorias.add(rs.getString("categoria"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar categorías: " + e.getMessage());
        }
        return categorias.toArray(new String[0]);
    }

    private String[] cargarUnidades() {
        ArrayList<String> unidades = new ArrayList<>();
        try (Connection con = conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT nombre FROM [super].[dbo].[unidad] ORDER BY id")) {
            while (rs.next()) {
                unidades.add(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar unidades: " + e.getMessage());
        }
        return unidades.toArray(new String[0]);
    }

    private void guardarProducto() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String cantidadStr = txtCantidad.getText().trim();
        String fechaIngreso = txtFechaIngreso.getText().trim();
        String fechaVencimiento = txtFechaVencimiento.getText().trim();
        String categoria = (String) comboCategoria.getSelectedItem();
        String unidad = (String) comboUnidad.getSelectedItem();
        String tipo = (String) comboTipo.getSelectedItem();
        String itbisStr = txtItbis.getText().trim();
        String precioVentaStr = txtPrecioVenta.getText().trim();

        if (nombre.isEmpty() || fechaIngreso.isEmpty() || fechaVencimiento.isEmpty() || cantidadStr.isEmpty() || itbisStr.isEmpty() || precioVentaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos obligatorios.");
            return;
        }

        try {
            int cantidad = Integer.parseInt(cantidadStr);
            double itbis = Double.parseDouble(itbisStr);
            double precioVenta = Double.parseDouble(precioVentaStr);

            Date.valueOf(fechaIngreso);
            Date.valueOf(fechaVencimiento);

            try (Connection con = conexion.obtenerConexion()) {
                int idCategoria = getIdCategoria(con, categoria);
                int idUnidad = getIdUnidad(con, unidad);

                String sqlProducto = "INSERT INTO [super].[dbo].[producto] " +
                        "(nombre, descripcion, cantidad_stock, fecha_ingreso, fecha_vencimiento, id_categoria, id_unidad, tipo, itbis) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement psProducto = con.prepareStatement(sqlProducto, Statement.RETURN_GENERATED_KEYS);
                psProducto.setString(1, nombre);
                psProducto.setString(2, descripcion);
                psProducto.setInt(3, cantidad);
                psProducto.setDate(4, Date.valueOf(fechaIngreso));
                psProducto.setDate(5, Date.valueOf(fechaVencimiento));
                psProducto.setInt(6, idCategoria);
                psProducto.setInt(7, idUnidad);
                psProducto.setString(8, tipo);
                psProducto.setDouble(9, itbis);
                int affectedRows = psProducto.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("No se pudo insertar el producto, no se afectaron filas.");
                }

                int idProductoInsertado;
                try (ResultSet generatedKeys = psProducto.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        idProductoInsertado = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("No se obtuvo el ID del producto insertado.");
                    }
                }

                String sqlVenta = "INSERT INTO [super].[dbo].[venta_x_unidad] (id_producto, id_unidad, precio_compra, precio_venta) VALUES (?, ?, ?, ?)";
                PreparedStatement psVenta = con.prepareStatement(sqlVenta);
                psVenta.setInt(1, idProductoInsertado);
                psVenta.setInt(2, idUnidad);
                psVenta.setDouble(3, precioVenta * 0.5); // Precio compra es 50% menos
                psVenta.setDouble(4, precioVenta);
                psVenta.executeUpdate();

                modeloConsulta.addRow(new Object[]{
                        nombre, descripcion, cantidad, fechaIngreso, fechaVencimiento,
                        categoria, unidad, tipo, itbis, precioVenta, idProductoInsertado
                });

                limpiarCampos();

                JOptionPane.showMessageDialog(this, "Producto guardado correctamente.");
            }
        } catch (IllegalArgumentException iae) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use yyyy-mm-dd.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar el producto: " + e.getMessage());
        }
    }

    private int getIdCategoria(Connection con, String categoria) throws SQLException {
        String sql = "SELECT id FROM [super].[dbo].[categoria] WHERE categoria = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                throw new SQLException("No se encontró categoría: " + categoria);
            }
        }
    }

    private int getIdUnidad(Connection con, String unidad) throws SQLException {
        String sql = "SELECT id FROM [super].[dbo].[unidad] WHERE nombre = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, unidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                throw new SQLException("No se encontró unidad: " + unidad);
            }
        }
    }

    private void buscarPorNombre() {
        String nombre = txtBuscarNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Introduce un nombre para buscar.");
            return;
        }
        String sql = "SELECT p.id, p.nombre, p.descripcion, p.cantidad_stock, p.fecha_ingreso, p.fecha_vencimiento, c.categoria, u.nombre AS unidad, p.tipo, p.itbis, v.precio_venta " +
                "FROM [super].[dbo].[producto] p " +
                "INNER JOIN [super].[dbo].[categoria] c ON p.id_categoria = c.id " +
                "INNER JOIN [super].[dbo].[unidad] u ON p.id_unidad = u.id " +
                "LEFT JOIN [super].[dbo].[venta_x_unidad] v ON p.id = v.id_producto " +
                "WHERE p.nombre LIKE ?";

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                modeloConsulta.setRowCount(0);
                while (rs.next()) {
                    modeloConsulta.addRow(new Object[]{
                            rs.getString("nombre"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_stock"),
                            rs.getDate("fecha_ingreso").toString(),
                            rs.getDate("fecha_vencimiento").toString(),
                            rs.getString("categoria"),
                            rs.getString("unidad"),
                            rs.getString("tipo"),
                            rs.getDouble("itbis"),
                            rs.getDouble("precio_venta"),
                            rs.getInt("id")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar por nombre: " + e.getMessage());
        }
    }

    private void buscarPorID() {
        String idStr = txtBuscarID.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Introduce un ID para buscar.");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "El ID debe ser un número válido.");
            return;
        }

        String sql = "SELECT p.id, p.nombre, p.descripcion, p.cantidad_stock, p.fecha_ingreso, p.fecha_vencimiento, c.categoria, u.nombre AS unidad, p.tipo, p.itbis, v.precio_venta " +
                "FROM [super].[dbo].[producto] p " +
                "INNER JOIN [super].[dbo].[categoria] c ON p.id_categoria = c.id " +
                "INNER JOIN [super].[dbo].[unidad] u ON p.id_unidad = u.id " +
                "LEFT JOIN [super].[dbo].[venta_x_unidad] v ON p.id = v.id_producto " +
                "WHERE p.id = ?";

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                modeloConsulta.setRowCount(0);
                if (rs.next()) {
                    modeloConsulta.addRow(new Object[]{
                            rs.getString("nombre"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_stock"),
                            rs.getDate("fecha_ingreso").toString(),
                            rs.getDate("fecha_vencimiento").toString(),
                            rs.getString("categoria"),
                            rs.getString("unidad"),
                            rs.getString("tipo"),
                            rs.getDouble("itbis"),
                            rs.getDouble("precio_venta"),
                            rs.getInt("id")
                    });
                } else {
                    JOptionPane.showMessageDialog(this, "No se encontró el producto con ID: " + id);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar por ID: " + e.getMessage());
        }
    }

    private void mostrarTodos() {
        String sql = "SELECT p.id, p.nombre, p.descripcion, p.cantidad_stock, p.fecha_ingreso, p.fecha_vencimiento, c.categoria, u.nombre AS unidad, p.tipo, p.itbis, v.precio_venta " +
                "FROM [super].[dbo].[producto] p " +
                "INNER JOIN [super].[dbo].[categoria] c ON p.id_categoria = c.id " +
                "INNER JOIN [super].[dbo].[unidad] u ON p.id_unidad = u.id " +
                "LEFT JOIN [super].[dbo].[venta_x_unidad] v ON p.id = v.id_producto " +
                "ORDER BY p.id";

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            modeloConsulta.setRowCount(0);
            while (rs.next()) {
                modeloConsulta.addRow(new Object[]{
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getInt("cantidad_stock"),
                        rs.getDate("fecha_ingreso").toString(),
                        rs.getDate("fecha_vencimiento").toString(),
                        rs.getString("categoria"),
                        rs.getString("unidad"),
                        rs.getString("tipo"),
                        rs.getDouble("itbis"),
                        rs.getDouble("precio_venta"),
                        rs.getInt("id")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al mostrar todos los productos: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Producto().setVisible(true));
    }
}