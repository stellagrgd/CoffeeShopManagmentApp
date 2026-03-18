package student.coffeeshopapp;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.sql.*;

public class LoginPageController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Button btnSignup;

    @FXML
    public void initialize() {
        btnLogin.setOnAction(e -> tryLogin());
        btnSignup.setOnAction(e -> openSignupPage());
    }

    private void tryLogin() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please fill all fields.");
            return;
        }

        try (Connection conn = Database.connect()) {

            PreparedStatement stmt = conn.prepareStatement(
                "SELECT * FROM login_user(?, ?)"
            );
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");

                // apothhkeuse ton user me session
                Session.setUser(userId, username);
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT write_log(?, 'LOGIN', 'User logged in');"
                );
                ps.setString(1, username);
                ps.execute();

                openMainMenu();
                ((Stage) btnLogin.getScene().getWindow()).close();
            } else {
                showAlert("Wrong username or password.");
            }

        } catch (Exception e) {
            showAlert("Error: " + e.getMessage());
        }
    }

    private void openSignupPage() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("SignupPage.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Sign Up");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert("Error opening signup: " + e.getMessage());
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