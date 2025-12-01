/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
public class Usuario {
    
    private int id;
    private String username;
    private String password;
    private String rol; // ADMIN | CLIENTE
    private Persona persona;

    public Usuario() {}

    public int getId() { 
        return id; 
    }
    public void setId(int id) { 
        this.id = id; 
    }

    public String getUsername() { 
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username; 
    }

    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password; 
    }

    public String getRol() {
        return rol; 
    }
    
    public void setRol(String rol) { 
        this.rol = rol;
    }

    public Persona getPersona() {
        return persona; 
    }
    
    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", username=" + username + ", rol=" + rol + ", persona=" + persona + "}";
    }
}