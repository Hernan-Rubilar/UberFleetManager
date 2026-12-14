package servicio;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import modelo.*;
import repositorio.BDDRepository;

import java.sql.SQLException;
import java.util.List;

public class FlotaService {
    private static final int MAX_VIAJES_POR_CONDUCTOR = 3;
    private static final int MAX_AUTOS_ACTIVOS = 10;
    private static final int MAX_VANS_ACTIVAS = 5;

    private final ObservableList<Viaje> listaViajes = FXCollections.observableArrayList();
    private final ObservableList<Conductor> listaConductores = FXCollections.observableArrayList();
    private final BDDRepository repo = new BDDRepository();

    public FlotaService() {
        listaConductores.add(new Conductor("18.456.123-4", "Carlos Muñoz", "+56911112222", "Clase A2", 4.9));
        listaConductores.add(new Conductor("19.789.456-K", "Valentina Rojas", "+56933334444", "Clase B", 4.8));
        cargarViajesDesdeBD();
    }
    public void cargarViajesDesdeBD() {
        try {
            listaViajes.clear();
            List<Viaje> viajesBD = repo.findAllViajes();
            listaViajes.addAll(viajesBD);
        } catch (SQLException e) {
            System.out.println("Error al cargar viajes desde la base de datos: " + e.getMessage());
        }
    }
    public void registrarViaje(Viaje nuevoViaje) throws Exception {
        for (Viaje v : listaViajes) {
            if (v.getCodigoViaje().equalsIgnoreCase(nuevoViaje.getCodigoViaje())) {
                throw new Exception("Ya existe un viaje registrado con el código " + nuevoViaje.getCodigoViaje());
            }
        }

        Conductor cond = nuevoViaje.getConductor();
        if (cond.getViajesRealizados().size() >= MAX_VIAJES_POR_CONDUCTOR) {
            throw new Exception("Rechazado (R2): El conductor " + cond.getNombre() +
                    " alcanzó el máximo de " + MAX_VIAJES_POR_CONDUCTOR + " viajes.");
        }

        EstadoViaje ultimoEstado = EstadoViaje.getUltimoEstado();
        long activosDelMismoTipo = listaViajes.stream()
                .filter(v -> v.getClass().equals(nuevoViaje.getClass()))
                .filter(v -> v.getEstado() != ultimoEstado)
                .count();

        if (nuevoViaje instanceof Auto && activosDelMismoTipo >= MAX_AUTOS_ACTIVOS) {
            throw new Exception("Rechazado (R3): Capacidad máxima de " + MAX_AUTOS_ACTIVOS + " Autos activos alcanzada.");
        }
        if (nuevoViaje instanceof Van && activosDelMismoTipo >= MAX_VANS_ACTIVAS) {
            throw new Exception("Rechazado (R3): Capacidad máxima de " + MAX_VANS_ACTIVAS + " Vans activas alcanzada.");
        }
        boolean guardado = repo.addViaje(nuevoViaje);
        if (!guardado) {
            throw new Exception("No se pudo guardar el viaje en la base de datos.");
        }
        listaViajes.add(nuevoViaje);
        cond.agregarViaje(nuevoViaje);
    }
    public boolean eliminarViaje(String codigoViaje) throws SQLException {
        boolean eliminado = repo.deleteByCodigo(codigoViaje);
        if (eliminado) {
            listaViajes.removeIf(v -> v.getCodigoViaje().equalsIgnoreCase(codigoViaje));
        }
        return eliminado;
    }
    public boolean actualizarViaje(Viaje viajeActualizado) throws SQLException {
        boolean actualizado = repo.update(viajeActualizado);
        if (actualizado) {
            cargarViajesDesdeBD();
        }
        return actualizado;
    }
    public ObservableList<Viaje> getListaViajes() { return listaViajes; }
    public ObservableList<Conductor> getListaConductores() { return listaConductores; }
}