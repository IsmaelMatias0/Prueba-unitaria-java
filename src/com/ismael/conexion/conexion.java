package com.ismael.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexion {

    // Datos de conexión (los ponemos como constantes)
    private static final String url = "jdbc:sqlserver://DESKTOP-24OE4B9\\ISMAELDB:1433;databaseName=super;encrypt=true;trustServerCertificate=true";
    private static final String user = "ana";
    private static final String password = "1234";

    // Método para obtener la conexión
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static void main(String[] args) {
        try {
            Connection con = obtenerConexion();
            System.out.println("Conexión exitosa a SQL Server.");
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}
