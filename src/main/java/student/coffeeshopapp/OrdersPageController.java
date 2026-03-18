package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class OrdersPageController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, Integer> colOrderId;
    @FXML private TableColumn<Order, String> colUser;
    @FXML private TableColumn<Order, String> colDate;
    @FXML private TableColumn<Order, Double> colTotal;

    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;

    ObservableList<Order> ordersList = FXCollections.observableArrayList();

    public void initialize() {
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("order_id"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("order_date"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        loadOrders();

        btnDelete.setOnAction(e -> deleteOrder());
        btnRefresh.setOnAction(e -> loadOrders());
    }

    public void loadOrders() {
        ordersList.clear();
        try (Connection conn = Database.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT o.order_id, u.username, o.order_date, o.total_amount " +
                             "FROM orders o JOIN users u ON o.user_id = u.user_id")) {

            while (rs.next()) {
                ordersList.add(new Order(
                        rs.getInt("order_id"),
                        rs.getString("username"),
                        rs.getString("order_date"),
                        rs.getDouble("total_amount")
                ));
            }
            ordersTable.setItems(ordersList);

        } catch (Exception e) {
            System.out.println("Order load error: " + e.getMessage());
        }
    }

    @FXML
    private void openAddOrderWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddOrderPage.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Create Order");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            loadOrders();

        } catch (Exception e) {
            System.out.println("Popup error: " + e.getMessage());
        }
    }

    @FXML
    private void deleteOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select an order to delete.");
            return;
        }

        try (Connection conn = Database.connect()) {

            PreparedStatement psItems = conn.prepareStatement(
                    "DELETE FROM order_items WHERE order_id = ?");
            psItems.setInt(1, selected.getOrder_id());
            psItems.executeUpdate();

            PreparedStatement psOrder = conn.prepareStatement(
                    "DELETE FROM orders WHERE order_id = ?");
            psOrder.setInt(1, selected.getOrder_id());
            psOrder.executeUpdate();

            showAlert("Order deleted successfully!");
            loadOrders();

        } catch (Exception e) {
            showAlert("Delete error: " + e.getMessage());
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}