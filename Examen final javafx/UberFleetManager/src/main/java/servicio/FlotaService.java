package servicio;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import modelo.*;
import repositorio.BDDRepository;

import java.sql.SQLException;
import java.util.List;

public class FlotaService {
    private static final int MAX_VIAJES_POR_CONDUCTOR = 3;
    private static final int MAX_AUTOS_ACTIVAS = 5;
    private static final int MAX_VANS_ACTIVAS = 3;

    private final ObservableList<Viaje> listaViajes = FXCollections.observableArrayList();
    private final ObservableList<Conductor> listaConductores = FXCollections.observableArrayList();
    private final BDDRepository repo = new BDDRepository();

    public FlotaService() {
        cargarConductoresDesdeBD();
        cargarViajesDesdeBD();
    }

    public void cargarConductoresDesdeBD() {
        try {
            listaConductores.clear();
            List<Conductor> conductoresBD = repo.findAllConductores();
            listaConductores.addAll(conductoresBD);
        } catch (SQLException e) {
            System.out.println("Error al cargar conductores desde la base de datos: " + e.getMessage());
        }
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
                throw new Exception("Rechazado: Ya existe un viaje con el código " + nuevoViaje.getCodigoViaje());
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

        if (nuevoViaje instanceof Auto && activosDelMismoTipo >= MAX_AUTOS_ACTIVAS) {
            throw new Exception("Rechazado (R3): Capacidad máxima de " + MAX_AUTOS_ACTIVAS + " Autos activos alcanzada.");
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

    public static String formatearRut(String rutSinPuntos) throws Exception {
        if (rutSinPuntos == null || !rutSinPuntos.trim().matches("^[0-9]{7,8}-[0-9kK]$")) {
            throw new Exception("El RUT debe ingresarse sin puntos y con guion (Ej: 12345678-9).");
        }
        String[] partes = rutSinPuntos.trim().toUpperCase().split("-");
        String cuerpo = partes[0];
        char dvIngresado = partes[1].charAt(0);

        if (!esRutValidoModulo11(cuerpo, dvIngresado)) {
            throw new Exception("El RUT ingresado no es válido (dígito verificador incorrecto según Módulo 11).");
        }

        StringBuilder sb = new StringBuilder();
        int contador = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            sb.append(cuerpo.charAt(i));
            contador++;
            if (contador == 3 && i != 0) {
                sb.append('.');
                contador = 0;
            }
        }
        return sb.reverse().toString() + "-" + dvIngresado;
    }

    private static boolean esRutValidoModulo11(String cuerpo, char dvIngresado) {
        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);

        return dvIngresado == dvCalculado;
    }

    public void registrarConductor(String rutRaw, String nombre, String telefono, String licencia, double calificacion) throws Exception {
        String rutFormateado = formatearRut(rutRaw);
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El nombre del conductor es obligatorio.");
        }
        for (Conductor c : listaConductores) {
            if (c.getRut().equalsIgnoreCase(rutFormateado)) {
                throw new Exception("Ya existe un conductor registrado con el RUT " + rutFormateado);
            }
        }
        Conductor nuevo = new Conductor(rutFormateado, nombre.trim(), telefono.trim(), licencia.trim(), calificacion);
        boolean guardado = repo.addConductor(nuevo);
        if (!guardado) {
            throw new Exception("No se pudo guardar el conductor en la base de datos.");
        }
        listaConductores.add(nuevo);
    }

    public void actualizarConductor(Conductor original, String rutRaw, String nombre, String telefono, String licencia, double calificacion) throws Exception {
        String rutFormateado = formatearRut(rutRaw);
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El nombre del conductor es obligatorio.");
        }
        for (Conductor c : listaConductores) {
            if (c != original && c.getRut().equalsIgnoreCase(rutFormateado)) {
                throw new Exception("Ya existe otro conductor con el RUT " + rutFormateado);
            }
        }
        Conductor actualizado = new Conductor(rutFormateado, nombre.trim(), telefono.trim(), licencia.trim(), calificacion);
        actualizado.getViajesRealizados().addAll(original.getViajesRealizados());
        int idx = listaConductores.indexOf(original);
        if (idx >= 0) {
            listaConductores.set(idx, actualizado);
        }
    }

    public void eliminarConductor(Conductor conductor) throws Exception {
        boolean tieneViajesEnLista = listaViajes.stream()
                .anyMatch(v -> v.getConductor().getRut().equalsIgnoreCase(conductor.getRut()));
        if (tieneViajesEnLista) {
            throw new Exception("No se puede eliminar: el conductor tiene viajes registrados en el sistema.");
        }
        boolean eliminado = repo.deleteConductor(conductor.getRut());
        if (!eliminado) {
            throw new Exception("No se pudo eliminar el conductor de la base de datos.");
        }
        listaConductores.remove(conductor);
    }
}