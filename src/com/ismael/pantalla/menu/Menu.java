package com.ismael.pantalla.menu;

import com.ismael.pantalla.proceso.Pedidoproveedor;
import com.ismael.pantalla.proceso.Venta;
import com.ismael.pantalla.registro.Cliente;
import com.ismael.pantalla.registro.Producto;
import com.ismael.pantalla.registro.Proveedor;
import com.ismael.pantalla.registro.RegistroEmpleado;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class Menu extends JFrame {

    public Menu() {
        setTitle("Menú Principal");
        setSize(600, 500);
        setLocationRelativeTo(null); // Centrar ventana
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.add(Box.createVerticalStrut(30));

        JLabel titulo = new JLabel("Menú Principal", JLabel.CENTER);
        titulo.setFont(new Font("Arial Black", Font.BOLD, 26));
        titulo.setForeground(new Color(217, 28, 42));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(30));

        Map<String, Runnable> acciones = new LinkedHashMap<>();
        acciones.put("Registro", this::mostrarSubmenuRegistro);
        acciones.put("Proceso", this::mostrarSubmenuProceso);
        acciones.put("Consulta", this::mostrarSubmenuConsulta);
        acciones.put("Salir", () -> System.exit(0));

        for (Map.Entry<String, Runnable> entrada : acciones.entrySet()) {
            JButton boton;
            if (entrada.getKey().equals("Salir")) {
                boton = crearBotonSalir(entrada.getKey());
            } else {
                boton = crearBoton(entrada.getKey(), entrada.getValue());
            }
            panel.add(boton);
            panel.add(Box.createVerticalStrut(15));
        }

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        contenedor.setBackground(Color.WHITE);
        contenedor.add(panel, BorderLayout.CENTER);

        add(contenedor);
    }

    private void mostrarSubmenuRegistro() {
        JFrame submenu = new JFrame("Submenú Registro");
        submenu.setSize(400, 350);
        submenu.setLocationRelativeTo(this);
        submenu.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.add(Box.createVerticalStrut(30));

        panel.add(crearBoton("Cliente", () -> new Cliente().setVisible(true)));
        panel.add(Box.createVerticalStrut(15));
        panel.add(crearBoton("Empleado", () -> new RegistroEmpleado().setVisible(true)));
        panel.add(Box.createVerticalStrut(15));
        panel.add(crearBoton("Proveedor", () -> new Proveedor().setVisible(true)));
        panel.add(Box.createVerticalStrut(15));
        panel.add(crearBoton("Producto", () -> new Producto().setVisible(true)));

        submenu.add(panel);
        submenu.setVisible(true);
    }

    private void mostrarSubmenuProceso() {
        JFrame submenu = new JFrame("Submenú Proceso");
        submenu.setSize(400, 300);
        submenu.setLocationRelativeTo(this);
        submenu.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.add(Box.createVerticalStrut(30));

        panel.add(crearBoton("Venta", () -> new Venta().setVisible(true)));
        panel.add(Box.createVerticalStrut(15));
        panel.add(crearBoton("Compra", () -> new Pedidoproveedor().setVisible(true)));

        submenu.add(panel);
        submenu.setVisible(true);
    }

    private void mostrarSubmenuConsulta() {
        JFrame submenu = new JFrame("Submenú Consulta");
        submenu.setSize(400, 300);
        submenu.setLocationRelativeTo(this);
        submenu.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.add(Box.createVerticalStrut(30));

        panel.add(crearBoton("Consulta 1", () -> JOptionPane.showMessageDialog(submenu, "Acción Consulta 1")));
        panel.add(Box.createVerticalStrut(15));
        panel.add(crearBoton("Consulta 2", () -> JOptionPane.showMessageDialog(submenu, "Acción Consulta 2")));
        panel.add(Box.createVerticalStrut(15));
        panel.add(crearBoton("Consulta 3", () -> JOptionPane.showMessageDialog(submenu, "Acción Consulta 3")));

        submenu.add(panel);
        submenu.setVisible(true);
    }

    private JButton crearBoton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        boton.setMaximumSize(new Dimension(300, 45));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setBackground(new Color(217, 28, 42));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private JButton crearBotonSalir(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        boton.setMaximumSize(new Dimension(300, 45));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setBackground(Color.WHITE);
        boton.setForeground(new Color(217, 28, 42));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        boton.addActionListener(e -> System.exit(0));
        return boton;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JTextField userField = new JTextField();
            JPasswordField passField = new JPasswordField();
            Object[] loginFields = {
                    "Usuario:", userField,
                    "Contraseña:", passField
            };

            int option = JOptionPane.showConfirmDialog(null, loginFields, "Login", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String user = userField.getText();
                String password = new String(passField.getPassword());

                if (verificarCredenciales(user, password)) {
                    JOptionPane.showMessageDialog(null, "Bienvenido, " + user + "!");
                    new Menu().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos.");
                }
            }
        });
    }

   private static boolean verificarCredenciales(String usuario, String contrasena) {
        String sql = "SELECT COUNT(*) FROM LoginUser WHERE usuario = ? AND contrasena = ?";
       try (Connection con = com.ismael.conexion.conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
              ps.setString(1, usuario);
              ps.setString(2, contrasena);
               ResultSet rs = ps.executeQuery();
               if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
           JOptionPane.showMessageDialog(null, "Error en la base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
         }
        return false;
   }
}