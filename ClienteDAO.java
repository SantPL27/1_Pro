/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;
import model.Usuario;
import utils.ConexionSQLite;

public class ClienteDAO {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Inserta cliente (inserta su usuario si no tiene id)
    public int insertar(Cliente c) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionSQLite.getConnection();
            conn.setAutoCommit(false);

            Usuario u = c.getUsuario();
            if (u != null && u.getId() == 0) {
                usuarioDAO.insertar(u); // esto también inserta persona si corresponde
            }

            String sql = "INSERT INTO cliente(usuario_id) VALUES(?)";
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, u.getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    c.setId(id);
                    conn.commit();
                    return id;
                } else {
                    conn.rollback();
                    throw new SQLException("No se obtuvo id generado para Cliente");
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

    // Buscar cliente por id (carga usuario y persona)
    public Cliente buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int usuarioId = rs.getInt("usuario_id");
                    Usuario u = usuarioDAO.buscarPorId(usuarioId);
                    Cliente c = new Cliente();
                    c.setId(id);
                    c.setUsuario(u);
                    return c;
                }
            }
        }
        return null;
    }

    // Listar todos los clientes
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id FROM cliente";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                Cliente c = buscarPorId(id);
                if (c != null) lista.add(c);
            }
        }
        return lista;
    }
}
