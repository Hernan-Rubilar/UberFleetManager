package modelo;

import java.util.ArrayList;
import java.util.List;

public class Conductor {
    private String rut;
    private String nombre;
    private String telefono;
    private String licenciaConducir;
    private double calificacionPromedio;
    private List<Viaje> viajesRealizados;

    public Conductor(String rut, String nombre, String telefono, String licenciaConducir, double calificacionPromedio) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
        this.licenciaConducir = licenciaConducir;
        this.calificacionPromedio = calificacionPromedio;
        this.viajesRealizados = new ArrayList<>();
    }

    public void agregarViaje(Viaje viaje) {
        this.viajesRealizados.add(viaje);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getLicenciaConducir() { return licenciaConducir; }
    public double getCalificacionPromedio() { return calificacionPromedio; }
    public List<Viaje> getViajesRealizados() { return viajesRealizados; }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}