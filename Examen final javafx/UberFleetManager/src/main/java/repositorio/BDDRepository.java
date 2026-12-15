package repositorio;

import modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BDDRepository {
    private Datasource ds = new Datasource();
    private Connection con = ds.getConnection();

    public BDDRepository() {

    }

    public List<Conductor> findAllConductores() throws SQLException {
        List<Conductor> lista = new ArrayList<>();

        String query = "select rut, nombre, telefono, licencia_conducir, calificacion_promedio\n" +
                        "from conductor\n" +
                        "order by nombre";
        PreparedStatement st = con.prepareStatement(query);
        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            Conductor conductor = new Conductor(
                    rs.getString("rut"),
                    rs.getString("nombre"),
                    rs.getString("telefono"),
                    rs.getString("licencia_conducir"),
                    rs.getDouble("calificacion_promedio"));
            lista.add(conductor);
        }
        return lista;
    }
    public boolean addConductor(Conductor nuevo) throws SQLException {
        String query = "insert into conductor (rut, nombre, telefono, licencia_conducir, calificacion_promedio)\n" +
                "values(?,?,?,?,?)";
        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, nuevo.getRut());
        st.setString(2, nuevo.getNombre());
        st.setString(3, nuevo.getTelefono());
        st.setString(4, nuevo.getLicenciaConducir());
        st.setDouble(5, nuevo.getCalificacionPromedio());
        int row = st.executeUpdate();
        return row > 0;
    }
    public boolean deleteConductor(String rut) throws SQLException {
        String query = "delete from conductor where rut=?";
        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, rut);
        int row = st.executeUpdate();
        return row > 0;
    }
    public boolean addViaje(Viaje nuevo) throws SQLException {
        String query = "insert into viaje (codigo_viaje, tipo, distancia_km, capacidad_pasajeros, tarifa_base_km, estado, rut_conductor, aire_acondicionado, cantidad_maletas, portaequipaje, silla_infantil, incluye_casco_extra, cilindrada)\n" +
                "values(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, nuevo.getCodigoViaje());
        st.setString(2, nuevo.getTipoVehiculo());
        st.setDouble(3, nuevo.getDistanciaKm());
        st.setInt(4, nuevo.getCapacidadPasajeros());
        st.setDouble(5, nuevo.getTarifaBaseKm());
        st.setString(6, nuevo.getEstado().name());
        st.setString(7, nuevo.getConductor().getRut());

        st.setNull(8, Types.VARCHAR);
        st.setNull(9, Types.INTEGER);
        st.setNull(10, Types.VARCHAR);
        st.setNull(11, Types.INTEGER);
        st.setNull(12, Types.BOOLEAN);
        st.setNull(13, Types.INTEGER);

        if (nuevo.getTipoVehiculo().equalsIgnoreCase("Auto")) {
            Auto auto = (Auto) nuevo;
            st.setString(8, auto.getAireAcondicionado());
            st.setInt(9, auto.getCantidadMaletas());
        } else if (nuevo.getTipoVehiculo().equalsIgnoreCase("Van")) {
            Van van = (Van) nuevo;
            st.setString(10, van.getPortaequipaje());
            st.setInt(11, van.getSillaInfantil());
        } else if (nuevo.getTipoVehiculo().startsWith("Moto")) {
            Moto moto=(Moto) nuevo;
            st.setBoolean(12, moto.isIncluyeCascoExtra());
            st.setInt(13, moto.getCilindrada());

        }

        int row = st.executeUpdate();
        return row > 0;
    }
    public boolean deleteByCodigo(String codigoViaje) throws SQLException {
        String query = "delete from viaje where codigo_viaje=?";

        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, codigoViaje);
        int row = st.executeUpdate();

        return row > 0;
    }
    public Viaje findByCodigo(String codigoViaje) throws SQLException {
        Viaje buscado = null;

        String query = "select *\n" +
                "from viaje\n" +
                "left join conductor\n" +
                "on viaje.rut_conductor=conductor.rut\n" +
                "where viaje.codigo_viaje=?";

        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, codigoViaje);
        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            Conductor conductor = new Conductor(
                    rs.getString("rut"),
                    rs.getString("nombre"),
                    rs.getString("telefono"),
                    rs.getString("licencia_conducir"),
                    rs.getDouble("calificacion_promedio"));

            String codigo = rs.getString("codigo_viaje");
            double distancia = rs.getDouble("distancia_km");
            int pasajeros = rs.getInt("capacidad_pasajeros");
            double tarifa = rs.getDouble("tarifa_base_km");
            String tipo = rs.getString("tipo");

            if (tipo.equalsIgnoreCase("Auto")) {
                buscado = new Auto(
                        codigo, distancia, pasajeros, tarifa, conductor, rs.getString("aire_acondicionado"), rs.getInt("cantidad_maletas"));
            } else if (tipo.equalsIgnoreCase("Van")) {
                buscado = new Van(
                        codigo, distancia, pasajeros, tarifa, conductor, rs.getString("portaequipaje"), rs.getInt("silla_infantil"));
            } else if(tipo.equalsIgnoreCase("Moto")) {
                buscado = new Moto(
                        codigo,distancia,tarifa,conductor, rs.getBoolean("incluye_Casco_Extra"), rs.getInt("cilindrada"));
            }
            if (buscado != null) {
                buscado.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
                conductor.agregarViaje(buscado);
            }
        }
        return buscado;
    }
    public boolean update(Viaje nuevo) throws SQLException {
        Viaje buscado = findByCodigo(nuevo.getCodigoViaje());

        if (buscado != null) {
            String query = "update viaje\n" +
                    "set tipo=?,distancia_km=?,capacidad_pasajeros=?,tarifa_base_km=?,estado=?,rut_conductor=?,aire_acondicionado=?,cantidad_maletas=?,portaequipaje=?,silla_infantil=?,incluye_casco_extra=?,cilindrada=?\n" +
                    "where codigo_viaje=?";
            PreparedStatement st = con.prepareStatement(query);
            st.setString(1, nuevo.getTipoVehiculo());
            st.setDouble(2, nuevo.getDistanciaKm());
            st.setInt(3, nuevo.getCapacidadPasajeros());
            st.setDouble(4, nuevo.getTarifaBaseKm());
            st.setString(5, nuevo.getEstado().name());
            st.setString(6, nuevo.getConductor().getRut());

            st.setNull(7, Types.VARCHAR);
            st.setNull(8, Types.INTEGER);
            st.setNull(9, Types.VARCHAR);
            st.setNull(10, Types.INTEGER);

            st.setNull(11, Types.BOOLEAN);
            st.setNull(12, Types.INTEGER);
            st.setString(13, nuevo.getCodigoViaje());

            if ("Auto".equalsIgnoreCase(nuevo.getTipoVehiculo())) {
                Auto auto = (Auto) nuevo;
                st.setString(7, auto.getAireAcondicionado());
                st.setInt(8, auto.getCantidadMaletas());
            } else if ("Van".equalsIgnoreCase(nuevo.getTipoVehiculo())) {
                Van van = (Van) nuevo;
                st.setString(9, van.getPortaequipaje());
                st.setInt(10, van.getSillaInfantil());
            } else if (nuevo.getTipoVehiculo().startsWith("Moto")) {
                Moto moto = (Moto) nuevo;
                st.setBoolean(11, moto.isIncluyeCascoExtra());
                st.setInt(12, moto.getCilindrada());
            }

            int row = st.executeUpdate();
            return row > 0;
        } else {
            return false;
        }
    }
    public List<Viaje> findAllViajes() throws SQLException {
        List<Viaje> lista = new ArrayList<>();

        String query = "select *\n" +
                "from viaje\n" +
                "left join conductor\n" +
                "on viaje.rut_conductor=conductor.rut\n" +
                "order by viaje.codigo_viaje";

        PreparedStatement st = con.prepareStatement(query);
        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            Conductor conductor = new Conductor(
                    rs.getString("rut"),
                    rs.getString("nombre"),
                    rs.getString("telefono"),
                    rs.getString("licencia_conducir"),
                    rs.getDouble("calificacion_promedio"));

            String codigo = rs.getString("codigo_viaje");
            double distancia = rs.getDouble("distancia_km");
            int pasajeros = rs.getInt("capacidad_pasajeros");
            double tarifa = rs.getDouble("tarifa_base_km");
            String tipo = rs.getString("tipo");

            Viaje viaje = null;

            if ("Auto".equalsIgnoreCase(tipo)) {
                viaje = new Auto(
                        codigo, distancia, pasajeros, tarifa, conductor,
                        rs.getString("aire_acondicionado"), rs.getInt("cantidad_maletas"));
            } else if ("Van".equalsIgnoreCase(tipo)) {
                viaje = new Van(
                        codigo, distancia, pasajeros, tarifa, conductor,
                        rs.getString("portaequipaje"), rs.getInt("silla_infantil"));
            } else if ("Moto".equalsIgnoreCase(tipo)) {
                viaje = new Moto(
                        codigo, distancia, tarifa, conductor,
                        rs.getBoolean("incluye_casco_extra"), rs.getInt("cilindrada"));
            }
            if (viaje != null) {
                viaje.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
                conductor.agregarViaje(viaje);
                lista.add(viaje);
            }
        }
        return lista;
    }
}
