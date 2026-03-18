package student.coffeeshopapp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainPageController {

    @FXML private Button btnProducts;
    @FXML private Button btnOrders;
    @FXML private Button btnUsers;
    @FXML private Button btnLogs;
    @FXML private Button btnMyOrders;
    @FXML private Button btnLogout;

    @FXML private Label lblLoggedUser;

    public void initialize() {

        lblLoggedUser.setText(Session.getUsername() + " is now logged in");

        btnProducts.setOnAction(e -> openWindow("ProductsPage.fxml", "Products"));
        btnOrders.setOnAction(e -> openWindow("OrdersPage.fxml", "Orders"));
        btnUsers.setOnAction(e -> openWindow("UsersPage.fxml", "Users"));
        btnLogs.setOnAction(e -> openWindow("LogViewerPage.fxml", "Log File"));
        btnMyOrders.setOnAction(e -> openWindow("MyOrdersPage.fxml", "My Orders"));
        btnLogout.setOnAction(e -> logout());
    }

    private void openWindow(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root, 1200, 700));
            stage.show();
        } catch (Exception ex) {
            System.out.println("LOAD WINDOW ERROR: " + ex.getMessage());
        }
    }

    private void logout() {

    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Confirm Logout");
    alert.setHeaderText("Are you sure you want to logout?");
    alert.setContentText("You will be returned to the login screen.");

    if (alert.showAndWait().get() == ButtonType.OK) {

        try {
            // Clear session
            Session.setUser(-1, null);

            // Close main window
            Stage stage = (Stage) btnLogout.getScene().getWindow();
            stage.close();

            // Load login page
            Parent root = FXMLLoader.load(getClass().getResource("LoginPage.fxml"));
            Stage loginStage = new Stage();
            loginStage.setTitle("Login");
            loginStage.setScene(new Scene(root, 600, 400));
            loginStage.show();

        } catch (Exception e) {
            System.out.println("LOGOUT ERROR: " + e.getMessage());
        }
    }
}
}