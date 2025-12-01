/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Transporte extends Servicio {
    public Transporte(String modalidad, double tarifa, String fecha, String hora) {
        super("TRANSPORTE", modalidad, tarifa, fecha, hora);
    }
}