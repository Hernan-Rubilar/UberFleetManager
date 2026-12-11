package Repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Datasource {
    private Connection connection;

    public Datasource() {
        try {
            String url = "jdbc:mysql://:3306/base_datosjdbc:mysql://:3306/base_datos_examen_examen";
            String user  = "root";
            String password = "";
            connection = DriverManager.getConnection(url, user, password);
        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }
    public Connection getConnection() {
        return connection;
    }
}