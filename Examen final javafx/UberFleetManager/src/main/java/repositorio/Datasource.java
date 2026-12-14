package repositorio;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Datasource {
    private Connection connection;

    public Datasource() {
        try {
            String url = "jdbc:mysql://:3306/base_datos_examen";
            String user  = "root";
            String password = "";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Conectado correctamente a MySQL");
        }catch(SQLException ex){
            System.out.println("ERROR EN" + ex.getMessage());
        }
    }
    public Connection getConnection() {
        return connection;
    }
}