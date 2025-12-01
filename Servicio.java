/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public abstract class Servicio {
    protected int id;
    protected String tipoServicio;// ALMACENAMIENTO | DISTRIBUCION | TRANSPORTE
    protected String modalidad;// Terrestre | Aéreo | Fluvial | etc.
    protected double tarifa;
    protected String fecha;  // Fecha del servicio
    protected String hora;   // Hora del servicio

    public Servicio(String tipoServicio, String modalidad, double tarifa, String fecha, String hora) {
        this.tipoServicio = tipoServicio;
        this.modalidad = modalidad;
        this.tarifa = tarifa;
        this.fecha = fecha;
        this.hora = hora;
    }

    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id;
    }

    public String getTipoServicio() { 
        return tipoServicio;
    }
    
    public void setTipoServicio(String tipoServicio) { 
        this.tipoServicio = tipoServicio; 
    }

    public String getModalidad() {
        return modalidad; 
    }
    
    public void setModalidad(String modalidad) {
        this.modalidad = modalidad; 
    }

    public double getTarifa() { 
        return tarifa;
    }
    
    public void setTarifa(double tarifa) { 
        this.tarifa = tarifa; 
    }

    public String getFecha() {
        return fecha; 
    }
    
    public void setFecha(String fecha) { 
        this.fecha = fecha; 
    }

    public String getHora() {
        return hora;
    }
    
    public void setHora(String hora) { 
        this.hora = hora; 
    }

    @Override
    public String toString() {
        return "Servicio{id=" + id + ", tipoServicio=" + tipoServicio + ", modalidad=" + modalidad + 
               ", tarifa=" + tarifa + ", fecha=" + fecha + ", hora=" + hora + "}";
    }
}