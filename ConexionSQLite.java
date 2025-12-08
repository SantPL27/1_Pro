/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;



import java.sql.*;

public class ConexionSQLite {

    private static final String URL = "jdbc:sqlite:data/logistica.db";

    // Retorna conexión
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

}