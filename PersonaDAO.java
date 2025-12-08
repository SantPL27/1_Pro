/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;





import java.sql.*;
import model.Persona;
import model.PersonaJuridica;
import model.PersonaNatural;
import utils.ConexionSQLite;

public class PersonaDAO {

    // Inserta persona (soporta natural y juridica). Devuelve id generado
    public int insertar(Persona p) throws SQLException {
        String sql = "INSERT INTO persona(tipo, direccion, nombres, apellidos, dni, razonSocial, ruc) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (p instanceof PersonaNatural) {
                PersonaNatural pn = (PersonaNatural) p;
                ps.setString(1, "NATURAL");
                ps.setString(2, pn.getDireccion());
                ps.setString(3, pn.getNombres());
                ps.setString(4, pn.getApellidos());
                ps.setString(5, pn.getDni());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            } else if (p instanceof PersonaJuridica) {
                PersonaJuridica pj = (PersonaJuridica) p;
                ps.setString(1, "JURIDICA");
                ps.setString(2, pj.getDireccion());
                ps.setNull(3, Types.VARCHAR);
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.VARCHAR);
                ps.setString(6, pj.getRazonSocial());
                ps.setString(7, pj.getRuc());
            } else {
                throw new SQLException("Tipo de Persona no soportado");
            }

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    p.setId(id);
                    return id;
                } else {
                    throw new SQLException("No se pudo obtener el id generado para Persona");
                }
            }
        }
    }

    // Buscar persona por id y devolver el objeto correcto
    public Persona buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM persona WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String tipo = rs.getString("tipo");
                    if ("NATURAL".equalsIgnoreCase(tipo)) {
                        PersonaNatural pn = new PersonaNatural();
                        pn.setId(rs.getInt("id"));
                        pn.setDireccion(rs.getString("direccion"));
                        pn.setNombres(rs.getString("nombres"));
                        pn.setApellidos(rs.getString("apellidos"));
                        pn.setDni(rs.getString("dni"));
                        return pn;
                    } else {
                        PersonaJuridica pj = new PersonaJuridica();
                        pj.setId(rs.getInt("id"));
                        pj.setDireccion(rs.getString("direccion"));
                        pj.setRazonSocial(rs.getString("razonSocial"));
                        pj.setRuc(rs.getString("ruc"));
                        return pj;
                    }
                }
            }
        }
        return null;
    }
}
