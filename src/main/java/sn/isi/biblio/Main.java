package sn.isi.biblio;

import sn.isi.biblio.config.DataBaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() throws SQLException {
        Connection connection = DataBaseConnection.getConnection();
        if (connection.isValid(0)){
            System.out.println("Connection to the database is valid");
        }
    }
}
