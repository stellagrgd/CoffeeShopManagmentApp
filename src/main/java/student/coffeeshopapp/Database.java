package student.coffeeshopapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javafx.scene.control.Alert;

public class Database {

    private static final String url = "jdbc:postgresql://dblabs.iee.ihu.gr:5432/stylgeor4";
    private static final String username = "stylgeor4";
    private static final String passwd = "stella2003";

    public static Connection connect() throws SQLException {
        try {
            return DriverManager.getConnection(url, username, passwd);
        } catch (SQLException ex) {
            //ENHMERWSH TOY XRHSTH ME ALERT OTI KATI DEN PHGE KALA
            Alert alert = new Alert (Alert.AlertType.ERROR);
            alert.setTitle("Problem on Connection");
            alert.setHeaderText(null);
            alert.setContentText("Περιγραφη του προβλήματος :" + ex.getMessage() + "SQL State : " + ex.getSQLState());
            alert.showAndWait();
            
        }    
        return null;
        
    }
}