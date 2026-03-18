package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MyOrdersPageController {

    @FXML private TableView<Order> tblOrders;
    @FXML private TableColumn<Order, Integer> colId;
    @FXML private TableColumn<Order, String> colUsername;
    @FXML private TableColumn<Order, String> colDate;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private TableColumn<Order, Void> colActions;

    private ObservableList<Order> orderList= FXCollections.observableArrayList();

   @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> data.getValue().order_idProperty().asObject());
        colDate.setCellValueFactory(data -> data.getValue().order_dateProperty());
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colTotal.setCellValueFactory(data -> data.getValue().totalProperty().asObject());

        loadOrders();
        addViewDetailsButton();
    }

    private void loadOrders() {
        try (Connection conn = Database.connect()) {


            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM get_orders() where username =?");
            stmt.setString(1, Session.getUsername());
            ResultSet rs = stmt.executeQuery();
            orderList.clear();

            while (rs.next()) {
                orderList.add(new Order(
                    rs.getInt("order_id"),
                    rs.getString("username"),
                    rs.getString("order_date"),
                    rs.getDouble("total_amount")
                ));
            }

            tblOrders.setItems(orderList);

        } catch (Exception e) {
            System.out.println("Load orders error: " + e);
        }
    }
    private void addViewDetailsButton() {
        colActions.setCellFactory(col -> new TableCell<>() {

            private final Button btn = new Button("View Details");

            {
                btn.setStyle("-fx-background-color: #0a74da; -fx-text-fill: white; -fx-background-radius: 6;");
                btn.setOnAction(e -> openDetails());
            }

            private void openDetails() {
                Order order = getTableView().getItems().get(getIndex());

                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("OrderDetailsPage.fxml"));
                    Parent root = loader.load();

                    OrderDetailsPageController controller = loader.getController();
                    controller.loadOrderItems(order.getOrderId());

                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Order #" + order.getOrderId());
                    stage.show();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }
}