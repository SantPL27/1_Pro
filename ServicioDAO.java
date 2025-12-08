package dao;

import utils.ConexionSQLite;
import model.Servicio;
import model.Almacenamiento;
import model.Distribucion;
import model.Transporte;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {

    // Insertar un servicio (almacenamiento, distribución o transporte)
    public int insertar(Servicio servicio) throws SQLException {
        String sql = "INSERT INTO servicio(tipoServicio, modalidad, tarifa, fecha, hora) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, servicio.getTipoServicio());
            ps.setString(2, servicio.getModalidad());
            ps.setDouble(3, servicio.getTarifa());
            ps.setString(4, servicio.getFecha());
            ps.setString(5, servicio.getHora());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    servicio.setId(id);
                    return id;
                } else {
                    throw new SQLException("No se pudo obtener el id generado para Servicio");
                }
            }
        }
    }

    // Buscar un servicio por ID
    public Servicio buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM servicio WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String tipo = rs.getString("tipoServicio");
                    String modalidad = rs.getString("modalidad");
                    double tarifa = rs.getDouble("tarifa");
                    String fecha = rs.getString("fecha");
                    String hora = rs.getString("hora");

                    Servicio servicio;
                    switch (tipo) {
                        case "ALMACENAMIENTO":
                            servicio = new Almacenamiento(modalidad, tarifa, fecha, hora);
                            break;
                        case "DISTRIBUCION":
                            servicio = new Distribucion(modalidad, tarifa, fecha, hora);
                            break;
                        case "TRANSPORTE":
                            servicio = new Transporte(modalidad, tarifa, fecha, hora);
                            break;
                        default:
                            throw new SQLException("Tipo de servicio no soportado");
                    }
                    servicio.setId(rs.getInt("id"));
                    return servicio;
                }
            }
        }
        return null;
    }
    
    // Listar todos los servicios
    public List<Servicio> listarTodos() throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT id FROM servicio";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                Servicio s = buscarPorId(id);
                if (s != null) lista.add(s);
            }
        }
        return lista;
    }
}