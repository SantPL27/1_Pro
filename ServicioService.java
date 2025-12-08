package service;

import dao.ServicioDAO;
import model.Servicio;

import java.util.List;

public class ServicioService {
    private ServicioDAO servicioDAO = new ServicioDAO();

    // Registrar un servicio
    public int registrarServicio(Servicio servicio) throws Exception {
        if (servicio.getModalidad() == null || servicio.getModalidad().isEmpty()) {
            throw new Exception("Modalidad de servicio es requerida");
        }
        if (servicio.getTarifa() <= 0) {
            throw new Exception("La tarifa debe ser mayor a cero");
        }
        if (servicio.getFecha() == null || servicio.getFecha().isEmpty()) {
            throw new Exception("Fecha de servicio es requerida");
        }
        if (servicio.getHora() == null || servicio.getHora().isEmpty()) {
            throw new Exception("Hora de servicio es requerida");
        }
        return servicioDAO.insertar(servicio);
    }

    // Obtener un servicio por ID
    public Servicio obtenerServicio(int id) throws Exception {
        return servicioDAO.buscarPorId(id);
    }
    
    // Listar todos los servicios
    public List<Servicio> listarServicios() throws Exception {
        return servicioDAO.listarTodos();
    }
}