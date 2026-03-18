package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.FileOutputStream;
import java.sql.*;
public class OrderDetailsPageController {

    @FXML private TableView<OrderItem> tblItems;
    @FXML private TableColumn<OrderItem, String> colProduct;
    @FXML private TableColumn<OrderItem, Integer> colQty;
    @FXML private TableColumn<OrderItem, Double> colPrice;

    @FXML private Label lblTotal;

    private ObservableList<OrderItem> items = FXCollections.observableArrayList();
    private double total = 0;

    public void initialize() {
        colProduct.setCellValueFactory(data -> data.getValue().product_nameProperty());
        colQty.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        colPrice.setCellValueFactory(data -> data.getValue().priceProperty().asObject());

    }

    public void loadOrderItems(int orderId) {
        total = 0;
        items.clear();

        try (Connection conn = Database.connect()) {

            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM get_order_details(?)");
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                double price = rs.getDouble("price");
                int qty = rs.getInt("quantity");

                items.add(new OrderItem(
                        rs.getString("product_name"),
                        qty,
                        price
                ));

                total += price * qty;
            }

            tblItems.setItems(items);
            lblTotal.setText(String.format("%.2f €", total));

        } catch (Exception e) {
            System.out.println("Load item details error: " + e);
        }
    }

    
}