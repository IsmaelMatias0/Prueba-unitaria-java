package com.ismael.pantalla.proceso;

import com.ismael.conexion.conexion;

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
// --- INICIO CÓDIGO AÑADIDO ---
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
// --- FIN CÓDIGO AÑADIDO ---
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Vector;
import java.util.regex.Pattern;

class ProductoItem1 {
    int id;
    String nombre;
    double precio;

    public ProductoItem1(int id, String nombre, double precio) {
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
        ProductoItem1 that = (ProductoItem1) o;
        return id == that.id;
    }

    @Override public int hashCode() { return Objects.hash(id); }
}

public class Pedidoproveedor extends JFrame {

    private JTextField txtIdPedido, txtFechaPedido, txtFechaLlegada, txtIdProveedorEncabezado, txtIdEmpleado;
    private JComboBox<String> cmbEstado;
    private JLabel lblSubtotalGeneralVal, lblTotalGeneralVal;
    private JTextField txtItbisPorcentaje;
    private final double itbisRate = 0.18;
    private JTextField txtConsultaIDPedido, txtConsultaFechaConsulta;
    private JTable tablaConsultaPedidos;
    private DefaultTableModel modeloConsultaPedidos;

    private JTable tablaDetallesProducto;
    private DefaultTableModel modeloDetallesProducto;
    private List<ProductoItem1> listaProductosDisponibles;
    private DefaultComboBoxModel<String> modeloComboBoxUnidades;

    private static final int COL_PRODUCTO = 0, COL_CANTIDAD = 1, COL_UNIDAD = 2, COL_PRECIO_UNIT = 3, COL_SUBTOTAL_LINEA = 4;

    private final Color COLOR_BOTON = new Color(217, 28, 42);
    private final Color COLOR_TEXTO_BOTON = Color.WHITE; // Cambiado a WHITE para mejor contraste
    private final Color COLOR_FONDO_PRINCIPAL = new Color(248, 249, 250);
    private final Color COLOR_HEADER_TABLA = new Color(217, 28, 42);
    private final Color COLOR_HEADER_TEXTO_TABLA = Color.black;
    private final Color COLOR_TITULO_APP = new Color(217, 28, 42);
    private final Color COLOR_BORDE_PANEL = new Color(0, 0, 0);
    private final Color COLOR_FONDO_CONSULTA_PANEL = new Color(235, 238, 241);
    private final Color COLOR_TEXTO_ETIQUETA_CONSULTA = new Color(33, 37, 41);
    private final Color COLOR_SELECCION_FILA_FONDO = COLOR_BOTON.darker();
    private final Color COLOR_SELECCION_FILA_TEXTO = Color.WHITE; // Cambiado a WHITE
    private final Color COLOR_FILA_ALTERNADA_TABLA = new Color(230, 230, 230);
    private final Color COLOR_TITULO_BORDE_PANEL = new Color(217, 28, 42);

    private final SimpleDateFormat dateFormatUI = new SimpleDateFormat("dd/MM/yyyy");
    private final SimpleDateFormat dateFormatDB = new SimpleDateFormat("yyyy-MM-dd");

    public Pedidoproveedor() {
        setTitle("Gestión de Pedido a Proveedor y Consulta de Pedidos");
        setSize(1200, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_PRINCIPAL);

        cargarProductosDisponiblesDesdeDB();
        cargarUnidadesDisponibles();

        JLabel lblTituloApp = new JLabel(" Compra", JLabel.CENTER);
        lblTituloApp.setOpaque(true);
        lblTituloApp.setBackground(COLOR_FONDO_PRINCIPAL);
        lblTituloApp.setForeground(COLOR_TITULO_APP);
        lblTituloApp.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTituloApp.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        add(lblTituloApp, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel panelGestionPedido = crearPanelGestionPedido();
        tabbedPane.addTab("<html><b>Registrar / Modificar Pedido</b></html>", null, panelGestionPedido, "Registrar o modificar datos de un pedido");

        JPanel panelConsultaPedidos = crearPanelConsultaPedidos();
        tabbedPane.addTab("<html><b>Consulta de Pedidos</b></html>", null, panelConsultaPedidos, "Consultar pedidos existentes y sus detalles");

        add(tabbedPane, BorderLayout.CENTER);

        cargarPedidosDesdeDB();
        limpiarFormularioCompleto();
    }

    private String formatFechaParaDB(String fechaUI) {
        if (fechaUI == null || fechaUI.trim().isEmpty()) return null;
        try {
            java.util.Date date = dateFormatUI.parse(fechaUI.trim());
            return dateFormatDB.format(date);
        } catch (ParseException e) {
            return null;
        }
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
        String sql = "SELECT id, nombre FROM producto ORDER BY nombre";
        try (Connection con = conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                double precioProducto = 150.00; // Precio de ejemplo
                listaProductosDisponibles.add(new ProductoItem1(rs.getInt("id"), rs.getString("nombre"), precioProducto));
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

    private JPanel crearPanelGestionPedido() {
        JPanel panelPrincipalGestion = new JPanel();
        panelPrincipalGestion.setLayout(new BoxLayout(panelPrincipalGestion, BoxLayout.Y_AXIS));
        panelPrincipalGestion.setBackground(COLOR_FONDO_PRINCIPAL);
        panelPrincipalGestion.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel panelDatosPedido = new JPanel(new GridBagLayout());
        panelDatosPedido.setBackground(COLOR_FONDO_PRINCIPAL);
        panelDatosPedido.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Datos del Pedido",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; panelDatosPedido.add(new JLabel("ID Pedido:"), gbc);
        txtIdPedido = new JTextField("AUTOGENERADO", 18);
        txtIdPedido.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtIdPedido.setEditable(false);
        gbc.gridx = 1; panelDatosPedido.add(txtIdPedido, gbc);

        gbc.gridx = 2; gbc.gridy = 0; panelDatosPedido.add(new JLabel("ID Proveedor:"), gbc);
        txtIdProveedorEncabezado = new JTextField(18);
        ((AbstractDocument) txtIdProveedorEncabezado.getDocument()).setDocumentFilter(new NumberFilter());
        gbc.gridx = 3; panelDatosPedido.add(txtIdProveedorEncabezado, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panelDatosPedido.add(new JLabel("ID Empleado (Personal):"), gbc);
        txtIdEmpleado = new JTextField(18);
        ((AbstractDocument) txtIdEmpleado.getDocument()).setDocumentFilter(new NumberFilter());
        gbc.gridx = 1; panelDatosPedido.add(txtIdEmpleado, gbc);

        gbc.gridx = 2; gbc.gridy = 1; panelDatosPedido.add(new JLabel("Fecha Pedido (dd/MM/yyyy):"), gbc);
        txtFechaPedido = new JTextField(18);
        ((AbstractDocument) txtFechaPedido.getDocument()).setDocumentFilter(new DateFormatFilter());
        gbc.gridx = 3; panelDatosPedido.add(txtFechaPedido, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panelDatosPedido.add(new JLabel("Estado:"), gbc);
        cmbEstado = new JComboBox<>(new String[]{"Pendiente", "Recibido"});
        gbc.gridx = 1; panelDatosPedido.add(cmbEstado, gbc);

        gbc.gridx = 2; gbc.gridy = 2; panelDatosPedido.add(new JLabel("Fecha Llegada (dd/MM/yyyy):"), gbc);
        txtFechaLlegada = new JTextField(18);
        ((AbstractDocument) txtFechaLlegada.getDocument()).setDocumentFilter(new DateFormatFilter());
        gbc.gridx = 3; panelDatosPedido.add(txtFechaLlegada, gbc);

        panelPrincipalGestion.add(panelDatosPedido);
        panelPrincipalGestion.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel panelDetalles = new JPanel(new BorderLayout(5, 5));
        panelDetalles.setBackground(COLOR_FONDO_PRINCIPAL);
        panelDetalles.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Detalles de Productos",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));

        modeloDetallesProducto = new DefaultTableModel(
                new String[]{"Producto", "Cantidad", "Unidad", "Precio Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == COL_PRODUCTO || column == COL_CANTIDAD || column == COL_UNIDAD;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == COL_PRODUCTO) return ProductoItem1.class;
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
                        if (e.getFirstRow() < modeloDetallesProducto.getRowCount()) {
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
        panelBotonesDetalle.setBackground(COLOR_FONDO_PRINCIPAL);
        JButton btnAgregarProductoDetalle = crearBotonPequeno("➕ Agregar");
        btnAgregarProductoDetalle.addActionListener(e -> agregarFilaVaciaDetalle());
        JButton btnEliminarProductoDetalle = crearBotonPequeno("➖ Eliminar Seleccionado");
        btnEliminarProductoDetalle.addActionListener(e -> eliminarFilaSeleccionadaDetalle());
        panelBotonesDetalle.add(btnAgregarProductoDetalle);
        panelBotonesDetalle.add(btnEliminarProductoDetalle);
        panelDetalles.add(panelBotonesDetalle, BorderLayout.SOUTH);

        panelPrincipalGestion.add(panelDetalles);
        panelPrincipalGestion.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel panelTotales = new JPanel(new GridBagLayout());
        panelTotales.setBackground(COLOR_FONDO_PRINCIPAL);
        panelTotales.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Totales Calculados",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));
        GridBagConstraints gbcTotales = new GridBagConstraints();
        gbcTotales.insets = new Insets(6, 10, 6, 10);
        gbcTotales.anchor = GridBagConstraints.EAST;

        gbcTotales.gridx = 0; gbcTotales.gridy = 0; panelTotales.add(new JLabel("Subtotal:"), gbcTotales);
        lblSubtotalGeneralVal = new JLabel("0.00");
        lblSubtotalGeneralVal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(lblSubtotalGeneralVal, gbcTotales);

        gbcTotales.gridx = 0; gbcTotales.gridy = 1; panelTotales.add(new JLabel("% ITBIS:"), gbcTotales);
        txtItbisPorcentaje = new JTextField(String.format("%.2f", itbisRate * 100), 10);
        txtItbisPorcentaje.setHorizontalAlignment(JTextField.RIGHT);
        txtItbisPorcentaje.setEditable(false);
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(txtItbisPorcentaje, gbcTotales);

        gbcTotales.gridx = 0; gbcTotales.gridy = 2; panelTotales.add(new JLabel("Total Pedido:"), gbcTotales);
        lblTotalGeneralVal = new JLabel("0.00");
        lblTotalGeneralVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalGeneralVal.setForeground(COLOR_TITULO_APP);
        gbcTotales.gridx = 1; gbcTotales.anchor = GridBagConstraints.WEST; panelTotales.add(lblTotalGeneralVal, gbcTotales);

        panelPrincipalGestion.add(panelTotales);
        panelPrincipalGestion.add(Box.createVerticalGlue());

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        panelAcciones.setBackground(COLOR_FONDO_PRINCIPAL);
        JButton btnGuardarPedido = crearBoton("💾 Guardar Pedido");
        btnGuardarPedido.addActionListener(e -> guardarModificarPedido());
        JButton btnLimpiarFormulario = crearBoton("✨ Limpiar");
        btnLimpiarFormulario.addActionListener(e -> limpiarFormularioCompleto());

        // --- INICIO CÓDIGO AÑADIDO ---
        JButton btnImprimir = crearBoton("🖨️ Imprimir Orden");
        btnImprimir.addActionListener(e -> {
            try {
                imprimirOrdenDeCompra();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error al imprimir: " + ex.getMessage(), "Error de Impresión", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
        // --- FIN CÓDIGO AÑADIDO ---

        panelAcciones.add(btnGuardarPedido);
        panelAcciones.add(btnLimpiarFormulario);
        panelAcciones.add(btnImprimir); // Botón añadido al panel
        panelPrincipalGestion.add(panelAcciones);

        return panelPrincipalGestion;
    }

    // --- INICIO CÓDIGO AÑADIDO ---
    private void imprimirOrdenDeCompra() throws PrinterException {
        if ("AUTOGENERADO".equals(txtIdPedido.getText()) || modeloDetallesProducto.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay un pedido cargado o no hay productos para imprimir.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Orden de Compra #" + txtIdPedido.getText());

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
                // Encabezado de la empresa
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString("Supermercado Hermanos", (int) pf.getImageableWidth() / 2 - 70, y);
                y += lineHeight;
                g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                g2d.drawString("RNC: [130-99999-1]", (int) pf.getImageableWidth() / 2 - 60, y);
                y += sectionSpacing;

                // Título del documento
                g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2d.drawString("ORDEN DE COMPRA", x, y);
                y += (lineHeight * 2);

                // Información del pedido
                g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2d.drawString("No. Pedido: " + txtIdPedido.getText(), x, y);
                g2d.drawString("Fecha Pedido: " + txtFechaPedido.getText(), x + 250, y);
                y += lineHeight;
                g2d.drawString("Proveedor ID: " + txtIdProveedorEncabezado.getText(), x, y);
                g2d.drawString("Fecha Llegada: " + txtFechaLlegada.getText(), x + 250, y);
                y += lineHeight;
                g2d.drawString("Empleado ID:  " + txtIdEmpleado.getText(), x, y);
                g2d.drawString("Estado: " + Objects.requireNonNull(cmbEstado.getSelectedItem()), x + 250, y);
                y += sectionSpacing;

                // Encabezado de la tabla de detalles
                int yHeader = y;
                g2d.setFont(new Font("Monospaced", Font.BOLD, 10));
                g2d.drawString("Producto", x, yHeader);
                g2d.drawString("Cant", x + 250, yHeader);
                g2d.drawString("Precio Unit.", x + 310, yHeader);
                g2d.drawString("Subtotal", x + 410, yHeader);
                y += 5;
                g2d.drawLine(x, y, (int) pf.getImageableWidth() - x, y);
                y += lineHeight;

                // Filas de la tabla de detalles
                g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
                for (int i = 0; i < modeloDetallesProducto.getRowCount(); i++) {
                    ProductoItem1 producto = (ProductoItem1) modeloDetallesProducto.getValueAt(i, COL_PRODUCTO);
                    String nombreProducto = producto.getNombre();
                    if (nombreProducto.length() > 35) { // Ajustar longitud
                        nombreProducto = nombreProducto.substring(0, 35);
                    }
                    int cantidad = (int) modeloDetallesProducto.getValueAt(i, COL_CANTIDAD);
                    double precioUnit = (double) modeloDetallesProducto.getValueAt(i, COL_PRECIO_UNIT);
                    double subtotalLinea = (double) modeloDetallesProducto.getValueAt(i, COL_SUBTOTAL_LINEA);

                    g2d.drawString(nombreProducto, x, y);
                    g2d.drawString(String.format("%d", cantidad), x + 250, y);
                    g2d.drawString(String.format("RD$ %.2f", precioUnit), x + 310, y);
                    g2d.drawString(String.format("RD$ %.2f", subtotalLinea), x + 410, y);
                    y += lineHeight;
                }

                y += 5;
                g2d.drawLine(x, y, (int) pf.getImageableWidth() - x, y);
                y += sectionSpacing;

                // Totales
                double subtotalGeneral = Double.parseDouble(lblSubtotalGeneralVal.getText().replace(",", "."));
                double itbisCalculado = subtotalGeneral * itbisRate;
                double totalGeneral = Double.parseDouble(lblTotalGeneralVal.getText().replace(",", "."));

                int xLabels = (int) pf.getImageableWidth() - 220;
                int xValues = (int) pf.getImageableWidth() - 120;

                g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2d.drawString("Subtotal:", xLabels, y);
                g2d.drawString(String.format("RD$ %.2f", subtotalGeneral), xValues, y);
                y += lineHeight;

                g2d.drawString("ITBIS (" + String.format("%.2f", itbisRate * 100) + "%):", xLabels, y);
                g2d.drawString(String.format("RD$ %.2f", itbisCalculado), xValues, y);
                y += 5;
                g2d.drawLine(xLabels, y, xValues + 90, y);
                y += lineHeight;

                g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2d.drawString("TOTAL:", xLabels, y);
                g2d.drawString(String.format("RD$ %.2f", totalGeneral), xValues, y);

            } catch (Exception e) {
                e.printStackTrace();
                throw new PrinterException("Error al generar la orden de compra: " + e.getMessage());
            }

            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            job.print();
        }
    }
    // --- FIN CÓDIGO AÑADIDO ---


    private void configurarTablaDetallesProducto() {
        tablaDetallesProducto.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        tablaDetallesProducto.getTableHeader().setForeground(COLOR_HEADER_TEXTO_TABLA);
        tablaDetallesProducto.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaDetallesProducto.setRowHeight(24);
        tablaDetallesProducto.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JComboBox<ProductoItem1> comboBoxEditorProductos = new JComboBox<>(new Vector<>(listaProductosDisponibles));
        tablaDetallesProducto.getColumnModel().getColumn(COL_PRODUCTO).setCellEditor(new DefaultCellEditor(comboBoxEditorProductos));

        tablaDetallesProducto.getColumnModel().getColumn(COL_PRODUCTO).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof ProductoItem1) {
                    value = ((ProductoItem1) value).getNombre();
                }
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        });

        JComboBox<String> comboBoxEditorUnidades = new JComboBox<>(modeloComboBoxUnidades);
        tablaDetallesProducto.getColumnModel().getColumn(COL_UNIDAD).setCellEditor(new DefaultCellEditor(comboBoxEditorUnidades));

        tablaDetallesProducto.getColumnModel().getColumn(COL_PRECIO_UNIT).setCellRenderer(new PriceRenderer());
        tablaDetallesProducto.getColumnModel().getColumn(COL_SUBTOTAL_LINEA).setCellRenderer(new PriceRenderer());

        JTextField cantidadTextField = new JTextField();
        ((AbstractDocument) cantidadTextField.getDocument()).setDocumentFilter(new NumberFilter());
        tablaDetallesProducto.getColumnModel().getColumn(COL_CANTIDAD).setCellEditor(new DefaultCellEditor(cantidadTextField));

        tablaDetallesProducto.getColumnModel().getColumn(COL_PRODUCTO).setPreferredWidth(250);
        tablaDetallesProducto.getColumnModel().getColumn(COL_CANTIDAD).setPreferredWidth(70);
        tablaDetallesProducto.getColumnModel().getColumn(COL_UNIDAD).setPreferredWidth(80);
        tablaDetallesProducto.getColumnModel().getColumn(COL_PRECIO_UNIT).setPreferredWidth(100);
        tablaDetallesProducto.getColumnModel().getColumn(COL_SUBTOTAL_LINEA).setPreferredWidth(100);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tablaDetallesProducto.getColumnModel().getColumn(COL_CANTIDAD).setCellRenderer(rightRenderer);
    }

    private void agregarFilaVaciaDetalle() {
        if (!listaProductosDisponibles.isEmpty()) {
            ProductoItem1 primerProducto = listaProductosDisponibles.get(0);
            modeloDetallesProducto.addRow(new Object[]{
                    primerProducto, 1, modeloComboBoxUnidades.getElementAt(0), primerProducto.getPrecio(), primerProducto.getPrecio()
            });
            int newRow = modeloDetallesProducto.getRowCount() - 1;
            tablaDetallesProducto.setRowSelectionInterval(newRow, newRow);
            tablaDetallesProducto.editCellAt(newRow, COL_PRODUCTO);
        } else {
            JOptionPane.showMessageDialog(this, "No hay productos disponibles para agregar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarFilaSeleccionadaDetalle() {
        int filaSeleccionada = tablaDetallesProducto.getSelectedRow();
        if (filaSeleccionada >= 0) {
            if (tablaDetallesProducto.isEditing()) {
                tablaDetallesProducto.getCellEditor().stopCellEditing();
            }
            modeloDetallesProducto.removeRow(filaSeleccionada);
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarFilaDetalleProducto(int fila) {
        if (fila < 0 || fila >= modeloDetallesProducto.getRowCount()) return;

        if (tablaDetallesProducto.isEditing()) {
            tablaDetallesProducto.getCellEditor().stopCellEditing();
        }

        Object productoObj = modeloDetallesProducto.getValueAt(fila, COL_PRODUCTO);
        if (!(productoObj instanceof ProductoItem1)) return;
        ProductoItem1 productoSeleccionado = (ProductoItem1) productoObj;

        Object cantidadObj = modeloDetallesProducto.getValueAt(fila, COL_CANTIDAD);
        int cantidad = 0;
        try {
            cantidad = Integer.parseInt(String.valueOf(cantidadObj));
            if (cantidad < 0) cantidad = 0;
        } catch (NumberFormatException e) {
            cantidad = 0;
        }

        if (!Objects.equals(modeloDetallesProducto.getValueAt(fila, COL_CANTIDAD), cantidad)) {
            modeloDetallesProducto.setValueAt(cantidad, fila, COL_CANTIDAD);
        }

        double precioUnitario = productoSeleccionado.getPrecio();
        double subtotalLinea = precioUnitario * cantidad;

        modeloDetallesProducto.setValueAt(precioUnitario, fila, COL_PRECIO_UNIT);
        modeloDetallesProducto.setValueAt(subtotalLinea, fila, COL_SUBTOTAL_LINEA);
    }

    private void calcularSubtotalGeneralDesdeDetalles() {
        double subtotalGeneralCalculado = 0.0;
        for (int i = 0; i < modeloDetallesProducto.getRowCount(); i++) {
            Object subtotalObj = modeloDetallesProducto.getValueAt(i, COL_SUBTOTAL_LINEA);
            if (subtotalObj instanceof Number) {
                subtotalGeneralCalculado += ((Number) subtotalObj).doubleValue();
            }
        }
        lblSubtotalGeneralVal.setText(String.format("%.2f", subtotalGeneralCalculado));
        calcularTotalesFinales();
    }

    private void calcularTotalesFinales() {
        double subtotalGeneral;
        try {
            subtotalGeneral = Double.parseDouble(lblSubtotalGeneralVal.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            subtotalGeneral = 0.0;
        }

        double itbisCalculado = subtotalGeneral * itbisRate;
        double totalGeneral = subtotalGeneral + itbisCalculado;

        lblTotalGeneralVal.setText(String.format("%.2f", totalGeneral));
    }

    private void guardarModificarPedido() {
        if (txtIdProveedorEncabezado.getText().trim().isEmpty() || txtIdEmpleado.getText().trim().isEmpty() ||
                txtFechaPedido.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Proveedor, ID Empleado y Fecha Pedido son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!esFechaValida(txtFechaPedido.getText().trim())) {
            JOptionPane.showMessageDialog(this, "El formato de Fecha Pedido no es válido (dd/MM/yyyy).", "Error de Fecha", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String fechaLlegadaStr = txtFechaLlegada.getText().trim();
        if (!fechaLlegadaStr.isEmpty() && !esFechaValida(fechaLlegadaStr)) {
            JOptionPane.showMessageDialog(this, "El formato de Fecha Llegada no es válido (dd/MM/yyyy).", "Error de Fecha", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (modeloDetallesProducto.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Debe agregar al menos un producto al detalle del pedido.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String idPedidoInterfaz = txtIdPedido.getText();
        int idProveedor;
        int idPersonal;
        try {
            idProveedor = Integer.parseInt(txtIdProveedorEncabezado.getText().trim());
            idPersonal = Integer.parseInt(txtIdEmpleado.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID Proveedor e ID Empleado deben ser números.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String fechaPedidoDB = formatFechaParaDB(txtFechaPedido.getText().trim());
        String fechaLlegadaDB = fechaLlegadaStr.isEmpty() ? null : formatFechaParaDB(fechaLlegadaStr);
        String estado = (String) cmbEstado.getSelectedItem();

        Connection con = null;
        try {
            con = conexion.obtenerConexion();
            con.setAutoCommit(false);

            boolean esNuevoPedido = "AUTOGENERADO".equals(idPedidoInterfaz);
            int pedidoIdParaDetalles;

            if (esNuevoPedido) {
                String sqlEncabezado = "INSERT INTO pedido_proveedor (id_proveedor, fecha_pedido, fecha_llegada, estado, id_personal) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstEncabezado = con.prepareStatement(sqlEncabezado, Statement.RETURN_GENERATED_KEYS)) {
                    pstEncabezado.setInt(1, idProveedor);
                    pstEncabezado.setString(2, fechaPedidoDB);
                    if (fechaLlegadaDB != null) pstEncabezado.setString(3, fechaLlegadaDB);
                    else pstEncabezado.setNull(3, Types.DATE);
                    pstEncabezado.setString(4, estado);
                    pstEncabezado.setInt(5, idPersonal);
                    pstEncabezado.executeUpdate();

                    try (ResultSet generatedKeys = pstEncabezado.getGeneratedKeys()) {
                        if (generatedKeys.next()) pedidoIdParaDetalles = generatedKeys.getInt(1);
                        else throw new SQLException("Fallo al crear el pedido, no se obtuvo el ID.");
                    }
                }
                JOptionPane.showMessageDialog(this, "Pedido guardado exitosamente con ID: " + pedidoIdParaDetalles, "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                pedidoIdParaDetalles = Integer.parseInt(idPedidoInterfaz);
                String sqlUpdateEncabezado = "UPDATE pedido_proveedor SET id_proveedor = ?, fecha_pedido = ?, fecha_llegada = ?, estado = ?, id_personal = ? WHERE id = ?";
                try (PreparedStatement pstUpdateEncabezado = con.prepareStatement(sqlUpdateEncabezado)) {
                    pstUpdateEncabezado.setInt(1, idProveedor);
                    pstUpdateEncabezado.setString(2, fechaPedidoDB);
                    if (fechaLlegadaDB != null) pstUpdateEncabezado.setString(3, fechaLlegadaDB);
                    else pstUpdateEncabezado.setNull(3, Types.DATE);
                    pstUpdateEncabezado.setString(4, estado);
                    pstUpdateEncabezado.setInt(5, idPersonal);
                    pstUpdateEncabezado.setInt(6, pedidoIdParaDetalles);
                    pstUpdateEncabezado.executeUpdate();
                }

                String sqlDeleteDetalles = "DELETE FROM detalle_pedido_proveedor WHERE id_pedido = ?";
                try (PreparedStatement pstDelete = con.prepareStatement(sqlDeleteDetalles)) {
                    pstDelete.setInt(1, pedidoIdParaDetalles);
                    pstDelete.executeUpdate();
                }
                JOptionPane.showMessageDialog(this, "Pedido ID: " + pedidoIdParaDetalles + " modificado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }

            String sqlDetalle = "INSERT INTO detalle_pedido_proveedor (id_pedido, id_producto, cantidad, total) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstDetalle = con.prepareStatement(sqlDetalle)) {
                for (int i = 0; i < modeloDetallesProducto.getRowCount(); i++) {
                    ProductoItem1 producto = (ProductoItem1) modeloDetallesProducto.getValueAt(i, COL_PRODUCTO);
                    int cantidad = (Integer) modeloDetallesProducto.getValueAt(i, COL_CANTIDAD);
                    double subtotalLinea = ((Number) modeloDetallesProducto.getValueAt(i, COL_SUBTOTAL_LINEA)).doubleValue();

                    pstDetalle.setInt(1, pedidoIdParaDetalles);
                    pstDetalle.setInt(2, producto.getId());
                    pstDetalle.setInt(3, cantidad);
                    pstDetalle.setDouble(4, subtotalLinea);
                    pstDetalle.addBatch();
                }
                pstDetalle.executeBatch();
            }

            con.commit();

        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Error al guardar en la base de datos: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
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

        cargarPedidosDesdeDB();
        limpiarFormularioCompleto();
    }

    private JPanel crearPanelConsultaPedidos() {
        JPanel panelConsulta = new JPanel(new BorderLayout(15, 15));
        panelConsulta.setBackground(COLOR_FONDO_CONSULTA_PANEL);
        panelConsulta.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelFiltros.setBackground(COLOR_FONDO_CONSULTA_PANEL);
        panelFiltros.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1), "Buscar Pedido",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 14), COLOR_TITULO_BORDE_PANEL));

        panelFiltros.add(new JLabel("Buscar por ID Pedido:"));
        txtConsultaIDPedido = new JTextField(15);
        ((AbstractDocument) txtConsultaIDPedido.getDocument()).setDocumentFilter(new NumberFilter());
        panelFiltros.add(txtConsultaIDPedido);

        panelFiltros.add(new JLabel("Buscar por Fecha Pedido (dd/MM/yyyy):"));
        txtConsultaFechaConsulta = new JTextField(15);
        ((AbstractDocument) txtConsultaFechaConsulta.getDocument()).setDocumentFilter(new DateFormatFilter());
        panelFiltros.add(txtConsultaFechaConsulta);

        JButton btnBuscar = crearBotonPequeno("🔍 Buscar");
        btnBuscar.addActionListener(e -> cargarPedidosDesdeDB());
        panelFiltros.add(btnBuscar);

        panelConsulta.add(panelFiltros, BorderLayout.NORTH);

        String[] columnasConsulta = {"ID Pedido", "Fecha Pedido", "Fecha Llegada", "ID Proveedor", "ID Personal", "Estado", "Subtotal", "ITBIS", "Total"};
        modeloConsultaPedidos = new DefaultTableModel(columnasConsulta, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex >= 6) return Double.class;
                return super.getColumnClass(columnIndex);
            }
        };
        tablaConsultaPedidos = new JTable(modeloConsultaPedidos);
        configurarTablaConsulta();

        panelConsulta.add(new JScrollPane(tablaConsultaPedidos), BorderLayout.CENTER);

        JPanel panelAccionesConsulta = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelAccionesConsulta.setBackground(COLOR_FONDO_CONSULTA_PANEL);
        JButton btnCargarPedido = crearBoton("✏ Cargar para Modificar");
        btnCargarPedido.addActionListener(e -> cargarPedidoSeleccionadoParaModificar());
        JButton btnEliminarPedido = crearBoton("🗑 Eliminar Pedido");
        btnEliminarPedido.addActionListener(e -> eliminarPedidoSeleccionadoDeDB());
        panelAccionesConsulta.add(btnCargarPedido);
        panelAccionesConsulta.add(btnEliminarPedido);

        panelConsulta.add(panelAccionesConsulta, BorderLayout.SOUTH);

        return panelConsulta;
    }

    private void configurarTablaConsulta() {
        tablaConsultaPedidos.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        tablaConsultaPedidos.getTableHeader().setForeground(COLOR_HEADER_TEXTO_TABLA);
        tablaConsultaPedidos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaConsultaPedidos.setRowHeight(24);
        tablaConsultaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablaConsultaPedidos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FILA_ALTERNADA_TABLA);
                    c.setForeground(table.getForeground());
                } else {
                    c.setBackground(COLOR_SELECCION_FILA_FONDO);
                    c.setForeground(COLOR_SELECCION_FILA_TEXTO);
                }
                if (column >= 6) {
                    setHorizontalAlignment(JLabel.RIGHT);
                    if (value instanceof Number) {
                        setText(String.format("RD$ %.2f", ((Number) value).doubleValue()));
                    }
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                }
                return c;
            }
        });
    }

    private void cargarPedidosDesdeDB() {
        modeloConsultaPedidos.setRowCount(0);
        String idFiltro = txtConsultaIDPedido.getText().trim();
        String fechaFiltroUI = txtConsultaFechaConsulta.getText().trim();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT p.id, p.fecha_pedido, p.fecha_llegada, p.id_proveedor, p.id_personal, p.estado, " +
                        "ISNULL((SELECT SUM(d.total) FROM detalle_pedido_proveedor d WHERE d.id_pedido = p.id), 0) as subtotal_calculado " +
                        "FROM pedido_proveedor p "
        );

        List<Object> params = new ArrayList<>();
        List<String> conditions = new ArrayList<>();

        if (!idFiltro.isEmpty()) {
            try {
                conditions.add("p.id = ?");
                params.add(Integer.parseInt(idFiltro));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID de Pedido para filtro debe ser un número.", "Error de Filtro", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (!fechaFiltroUI.isEmpty()) {
            if (esFechaValida(fechaFiltroUI)) {
                conditions.add("CONVERT(date, p.fecha_pedido) = ?");
                params.add(formatFechaParaDB(fechaFiltroUI));
            } else {
                JOptionPane.showMessageDialog(this, "Formato de fecha para filtro no válido (dd/MM/yyyy).", "Error de Filtro", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (!conditions.isEmpty()) {
            sqlBuilder.append("WHERE ").append(String.join(" AND ", conditions));
        }

        sqlBuilder.append(" ORDER BY p.id DESC");

        try (Connection con = conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) pst.setObject(i + 1, params.get(i));

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                double subtotal = rs.getDouble("subtotal_calculado");
                double itbis = subtotal * itbisRate;
                double total = subtotal + itbis;

                modeloConsultaPedidos.addRow(new Object[]{
                        rs.getInt("id"),
                        formatFechaParaUI(rs.getString("fecha_pedido")),
                        rs.getString("fecha_llegada") != null ? formatFechaParaUI(rs.getString("fecha_llegada")) : "",
                        rs.getInt("id_proveedor"),
                        rs.getInt("id_personal"),
                        rs.getString("estado"),
                        subtotal, itbis, total
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar pedidos: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cargarPedidoSeleccionadoParaModificar() {
        int filaSeleccionada = tablaConsultaPedidos.getSelectedRow();
        if (filaSeleccionada >= 0) {
            limpiarFormularioCompleto();

            int idPedido = (Integer) modeloConsultaPedidos.getValueAt(filaSeleccionada, 0);

            txtIdPedido.setText(String.valueOf(idPedido));
            txtFechaPedido.setText(String.valueOf(modeloConsultaPedidos.getValueAt(filaSeleccionada, 1)));
            txtFechaLlegada.setText(String.valueOf(modeloConsultaPedidos.getValueAt(filaSeleccionada, 2)));
            txtIdProveedorEncabezado.setText(String.valueOf(modeloConsultaPedidos.getValueAt(filaSeleccionada, 3)));
            txtIdEmpleado.setText(String.valueOf(modeloConsultaPedidos.getValueAt(filaSeleccionada, 4)));
            cmbEstado.setSelectedItem(modeloConsultaPedidos.getValueAt(filaSeleccionada, 5));

            String sqlDetalles = "SELECT d.id_producto, pr.nombre, d.cantidad, d.total " +
                    "FROM detalle_pedido_proveedor d JOIN producto pr ON d.id_producto = pr.id " +
                    "WHERE d.id_pedido = ?";

            try (Connection con = conexion.obtenerConexion();
                 PreparedStatement pstDetalles = con.prepareStatement(sqlDetalles)) {

                pstDetalles.setInt(1, idPedido);
                ResultSet rsDetalles = pstDetalles.executeQuery();

                modeloDetallesProducto.setRowCount(0);
                while (rsDetalles.next()) {
                    int idProd = rsDetalles.getInt("id_producto");
                    String nombreProd = rsDetalles.getString("nombre");

                    ProductoItem1 productoEncontrado = listaProductosDisponibles.stream()
                            .filter(p -> p.getId() == idProd).findFirst()
                            .orElse(new ProductoItem1(idProd, nombreProd, 0)); // Fallback

                    int cantidad = rsDetalles.getInt("cantidad");
                    double subtotalLinea = rsDetalles.getDouble("total");
                    double precioUnitario = (cantidad > 0) ? subtotalLinea / cantidad : productoEncontrado.getPrecio();

                    modeloDetallesProducto.addRow(new Object[]{
                            productoEncontrado, cantidad, "Ud.", precioUnitario, subtotalLinea
                    });
                }

                calcularSubtotalGeneralDesdeDetalles();

                if (getContentPane().getComponent(1) instanceof JTabbedPane) {
                    ((JTabbedPane) getContentPane().getComponent(1)).setSelectedIndex(0);
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al cargar los detalles del pedido: " + e.getMessage(), "Error de BD", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }

        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido de la tabla para cargar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarPedidoSeleccionadoDeDB() {
        int filaSeleccionada = tablaConsultaPedidos.getSelectedRow();
        if (filaSeleccionada >= 0) {
            int idPedido = (Integer) modeloConsultaPedidos.getValueAt(filaSeleccionada, 0);
            int confirmacion = JOptionPane.showConfirmDialog(this,
                    "¿Está seguro de que desea eliminar el pedido con ID: " + idPedido + "?\nEsta acción no se puede deshacer.",
                    "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirmacion == JOptionPane.YES_OPTION) {
                Connection con = null;
                try {
                    con = conexion.obtenerConexion();
                    con.setAutoCommit(false);

                    String sqlDetalle = "DELETE FROM detalle_pedido_proveedor WHERE id_pedido = ?";
                    try (PreparedStatement pstDetalle = con.prepareStatement(sqlDetalle)) {
                        pstDetalle.setInt(1, idPedido);
                        pstDetalle.executeUpdate();
                    }

                    String sqlEncabezado = "DELETE FROM pedido_proveedor WHERE id = ?";
                    try (PreparedStatement pstEncabezado = con.prepareStatement(sqlEncabezado)) {
                        pstEncabezado.setInt(1, idPedido);
                        if (pstEncabezado.executeUpdate() == 0)
                            throw new SQLException("No se encontró el pedido a eliminar.");
                    }

                    con.commit();
                    JOptionPane.showMessageDialog(this, "Pedido eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    cargarPedidosDesdeDB();
                    limpiarFormularioCompleto();

                } catch (SQLException e) {
                    try { if (con != null) con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                    JOptionPane.showMessageDialog(this, "Error al eliminar el pedido: " + e.getMessage(), "Error de BD", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                } finally {
                    try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (SQLException ex) { ex.printStackTrace(); }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiarFormularioCompleto() {
        txtIdPedido.setText("AUTOGENERADO");
        txtFechaPedido.setText("");
        txtFechaLlegada.setText("");
        txtIdProveedorEncabezado.setText("");
        txtIdEmpleado.setText("");
        cmbEstado.setSelectedIndex(0);
        lblSubtotalGeneralVal.setText("0.00");
        lblTotalGeneralVal.setText("0.00");
        modeloDetallesProducto.setRowCount(0);
        if (tablaDetallesProducto.isEditing()) {
            tablaDetallesProducto.getCellEditor().cancelCellEditing();
        }
        tablaConsultaPedidos.clearSelection();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_BOTON);
        boton.setForeground(COLOR_TEXTO_BOTON);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JButton crearBotonPequeno(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_BOTON.darker());
        boton.setForeground(COLOR_TEXTO_BOTON);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    class PriceRenderer extends DefaultTableCellRenderer {
        public PriceRenderer() {
            setHorizontalAlignment(JLabel.RIGHT);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof Number) {
                value = String.format("RD$ %.2f", ((Number) value).doubleValue());
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }

    class NumberFilter extends DocumentFilter {
        private final Pattern pattern = Pattern.compile("\\d*");
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            if (pattern.matcher(newText).matches()) {
                super.replace(fb, offset, length, text, attrs);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }

    class DateFormatFilter extends DocumentFilter {
        private final Pattern datePattern = Pattern.compile("^(\\d{0,2}(\\/(\\d{0,2}(\\/(\\d{0,4})?)?)?)?)$");
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            if (datePattern.matcher(newText).matches()) {
                super.replace(fb, offset, length, text, attrs);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }

    private boolean esFechaValida(String fecha) {
        if (fecha == null || !fecha.trim().matches("^\\d{2}/\\d{2}/\\d{4}$")) return false;
        dateFormatUI.setLenient(false);
        try {
            dateFormatUI.parse(fecha.trim());
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new Pedidoproveedor().setVisible(true));
    }
}