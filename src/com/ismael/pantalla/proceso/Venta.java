package com.ismael.pantalla.proceso;

import com.ismael.conexion.conexion; // Asegúrate que esta ruta de importación sea correcta

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Vector;
import java.util.regex.Pattern;

// Clase ProductoItem para el ComboBox
class ProductoItemVenta {
    int id;
    String nombre;
    double precio;

    public ProductoItemVenta(int id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }

    @Override public String toString() { return nombre; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductoItemVenta that = (ProductoItemVenta) o;
        return id == that.id;
    }

    @Override public int hashCode() { return Objects.hash(id); }
}

public class Venta extends JFrame {

    private JTextField txtIdVenta, txtFechaVenta, txtIdClienteEncabezado, txtIdEmpleado;
    private JTextField txtIdSecuenciaEncabezado;
    private JLabel lblSubtotalGeneralVal, lblTotalGeneralVal;
    private JTextField txtDescuentoPorcentaje, txtItbisPorcentaje;
    private final double itbisRate = 0.18; // Tasa de ITBIS global
    private JTextField txtBuscarPorId, txtBuscarPorFecha;
    private JTable tablaConsultaVentas;
    private DefaultTableModel modeloConsultaVentas;
    private JTable tablaDetallesProducto;
    private DefaultTableModel modeloDetallesProducto;
    private List<ProductoItemVenta> listaProductosDisponibles;
    private DefaultComboBoxModel<String> modeloComboBoxUnidades;

    private static final int COL_PRODUCTO = 0, COL_CANTIDAD = 1, COL_UNIDAD = 2, COL_PRECIO_UNIT = 3, COL_SUBTOTAL_LINEA = 4;

    private final Color COLOR_BOTON = new Color(217, 28, 42);
    private final Color COLOR_TEXTO_BOTON = Color.WHITE;
    private final Color COLOR_FONDO_PRINCIPAL = new Color(248, 249, 250);
    private final Color COLOR_HEADER_TABLA = new Color(217, 28, 42);
    private final Color COLOR_HEADER_TEXTO_TABLA = Color.black;
    private final Color COLOR_TITULO_APP = new Color(217, 28, 42);
    private final Color COLOR_BORDE_PANEL = new Color(0, 0, 0);
    private final Color COLOR_FONDO_CONSULTA_PANEL = new Color(235, 238, 241);
    private final Color COLOR_TEXTO_ETIQUETA_CONSULTA = new Color(33, 37, 41);
    private final Color COLOR_FILA_ALTERNADA_TABLA = new Color(230, 230, 230);
    private final Color COLOR_TITULO_BORDE_PANEL = new Color(217, 28, 42);
    private final Color COLOR_SELECCION_FILA_FONDO = COLOR_BOTON.darker();
    private final Color COLOR_SELECCION_FILA_TEXTO = Color.black;

    private final SimpleDateFormat dateFormatUI = new SimpleDateFormat("dd/MM/yyyy");
    private final SimpleDateFormat dateFormatDB = new SimpleDateFormat("yyyy-MM-dd");

    public Venta() {
        setTitle("Gestión de Ventas");
        setSize(1050, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_PRINCIPAL);

        cargarProductosDisponiblesDesdeDB();
        cargarUnidadesDisponibles();

        JLabel lblTituloApp = new JLabel(" VENTA ", JLabel.CENTER);
        lblTituloApp.setOpaque(true);
        lblTituloApp.setBackground(COLOR_FONDO_PRINCIPAL);
        lblTituloApp.setForeground(COLOR_TITULO_APP);
        lblTituloApp.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTituloApp.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        add(lblTituloApp, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel panelRegistroModificar = crearPanelRegistroModificar();
        tabbedPane.addTab("<html><b>Registrar / Modificar Venta</b></html>", null, panelRegistroModificar, "Registrar o modificar datos de una venta");

        JPanel panelConsulta = crearPanelConsulta();
        tabbedPane.addTab("<html><b>Consulta de Ventas</b></html>", null, panelConsulta, "Consultar ventas existentes");

        add(tabbedPane, BorderLayout.CENTER);

        cargarVentasDesdeDB();
        limpiarFormularioCompleto();
    }

    private String formatFechaParaUI(String fechaDB) {
        if (fechaDB == null || fechaDB.trim().isEmpty()) return "";
        try {
            java.util.Date date = dateFormatDB.parse(fechaDB.trim());
            return dateFormatUI.format(date);
        } catch (ParseException e) {
            return fechaDB;
        }
    }

    private void cargarProductosDisponiblesDesdeDB() {
        listaProductosDisponibles = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, MIN(vxu.precio_venta) as precio_de_venta " +
                "FROM producto p " +
                "LEFT JOIN venta_x_unidad vxu ON p.id = vxu.id_producto " +
                "GROUP BY p.id, p.nombre " +
                "ORDER BY p.nombre";

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                double precio = rs.getDouble("precio_de_venta");
                if (rs.wasNull()) {
                    precio = 0.0;
                }
                listaProductosDisponibles.add(new ProductoItemVenta(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        precio
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage(), "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cargarUnidadesDisponibles() {
        modeloComboBoxUnidades = new DefaultComboBoxModel<>();
        modeloComboBoxUnidades.addElement("Ud.");
        modeloComboBoxUnidades.addElement("Kg");
        modeloComboBoxUnidades.addElement("Lts");
        modeloComboBoxUnidades.addElement("Caja");
        modeloComboBoxUnidades.addElement("Paq.");
    }

    private JPanel crearPanelRegistroModificar() {
        JPanel panelPrincipalRegistro = new JPanel();
        panelPrincipalRegistro.setLayout(new BoxLayout(panelPrincipalRegistro, BoxLayout.Y_AXIS));
        panelPrincipalRegistro.setBackground(COLOR_FONDO_PRINCIPAL);
        panelPrincipalRegistro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel panelDatosVenta = new JPanel(new GridBagLayout());
        panelDatosVenta.setBackground(COLOR_FONDO_PRINCIPAL);
        panelDatosVenta.setBorder(BorderFactory.createTitledBorder( BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Datos Encabezado Venta", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; panelDatosVenta.add(new JLabel("ID Venta:"), gbc);
        txtIdVenta = new JTextField("AUTOGENERADO", 18);
        txtIdVenta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtIdVenta.setEditable(false);
        gbc.gridx = 1; panelDatosVenta.add(txtIdVenta, gbc);

        gbc.gridx = 2; gbc.gridy = 0; panelDatosVenta.add(new JLabel("Fecha:"), gbc);
        txtFechaVenta = new JTextField(18);
        ((AbstractDocument) txtFechaVenta.getDocument()).setDocumentFilter(new DateFormatFilter());
        gbc.gridx = 3; panelDatosVenta.add(txtFechaVenta, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panelDatosVenta.add(new JLabel("ID Cliente:"), gbc);
        txtIdClienteEncabezado = new JTextField(18);
        ((AbstractDocument) txtIdClienteEncabezado.getDocument()).setDocumentFilter(new NumberFilter());
        gbc.gridx = 1; panelDatosVenta.add(txtIdClienteEncabezado, gbc);

        gbc.gridx = 2; gbc.gridy = 1; panelDatosVenta.add(new JLabel("ID Empleado:"), gbc);
        txtIdEmpleado = new JTextField(18);
        ((AbstractDocument) txtIdEmpleado.getDocument()).setDocumentFilter(new NumberFilter());
        gbc.gridx = 3; panelDatosVenta.add(txtIdEmpleado, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panelDatosVenta.add(new JLabel("NCF:"), gbc);
        txtIdSecuenciaEncabezado = new JTextField(18);
        gbc.gridx = 1; panelDatosVenta.add(txtIdSecuenciaEncabezado, gbc);

        panelPrincipalRegistro.add(panelDatosVenta);
        panelPrincipalRegistro.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel panelDetalles = new JPanel(new BorderLayout(5,5));
        panelDetalles.setBorder(BorderFactory.createTitledBorder( BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Detalles de Productos", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));
        modeloDetallesProducto = new DefaultTableModel( new String[]{"Producto", "Cantidad", "Unidad", "Precio Unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return column == COL_PRODUCTO || column == COL_CANTIDAD || column == COL_UNIDAD; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == COL_PRODUCTO) return ProductoItemVenta.class;
                if (columnIndex == COL_CANTIDAD) return Integer.class;
                if (columnIndex == COL_UNIDAD) return String.class;
                if (columnIndex == COL_PRECIO_UNIT || columnIndex == COL_SUBTOTAL_LINEA) return Double.class;
                return String.class;
            }
        };
        tablaDetallesProducto = new JTable(modeloDetallesProducto);
        configurarTablaDetallesProducto();
        modeloDetallesProducto.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                if (tablaDetallesProducto.isEditing() || e.getColumn() == COL_PRODUCTO || e.getColumn() == COL_CANTIDAD) {
                    SwingUtilities.invokeLater(() -> {
                        if (e.getFirstRow() >= 0 && e.getFirstRow() < modeloDetallesProducto.getRowCount()) {
                            actualizarFilaDetalleProducto(e.getFirstRow());
                            calcularSubtotalGeneralDesdeDetalles();
                        }
                    });
                }
            } else if (e.getType() == TableModelEvent.INSERT || e.getType() == TableModelEvent.DELETE) {
                SwingUtilities.invokeLater(this::calcularSubtotalGeneralDesdeDetalles);
            }
        });
        panelDetalles.add(new JScrollPane(tablaDetallesProducto), BorderLayout.CENTER);
        JPanel panelBotonesDetalle = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnAgregarProductoDetalle = crearBotonPequeno("➕ Agregar");
        btnAgregarProductoDetalle.addActionListener(e -> agregarFilaVaciaDetalle());
        JButton btnEliminarProductoDetalle = crearBotonPequeno("➖ Eliminar Seleccionado");
        btnEliminarProductoDetalle.addActionListener(e -> eliminarFilaSeleccionadaDetalle());
        panelBotonesDetalle.add(btnAgregarProductoDetalle);
        panelBotonesDetalle.add(btnEliminarProductoDetalle);
        panelDetalles.add(panelBotonesDetalle, BorderLayout.SOUTH);
        panelPrincipalRegistro.add(panelDetalles);

        JPanel panelTotales = new JPanel(new GridBagLayout());
        panelTotales.setBorder(BorderFactory.createTitledBorder( BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Totales de la Venta", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));
        GridBagConstraints gbcTotales = new GridBagConstraints();
        gbcTotales.insets = new Insets(6, 10, 6, 10);
        gbcTotales.anchor = GridBagConstraints.EAST;
        gbcTotales.gridx = 0; gbcTotales.gridy = 0; panelTotales.add(new JLabel("Subtotal Productos:"), gbcTotales);
        lblSubtotalGeneralVal = new JLabel("0.00");
        lblSubtotalGeneralVal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(lblSubtotalGeneralVal, gbcTotales);
        gbcTotales.gridx = 0; gbcTotales.gridy = 1; panelTotales.add(new JLabel("% Descuento Global:"), gbcTotales);
        txtDescuentoPorcentaje = new JTextField("0.00", 10);
        txtDescuentoPorcentaje.setHorizontalAlignment(JTextField.RIGHT);
        ((AbstractDocument) txtDescuentoPorcentaje.getDocument()).setDocumentFilter(new DecimalNumberFilter());
        txtDescuentoPorcentaje.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { calcularTotalesFinales(); } });
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(txtDescuentoPorcentaje, gbcTotales);
        gbcTotales.gridx = 0; gbcTotales.gridy = 2; panelTotales.add(new JLabel("% ITBIS Global:"), gbcTotales);
        txtItbisPorcentaje = new JTextField(String.format("%.2f", itbisRate * 100), 10);
        txtItbisPorcentaje.setHorizontalAlignment(JTextField.RIGHT);
        ((AbstractDocument) txtItbisPorcentaje.getDocument()).setDocumentFilter(new DecimalNumberFilter());
        txtItbisPorcentaje.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { calcularTotalesFinales(); } });
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(txtItbisPorcentaje, gbcTotales);
        gbcTotales.gridx = 0; gbcTotales.gridy = 3; panelTotales.add(new JLabel("TOTAL VENTA:"), gbcTotales);
        lblTotalGeneralVal = new JLabel("0.00");
        lblTotalGeneralVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalGeneralVal.setForeground(COLOR_TITULO_APP);
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(lblTotalGeneralVal, gbcTotales);
        panelPrincipalRegistro.add(panelTotales);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        JButton btnGuardarVenta = crearBoton("💾 Guardar Venta");
        btnGuardarVenta.addActionListener(e -> guardarVenta());
        JButton btnLimpiarFormulario = crearBoton("✨ Limpiar");
        btnLimpiarFormulario.addActionListener(e -> limpiarFormularioCompleto());

        // --- INICIO CÓDIGO AÑADIDO ---
        JButton btnImprimir = crearBoton("🖨️ Imprimir");
        btnImprimir.addActionListener(e -> {
            try {
                imprimirFactura();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error al imprimir: " + ex.getMessage(), "Error de Impresión", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
        // --- FIN CÓDIGO AÑADIDO ---

        panelAcciones.add(btnGuardarVenta);
        panelAcciones.add(btnLimpiarFormulario);
        panelAcciones.add(btnImprimir); // Botón añadido al panel
        panelPrincipalRegistro.add(panelAcciones);

        return panelPrincipalRegistro;
    }

    private void configurarTablaDetallesProducto() {
        tablaDetallesProducto.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        tablaDetallesProducto.getTableHeader().setForeground(COLOR_HEADER_TEXTO_TABLA);
        tablaDetallesProducto.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaDetallesProducto.setRowHeight(24);

        JComboBox<ProductoItemVenta> comboBoxEditorProductos = new JComboBox<>(new Vector<>(listaProductosDisponibles));
        tablaDetallesProducto.getColumnModel().getColumn(COL_PRODUCTO).setCellEditor(new DefaultCellEditor(comboBoxEditorProductos));

        JComboBox<String> comboBoxEditorUnidades = new JComboBox<>(modeloComboBoxUnidades);
        tablaDetallesProducto.getColumnModel().getColumn(COL_UNIDAD).setCellEditor(new DefaultCellEditor(comboBoxEditorUnidades));

        JTextField cantidadTextField = new JTextField();
        ((AbstractDocument) cantidadTextField.getDocument()).setDocumentFilter(new NumberFilter());
        tablaDetallesProducto.getColumnModel().getColumn(COL_CANTIDAD).setCellEditor(new DefaultCellEditor(cantidadTextField));

        tablaDetallesProducto.getColumnModel().getColumn(COL_PRECIO_UNIT).setCellRenderer(new PriceRenderer());
        tablaDetallesProducto.getColumnModel().getColumn(COL_SUBTOTAL_LINEA).setCellRenderer(new PriceRenderer());

        tablaDetallesProducto.getColumnModel().getColumn(COL_PRODUCTO).setPreferredWidth(250);
        tablaDetallesProducto.getColumnModel().getColumn(COL_CANTIDAD).setPreferredWidth(70);
        tablaDetallesProducto.getColumnModel().getColumn(COL_UNIDAD).setPreferredWidth(80);
        tablaDetallesProducto.getColumnModel().getColumn(COL_PRECIO_UNIT).setPreferredWidth(100);
        tablaDetallesProducto.getColumnModel().getColumn(COL_SUBTOTAL_LINEA).setPreferredWidth(100);
    }

    private void agregarFilaVaciaDetalle() {
        if (!listaProductosDisponibles.isEmpty()) {
            ProductoItemVenta primerProducto = listaProductosDisponibles.get(0);
            modeloDetallesProducto.addRow(new Object[]{
                    primerProducto, 1, modeloComboBoxUnidades.getElementAt(0), primerProducto.getPrecio(), primerProducto.getPrecio()
            });
            tablaDetallesProducto.editCellAt(modeloDetallesProducto.getRowCount() - 1, COL_PRODUCTO);
        } else {
            JOptionPane.showMessageDialog(this, "No hay productos disponibles.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarFilaSeleccionadaDetalle() {
        int fila = tablaDetallesProducto.getSelectedRow();
        if (fila >= 0) {
            if (tablaDetallesProducto.isEditing()) tablaDetallesProducto.getCellEditor().cancelCellEditing();
            modeloDetallesProducto.removeRow(fila);
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarFilaDetalleProducto(int fila) {
        if (fila < 0 || fila >= modeloDetallesProducto.getRowCount()) return;

        Object productoObj = modeloDetallesProducto.getValueAt(fila, COL_PRODUCTO);
        if (!(productoObj instanceof ProductoItemVenta)) return;
        ProductoItemVenta producto = (ProductoItemVenta) productoObj;

        Object cantidadObj = modeloDetallesProducto.getValueAt(fila, COL_CANTIDAD);
        int cantidad = 0;
        try {
            cantidad = Integer.parseInt(String.valueOf(cantidadObj));
        } catch (NumberFormatException e) { /* cantidad sigue 0 */ }
        if (cantidad < 0) cantidad = 0;

        double precio = producto.getPrecio();
        double subtotal = precio * cantidad;

        if (!Objects.equals(modeloDetallesProducto.getValueAt(fila, COL_CANTIDAD), cantidad)) {
            modeloDetallesProducto.setValueAt(cantidad, fila, COL_CANTIDAD);
        }
        modeloDetallesProducto.setValueAt(precio, fila, COL_PRECIO_UNIT);
        modeloDetallesProducto.setValueAt(subtotal, fila, COL_SUBTOTAL_LINEA);
    }

    private void calcularSubtotalGeneralDesdeDetalles() {
        double subtotal = 0.0;
        for (int i = 0; i < modeloDetallesProducto.getRowCount(); i++) {
            Object val = modeloDetallesProducto.getValueAt(i, COL_SUBTOTAL_LINEA);
            if (val instanceof Double) {
                subtotal += (Double) val;
            }
        }
        lblSubtotalGeneralVal.setText(String.format("%.2f", subtotal));
        calcularTotalesFinales();
    }

    private void calcularTotalesFinales() {
        double subtotalProductos;
        try {
            subtotalProductos = Double.parseDouble(lblSubtotalGeneralVal.getText().replace(",", "."));
        } catch (NumberFormatException e) { subtotalProductos = 0.0; }

        double descuentoPct = 0.0;
        try {
            descuentoPct = Double.parseDouble(txtDescuentoPorcentaje.getText().replace(",", "."));
        } catch (NumberFormatException e) { /* descuento 0 */ }
        if(descuentoPct < 0 || descuentoPct > 100) descuentoPct = 0;

        double itbisPct = 0.0;
        try {
            itbisPct = Double.parseDouble(txtItbisPorcentaje.getText().replace(",", "."));
        } catch (NumberFormatException e) { /* itbis 0 */ }
        if(itbisPct < 0 || itbisPct > 100) itbisPct = 0;

        double montoDescuento = subtotalProductos * (descuentoPct / 100.0);
        double subtotalConDescuento = subtotalProductos - montoDescuento;
        double itbisCalculado = subtotalConDescuento * (itbisPct / 100.0); // ITBIS sobre el subtotal con descuento
        double total = subtotalConDescuento + itbisCalculado;
        lblTotalGeneralVal.setText(String.format("%.2f", total));
    }

    private void guardarVenta() {
        if (txtFechaVenta.getText().trim().isEmpty() || txtIdClienteEncabezado.getText().trim().isEmpty() ||
                txtIdEmpleado.getText().trim().isEmpty() || txtIdSecuenciaEncabezado.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos de encabezado son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!esFechaValida(txtFechaVenta.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Fecha de venta no válida. Use dd/MM/yyyy.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (modeloDetallesProducto.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Debe agregar al menos un producto a la venta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String idVentaUI = txtIdVenta.getText();

        System.out.println("DEBUG: Fecha ingresada en UI: [" + txtFechaVenta.getText().trim() + "]");
        java.sql.Date sqlDateVenta;
        java.util.Date utilDate;
        try {
            utilDate = dateFormatUI.parse(txtFechaVenta.getText().trim());
            System.out.println("DEBUG: java.util.Date parseado: " + utilDate + " (Epoch: " + utilDate.getTime() + ")");
            sqlDateVenta = new java.sql.Date(utilDate.getTime());
            System.out.println("DEBUG: java.sql.Date para enviar a BD: " + sqlDateVenta.toString() + " (Epoch: " + sqlDateVenta.getTime() + ")");
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Error interno al procesar la fecha. Verifique el formato.", "Error de Fecha", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return;
        }

        int idCliente;
        int idEmpleado;
        try {
            idCliente = Integer.parseInt(txtIdClienteEncabezado.getText().trim());
            idEmpleado = Integer.parseInt(txtIdEmpleado.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID Cliente e ID Empleado deben ser números.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String ncf = txtIdSecuenciaEncabezado.getText().trim();

        Connection con = null;
        try {
            con = conexion.obtenerConexion();
            con.setAutoCommit(false);

            boolean esNuevaVenta = "AUTOGENERADO".equals(idVentaUI);
            int idVentaGenerada;

            if (esNuevaVenta) {
                String sqlVenta = "INSERT INTO venta (fecha, id_cliente, id_empleado) VALUES (?, ?, ?)";
                try (PreparedStatement pstVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    pstVenta.setDate(1, sqlDateVenta);
                    pstVenta.setInt(2, idCliente);
                    pstVenta.setInt(3, idEmpleado);
                    pstVenta.executeUpdate();

                    try (ResultSet rs = pstVenta.getGeneratedKeys()) {
                        if (rs.next()) {
                            idVentaGenerada = rs.getInt(1);
                        } else {
                            throw new SQLException("No se pudo obtener el ID de la venta generada.");
                        }
                    }
                }
            } else {
                idVentaGenerada = Integer.parseInt(idVentaUI);
                String sqlUpdate = "UPDATE venta SET fecha = ?, id_cliente = ?, id_empleado = ? WHERE id = ?";
                try (PreparedStatement pstUpdate = con.prepareStatement(sqlUpdate)) {
                    pstUpdate.setDate(1, sqlDateVenta);
                    pstUpdate.setInt(2, idCliente);
                    pstUpdate.setInt(3, idEmpleado);
                    pstUpdate.setInt(4, idVentaGenerada);
                    pstUpdate.executeUpdate();
                }
                String sqlDelete = "DELETE FROM detalle_venta WHERE id_venta = ?";
                try (PreparedStatement pstDelete = con.prepareStatement(sqlDelete)) {
                    pstDelete.setInt(1, idVentaGenerada);
                    pstDelete.executeUpdate();
                }
            }

            String sqlDetalle = "INSERT INTO detalle_venta (id_venta, id_cliente, id_producto, cantidad, precio, subtotal, itbis, total, id_secuencia_comprobante, id_unidad) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstDetalle = con.prepareStatement(sqlDetalle)) {
                for (int i = 0; i < modeloDetallesProducto.getRowCount(); i++) {
                    ProductoItemVenta producto = (ProductoItemVenta) modeloDetallesProducto.getValueAt(i, COL_PRODUCTO);
                    int cantidad = (int) modeloDetallesProducto.getValueAt(i, COL_CANTIDAD);
                    double precio = (double) modeloDetallesProducto.getValueAt(i, COL_PRECIO_UNIT);
                    double subtotalLinea = (double) modeloDetallesProducto.getValueAt(i, COL_SUBTOTAL_LINEA);

                    double itbisDeLinea = subtotalLinea * itbisRate;
                    double totalDeLinea = subtotalLinea + itbisDeLinea;

                    int idUnidadDB = 1;

                    pstDetalle.setInt(1, idVentaGenerada);
                    pstDetalle.setInt(2, idCliente);
                    pstDetalle.setInt(3, producto.getId());
                    pstDetalle.setInt(4, cantidad);
                    pstDetalle.setDouble(5, precio);
                    pstDetalle.setDouble(6, subtotalLinea);
                    pstDetalle.setDouble(7, itbisDeLinea);
                    pstDetalle.setDouble(8, totalDeLinea);
                    pstDetalle.setString(9, ncf);
                    pstDetalle.setInt(10, idUnidadDB);

                    pstDetalle.addBatch();
                }
                pstDetalle.executeBatch();
            }

            con.commit();
            JOptionPane.showMessageDialog(this, "Venta guardada exitosamente. ID: " + idVentaGenerada, "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException se) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException exRollback) {
                exRollback.printStackTrace();
            }
            String mensajeError = "Error de SQL al guardar: " + se.getMessage();
            if (se.getMessage().contains("Cannot insert the value NULL into column 'itbis'")) {
                mensajeError += "\nAsegúrese de que la columna 'itbis' en 'detalle_venta' permita NULLs o provea un valor.";
            } else if (se.getMessage().toLowerCase().contains("conversion failed when converting date")) {
                mensajeError += "\nVerifique el tipo de dato de la columna 'fecha' en la tabla 'venta' (debe ser DATE) y que la fecha ingresada sea válida para SQL Server (ej. no anterior a 1753 si es DATETIME).";
            }
            JOptionPane.showMessageDialog(this, mensajeError + "\n(Verifique la consola para más detalles)", "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            se.printStackTrace();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Error de formato de número al procesar ID de venta: " + nfe.getMessage(), "Error de Formato", JOptionPane.ERROR_MESSAGE);
            nfe.printStackTrace();
        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException exRollback) {
                exRollback.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Error inesperado al guardar: " + e.getMessage(), "Error General", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        cargarVentasDesdeDB();
        limpiarFormularioCompleto();
    }

    // --- INICIO CÓDIGO AÑADIDO ---
    private void imprimirFactura() throws PrinterException {
        if ("AUTOGENERADO".equals(txtIdVenta.getText()) || modeloDetallesProducto.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay una venta cargada o no hay productos para imprimir.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Factura Venta #" + txtIdVenta.getText());

        job.setPrintable((g, pf, pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }

            Graphics2D g2d = (Graphics2D) g;
            g2d.translate(pf.getImageableX(), pf.getImageableY());

            int y = 20;
            final int x = 10;
            final int lineHeight = 15;
            final int sectionSpacing = 25;

            try {
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString("Supermercado Hermanos", (int) pf.getImageableWidth() / 2 - 70, y);
                y += lineHeight;
                g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                g2d.drawString("RNC: [130-99999-1]", (int) pf.getImageableWidth() / 2 - 60, y);
                y += lineHeight;
                g2d.drawString("Dirección: [km1 hispanoamericana, canabacoa]", (int) pf.getImageableWidth() / 2 - 80, y);
                y += sectionSpacing;

                g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2d.drawString("FACTURA DE VENTA", x, y);
                y += (lineHeight * 2);

                g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2d.drawString("Factura No.: " + txtIdVenta.getText(), x, y);
                g2d.drawString("Fecha: " + txtFechaVenta.getText(), x + 250, y);
                y += lineHeight;
                g2d.drawString("Cliente ID:  " + txtIdClienteEncabezado.getText(), x, y);
                g2d.drawString("Empleado ID: " + txtIdEmpleado.getText(), x + 250, y);
                y += lineHeight;
                g2d.drawString("NCF:         " + txtIdSecuenciaEncabezado.getText(), x, y);
                y += sectionSpacing;

                int yHeader = y;
                g2d.setFont(new Font("Monospaced", Font.BOLD, 10));
                g2d.drawString("Producto", x, yHeader);
                g2d.drawString("Cant", x + 220, yHeader);
                g2d.drawString("P. Unit.", x + 280, yHeader);
                g2d.drawString("Subtotal", x + 380, yHeader);
                y += 5;
                g2d.drawLine(x, y, (int) pf.getImageableWidth() - x, y);
                y += lineHeight;

                g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
                for (int i = 0; i < modeloDetallesProducto.getRowCount(); i++) {
                    ProductoItemVenta producto = (ProductoItemVenta) modeloDetallesProducto.getValueAt(i, COL_PRODUCTO);
                    String nombreProducto = producto.getNombre();
                    if (nombreProducto.length() > 30) {
                        nombreProducto = nombreProducto.substring(0, 30);
                    }
                    int cantidad = (int) modeloDetallesProducto.getValueAt(i, COL_CANTIDAD);
                    double precioUnit = (double) modeloDetallesProducto.getValueAt(i, COL_PRECIO_UNIT);
                    double subtotalLinea = (double) modeloDetallesProducto.getValueAt(i, COL_SUBTOTAL_LINEA);

                    g2d.drawString(nombreProducto, x, y);
                    g2d.drawString(String.format("%d", cantidad), x + 220, y);
                    g2d.drawString(String.format("RD$ %.2f", precioUnit), x + 280, y);
                    g2d.drawString(String.format("RD$ %.2f", subtotalLinea), x + 380, y);
                    y += lineHeight;
                }

                y += 5;
                g2d.drawLine(x, y, (int) pf.getImageableWidth() - x, y);
                y += sectionSpacing;

                double subtotalProductos = Double.parseDouble(lblSubtotalGeneralVal.getText().replace(",", "."));
                double descuentoPct = Double.parseDouble(txtDescuentoPorcentaje.getText().replace(",", "."));
                double itbisPct = Double.parseDouble(txtItbisPorcentaje.getText().replace(",", "."));
                double montoDescuento = subtotalProductos * (descuentoPct / 100.0);
                double subtotalConDescuento = subtotalProductos - montoDescuento;
                double itbisCalculado = subtotalConDescuento * (itbisPct / 100.0);
                double totalFinal = Double.parseDouble(lblTotalGeneralVal.getText().replace(",", "."));

                int xLabels = (int) pf.getImageableWidth() - 200;
                int xValues = (int) pf.getImageableWidth() - 100;

                g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2d.drawString("Subtotal:", xLabels, y);
                g2d.drawString(String.format("RD$ %.2f", subtotalProductos), xValues, y);
                y += lineHeight;

                g2d.drawString("Descuento (" + String.format("%.2f", descuentoPct) + "%):", xLabels, y);
                g2d.drawString(String.format("-RD$ %.2f", montoDescuento), xValues, y);
                y += lineHeight;

                g2d.drawString("ITBIS (" + String.format("%.2f", itbisPct) + "%):", xLabels, y);
                g2d.drawString(String.format("RD$ %.2f", itbisCalculado), xValues, y);
                y += 5;
                g2d.drawLine(xLabels, y, xValues + 70, y);
                y += lineHeight;

                g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2d.drawString("TOTAL:", xLabels, y);
                g2d.drawString(String.format("RD$ %.2f", totalFinal), xValues, y);
                y += sectionSpacing;

                g2d.setFont(new Font("Arial", Font.ITALIC, 10));
                g2d.drawString("¡Gracias por su compra!", (int) pf.getImageableWidth() / 2 - 50, y);

            } catch (Exception e) {
                e.printStackTrace();
                throw new PrinterException("Error al generar factura: " + e.getMessage());
            }

            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            job.print();
        }
    }
    // --- FIN CÓDIGO AÑADIDO ---

    private JPanel crearPanelConsulta() {
        JPanel panelConsulta = new JPanel(new BorderLayout(15, 15));
        panelConsulta.setBackground(COLOR_FONDO_CONSULTA_PANEL);
        panelConsulta.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Buscar Venta"));
        panelFiltros.add(new JLabel("Buscar por ID:"));
        txtBuscarPorId = new JTextField(15);
        ((AbstractDocument) txtBuscarPorId.getDocument()).setDocumentFilter(new NumberFilter());
        txtBuscarPorId.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { cargarVentasDesdeDB(); }});
        panelFiltros.add(txtBuscarPorId);
        panelFiltros.add(new JLabel("Buscar por Fecha (dd/MM/yyyy):"));
        txtBuscarPorFecha = new JTextField(15);
        ((AbstractDocument) txtBuscarPorFecha.getDocument()).setDocumentFilter(new DateFormatFilter());
        txtBuscarPorFecha.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { cargarVentasDesdeDB(); }});
        panelFiltros.add(txtBuscarPorFecha);
        panelConsulta.add(panelFiltros, BorderLayout.NORTH);

        modeloConsultaVentas = new DefaultTableModel( new String[]{"ID Venta", "Fecha", "ID Cliente", "ID Empleado", "NCF", "Total Venta"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) return Double.class;
                return String.class;
            }
        };
        tablaConsultaVentas = new JTable(modeloConsultaVentas);
        configurarTablaConsulta();
        panelConsulta.add(new JScrollPane(tablaConsultaVentas), BorderLayout.CENTER);
        JPanel panelAccionesConsulta = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnCargarVenta = crearBoton("✏ Cargar Venta");
        btnCargarVenta.addActionListener(e -> cargarVentaSeleccionada());
        panelAccionesConsulta.add(btnCargarVenta);
        panelConsulta.add(panelAccionesConsulta, BorderLayout.SOUTH);
        return panelConsulta;
    }

    private void configurarTablaConsulta() {
        tablaConsultaVentas.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        tablaConsultaVentas.getTableHeader().setForeground(COLOR_HEADER_TEXTO_TABLA);
        tablaConsultaVentas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaConsultaVentas.setRowHeight(24);
        tablaConsultaVentas.setDefaultRenderer(Double.class, new PriceRenderer());
    }

    private void cargarVentasDesdeDB() {
        modeloConsultaVentas.setRowCount(0);
        String idFiltro = txtBuscarPorId.getText().trim();
        String fechaFiltroUI = txtBuscarPorFecha.getText().trim();

        StringBuilder sql = new StringBuilder(
                "SELECT v.id, v.fecha, v.id_cliente, v.id_empleado, " +
                        "(SELECT TOP 1 dv.id_secuencia_comprobante FROM detalle_venta dv WHERE dv.id_venta = v.id) as NCF, " +
                        "ISNULL((SELECT SUM(dv.total) FROM detalle_venta dv WHERE dv.id_venta = v.id), 0.00) as TotalVenta " +
                        "FROM venta v "
        );
        List<Object> params = new ArrayList<>();
        List<String> conditions = new ArrayList<>();

        if (!idFiltro.isEmpty()) {
            try {
                conditions.add("v.id = ?");
                params.add(Integer.parseInt(idFiltro));
            } catch (NumberFormatException e) { /* Ignorar */ }
        }
        if (!fechaFiltroUI.isEmpty() && esFechaValida(fechaFiltroUI)) {
            java.sql.Date sqlDateFilter = null;
            try {
                java.util.Date utilDate = dateFormatUI.parse(fechaFiltroUI);
                sqlDateFilter = new java.sql.Date(utilDate.getTime());
            } catch (ParseException e) { /* ya validado */ }

            if (sqlDateFilter != null) {
                conditions.add("CONVERT(date, v.fecha) = ?");
                params.add(sqlDateFilter);
            }
        }

        if (!conditions.isEmpty()) {
            sql.append("WHERE ").append(String.join(" AND ", conditions));
        }
        sql.append(" ORDER BY v.id DESC");

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                modeloConsultaVentas.addRow(new Object[]{
                        rs.getInt("id"),
                        formatFechaParaUI(rs.getString("fecha")),
                        rs.getInt("id_cliente"),
                        rs.getInt("id_empleado"),
                        rs.getString("NCF"),
                        rs.getDouble("TotalVenta")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar ventas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cargarVentaSeleccionada() {
        int fila = tablaConsultaVentas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta para cargar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        limpiarFormularioCompleto();

        int idVenta = (int) tablaConsultaVentas.getValueAt(fila, 0);
        txtIdVenta.setText(String.valueOf(idVenta));
        txtFechaVenta.setText(String.valueOf(tablaConsultaVentas.getValueAt(fila, 1)));
        txtIdClienteEncabezado.setText(String.valueOf(tablaConsultaVentas.getValueAt(fila, 2)));
        txtIdEmpleado.setText(String.valueOf(tablaConsultaVentas.getValueAt(fila, 3)));
        txtIdSecuenciaEncabezado.setText(String.valueOf(tablaConsultaVentas.getValueAt(fila, 4)));

        txtDescuentoPorcentaje.setText("0.00");
        txtItbisPorcentaje.setText(String.format("%.2f", itbisRate * 100));

        String sql = "SELECT d.id_producto, p.nombre as nombre_producto, d.cantidad, d.precio, d.subtotal, d.id_unidad " +
                "FROM detalle_venta d JOIN producto p ON d.id_producto = p.id WHERE d.id_venta = ?";
        try (Connection con = conexion.obtenerConexion(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, idVenta);
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                int idProducto = rs.getInt("id_producto");
                String nombreProducto = rs.getString("nombre_producto");
                double precioProducto = rs.getDouble("precio");
                ProductoItemVenta prod = listaProductosDisponibles.stream()
                        .filter(item -> item.getId() == idProducto)
                        .findFirst()
                        .orElse(new ProductoItemVenta(idProducto, nombreProducto, precioProducto));
                String unidadNombreCargada = "Ud."; // Placeholder
                modeloDetallesProducto.addRow(new Object[]{
                        prod, rs.getInt("cantidad"), unidadNombreCargada, rs.getDouble("precio"), rs.getDouble("subtotal")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar detalles de la venta: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        calcularSubtotalGeneralDesdeDetalles();
        if (getContentPane().getComponent(1) instanceof JTabbedPane) {
            ((JTabbedPane) getContentPane().getComponent(1)).setSelectedIndex(0);
        }
    }

    private void limpiarFormularioCompleto() {
        txtIdVenta.setText("AUTOGENERADO");
        txtFechaVenta.setText("");
        txtIdClienteEncabezado.setText("");
        txtIdEmpleado.setText("");
        txtIdSecuenciaEncabezado.setText("");
        txtDescuentoPorcentaje.setText("0.00");
        txtItbisPorcentaje.setText(String.format("%.2f", itbisRate * 100));
        lblSubtotalGeneralVal.setText("0.00");
        lblTotalGeneralVal.setText("0.00");
        modeloDetallesProducto.setRowCount(0);
        if (tablaDetallesProducto.isEditing()) tablaDetallesProducto.getCellEditor().cancelCellEditing();
        tablaConsultaVentas.clearSelection();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_BOTON);
        boton.setForeground(COLOR_TEXTO_BOTON);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }
    private JButton crearBotonPequeno(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_BOTON.darker());
        boton.setForeground(COLOR_TEXTO_BOTON);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    static class PriceRenderer extends DefaultTableCellRenderer {
        public PriceRenderer() { setHorizontalAlignment(JLabel.RIGHT); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof Number) { value = String.format("RD$ %.2f", ((Number) value).doubleValue()); }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }

    static class NumberFilter extends DocumentFilter {
        private final Pattern pattern = Pattern.compile("\\d*");
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            if (pattern.matcher(newText).matches()) { super.replace(fb, offset, length, text, attrs); }
            else { Toolkit.getDefaultToolkit().beep(); }
        }
    }

    static class DecimalNumberFilter extends DocumentFilter {
        private final Pattern pattern = Pattern.compile("\\d*([.]\\d{0,2})?");
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            if (pattern.matcher(newText).matches()) { super.replace(fb, offset, length, text, attrs); }
            else { Toolkit.getDefaultToolkit().beep(); }
        }
    }

    static class DateFormatFilter extends DocumentFilter {
        private final Pattern datePattern = Pattern.compile("^(\\d{0,2}(\\/(\\d{0,2}(\\/(\\d{0,4})?)?)?)?)$");
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            if (datePattern.matcher(newText).matches()) { super.replace(fb, offset, length, text, attrs); }
            else { Toolkit.getDefaultToolkit().beep(); }
        }
    }

    private boolean esFechaValida(String fecha) {
        if (fecha == null || !fecha.trim().matches("^\\d{2}/\\d{2}/\\d{4}$")) return false;
        dateFormatUI.setLenient(false);
        try {
            dateFormatUI.parse(fecha.trim());
            return true;
        } catch (ParseException e) { return false; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Venta().setVisible(true));
    }
}