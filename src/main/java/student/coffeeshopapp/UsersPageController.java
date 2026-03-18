package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.*;

public class UsersPageController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colPassword;
   // @FXML private TableColumn<User, String> colRole;

    @FXML private Button btnAdd;
    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;

    ObservableList<User> usersList = FXCollections.observableArrayList();

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("user_id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colPassword.setCellValueFactory(new PropertyValueFactory<>("password"));
      //  colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        loadUsers();

        btnAdd.setOnAction(e -> openAddUserWindow());
        btnDelete.setOnAction(e -> deleteUser());
        btnRefresh.setOnAction(e -> loadUsers());
    }

    public void loadUsers() {
        usersList.clear();
        try (Connection conn = Database.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT user_id, username, password FROM users")) {

            while (rs.next()) {
                usersList.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password")
                 //       rs.getString("role")
                ));
            }
            usersTable.setItems(usersList);

        } catch (Exception e) {
            System.out.println("User load error: " + e.getMessage());
        }
    }

    private void openAddUserWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddUserPage.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add User");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadUsers();
        } catch (Exception e) {
            System.out.println("Add user popup error: " + e.getMessage());
        }
    }

    private void deleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select a user to delete.");
            return;
        }

        try (Connection conn = Database.connect()) {

            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM users WHERE user_id = ?");
            ps.setInt(1, selected.getUser_id());
            ps.executeUpdate();

            showAlert("User deleted successfully!");

            loadUsers();

        } catch (Exception e) {
            showAlert("Delete error: " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}