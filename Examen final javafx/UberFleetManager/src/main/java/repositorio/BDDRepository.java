package repositorio;

import modelo.Conductor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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


    }
