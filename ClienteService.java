/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;



import dao.ClienteDAO;
import java.util.List;
import model.Cliente;

public class ClienteService {
    private ClienteDAO clienteDAO = new ClienteDAO();

    public int registrarCliente(Cliente c) throws Exception {
        // Validaciones simples
        if (c.getUsuario() == null) throw new Exception("Cliente debe tener un Usuario");
        return clienteDAO.insertar(c);
    }

    public Cliente obtenerCliente(int id) throws Exception {
        return clienteDAO.buscarPorId(id);
    }

    public List<Cliente> listarClientes() throws Exception {
        return clienteDAO.listarTodos();
    }
}
