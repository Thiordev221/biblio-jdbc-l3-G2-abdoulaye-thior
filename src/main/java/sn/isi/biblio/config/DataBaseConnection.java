package sn.isi.biblio.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DataBaseConnection {

    private static final String CONFIG_FILE = "/db.properties";

    private static final Properties PROPERTIES = loadProperties();

    private static Connection connection;

    private DataBaseConnection() {
        // Empêche l'instanciation de cette classe utilitaire.
    }

    private static Properties loadProperties() {

        Properties properties = new Properties();

        try (InputStream input = DataBaseConnection.class
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new RuntimeException("Fichier db.properties introuvable");
            }

            properties.load(input);

        } catch (IOException e) {
            throw new RuntimeException("Erreur de lecture du fichier de configuration", e);
        }

        return properties;
    }

    public static Connection getConnection() throws SQLException {

        String url = PROPERTIES.getProperty("db.url");
        String user = PROPERTIES.getProperty("db.user");
        String password = PROPERTIES.getProperty("db.password");

        try {
            Class.forName("org.postgresql.Driver");
            connection =  DriverManager.getConnection(url, user, password);
        }catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la connexion à la base de données", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver PostgreSQL non trouvé", e);
        }
        return connection;
    }

}
