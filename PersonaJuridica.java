/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class PersonaJuridica extends Persona {
    private String razonSocial;
    private String ruc;

    public PersonaJuridica() {}

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }

    @Override
    public String toString() {
        return "PersonaJuridica{id=" + id + ", razonSocial=" + razonSocial + ", ruc=" + ruc + ", direccion=" + direccion + "}";
    }
}