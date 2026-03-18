package student.coffeeshopapp;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddUserPageController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    //@FXML private ComboBox<String> cmbRole;
    @FXML private Button btnCreate;

    @FXML
    public void initialize() {
        //cmbRole.getItems().addAll("admin", "employee");
        //cmbRole.setPromptText("Role");

        btnCreate.setOnAction(e -> createUser());
    }

    private void createUser() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();
        //String role = cmbRole.getValue();

        if (username.isEmpty() || password.isEmpty() ) {
            showAlert("Please fill all fields.");
            return;
        }

        try (Connection conn = Database.connect()) {

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (username, password) VALUES (?, ?)");

            ps.setString(1, username);
            ps.setString(2, password);
            //ps.setString(3, role);
            ps.executeUpdate();

            
            showAlert("User created successfully!");

            ((Stage) btnCreate.getScene().getWindow()).close();

        } catch (Exception e) {

            showAlert("Error: " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}