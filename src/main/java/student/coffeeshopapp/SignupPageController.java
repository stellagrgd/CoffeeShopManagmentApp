package student.coffeeshopapp;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.sql.*;

public class SignupPageController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnCreate;

    @FXML
    public void initialize() {
        btnCreate.setOnAction(e -> createAccount());
    }

    private void createAccount() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please fill all fields.");
            return;
        }

        try (Connection conn = Database.connect()) {


            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password) VALUES (?, ?) RETURNING user_id"
            );

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            rs.next();
            int userId = rs.getInt("user_id");
            // kane automata login ton user
            Session.setUser(userId, username);


                PreparedStatement ps1 = conn.prepareStatement(
                    "select write_log(?, 'LOGIN', 'User logged in');"
                );
                ps1.setString(1, username);
                ps1.execute();


            openMainMenu();
            ((Stage) btnCreate.getScene().getWindow()).close();

        } catch (Exception e) {
            showAlert("Error: " + e.getMessage());
        }
    }

    private void openMainMenu() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("MainPage.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Coffee Shop App");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert("Error opening main menu: " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}