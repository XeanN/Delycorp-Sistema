package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class Conexion {

    private static final String URL = 
        "jdbc:postgresql://db.chdhenqcayssfltytzbr.supabase.co:5432/postgres";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Delycorp123"; 

    public static Connection conectar() {
        try {
            Properties props = new Properties();
            props.setProperty("user", USER);
            props.setProperty("password", PASSWORD);
            props.setProperty("ssl", "true");
            props.setProperty("sslmode", "require");

            Connection con = DriverManager.getConnection(URL, props);
            System.out.println("Conectado a Supabase ✓");
            return con;
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return null;
        }
    }
}