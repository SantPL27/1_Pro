/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;





import java.sql.*;
import model.Persona;



import model.Usuario;
import utils.ConexionSQLite;

public class UsuarioDAO {

    private PersonaDAO personaDAO = new PersonaDAO();

    // Inserta usuario y su persona (si persona.id == 0, la inserta primero)
    public int insertar(Usuario u) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionSQLite.getConnection();
            conn.setAutoCommit(false);

            // insertar persona si no tiene id
            Persona persona = u.getPersona();
            if (persona != null && persona.getId() == 0) {
                int personaId = personaDAO.insertar(persona);
                persona.setId(personaId);
            }

            String sql = "INSERT INTO usuario(username, password, rol, persona_id) VALUES(?,?,?,?)";
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol());
            if (u.getPersona() != null) ps.setInt(4, u.getPersona().getId());
            else ps.setNull(4, Types.INTEGER);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    u.setId(id);
                    conn.commit();
                    return id;
                } else {
                    conn.rollback();
                    throw new SQLException("No se obtuvo id generado para Usuario");
                }
            }

        } catch (SQLException ex) {
            if (conn != null) try { conn.rollback(); } catch (SQLException e) {}
            throw ex;
        } finally {
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    // Buscar usuario por id (y carga la persona asociada)
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRol(rs.getString("rol"));
                    int personaId = rs.getInt("persona_id");
                    if (!rs.wasNull()) {
                        Persona p = (Persona) personaDAO.buscarPorId(personaId);
                        u.setPersona(p);
                    }
                    return u;
                }
            }
        }
        return null;
    }

    // Buscar usuario por username
    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE username = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRol(rs.getString("rol"));
                    int personaId = rs.getInt("persona_id");
                    if (!rs.wasNull()) {
                        u.setPersona(new PersonaDAO().buscarPorId(personaId));
                    }
                    return u;
                }
            }
        }
        return null;
    }
}
