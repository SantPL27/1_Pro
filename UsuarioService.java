/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.UsuarioDAO;
import model.Usuario;

public class UsuarioService {
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public int registrarUsuario(Usuario u) throws Exception {
        // Validaciones simples
        if (u.getUsername() == null || u.getUsername().isEmpty()) {
            throw new Exception("username requerido");
        }
        if (u.getPassword() == null || u.getPassword().isEmpty()) {
            throw new Exception("password requerido");
        }
        return usuarioDAO.insertar(u);
    }

    public Usuario obtenerUsuario(int id) throws Exception {
        return usuarioDAO.buscarPorId(id);
    }

    public Usuario obtenerPorUsername(String username) throws Exception {
        return usuarioDAO.buscarPorUsername(username);
    }
}