package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class AddOrderPageController {

    @FXML private ComboBox<String> cmbUsers;
    @FXML private TableView<Product> tblProducts;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colQuantity;

    @FXML private Label lblTotal;
    @FXML private Button btnConfirm;

    private final ObservableList<Product> productsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {


        loadUsers();
        loadProducts();

        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colPrice.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        colQuantity.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());

        setupQuantityEditing();

        tblProducts.setItems(productsList);

        calculateTotal();

        tblProducts.setOnMouseClicked(e -> calculateTotal());
        btnConfirm.setOnAction(e -> confirmOrder());
    }

    private void loadUsers() {
        try (Connection conn = Database.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT username FROM users")) {


            while (rs.next()) cmbUsers.getItems().add(rs.getString("username"));


        } catch (Exception e) {
        }
    }

    private void loadProducts() {
        try (Connection c = Database.connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT product_id, name, price FROM products")) {


            while (rs.next()) {
                productsList.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        ""
                ));
            }


        } catch (Exception e) {
        }
    }

    private void setupQuantityEditing() {
        colQuantity.setCellFactory(col -> new TableCell<>() {

            private final Spinner<Integer> spinner = new Spinner<>(0, 50, 0);

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }

                Product p = getTableView().getItems().get(getIndex());

                spinner.getValueFactory().setValue(p.getQuantity());

                spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                    p.setQuantity(newVal);
                    calculateTotal();
                });

                setGraphic(spinner);
            }
        });
    }

    private void calculateTotal() {
        double total = productsList.stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity())
                .sum();

        lblTotal.setText(String.format("%.2f €", total));
    }

    private void confirmOrder() {
        try {
            String username = cmbUsers.getValue();

            if (username == null) {
                showAlert("Please select a user!");
                return;
            }


            Map<Integer, Integer> items = new HashMap<>();

            for (Product p : productsList) {
                if (p.getQuantity() > 0) {
                    items.put(p.getId(), p.getQuantity());
                }
            }

            if (items.isEmpty()) {
                showAlert("Select at least 1 product!");
                return;
            }

            try (Connection conn = Database.connect()) {

                PreparedStatement psU = conn.prepareStatement(
                        "SELECT user_id FROM users WHERE username=?");
                psU.setString(1, username);
                ResultSet rs = psU.executeQuery();
                rs.next();
                int userId = rs.getInt(1);

                double total = productsList.stream()
                        .mapToDouble(p -> p.getPrice() * p.getQuantity())
                        .sum();

                PreparedStatement psO = conn.prepareStatement(
                        "INSERT INTO orders (user_id, order_date, total_amount) VALUES (?, CURRENT_TIMESTAMP, ?) RETURNING order_id");

                psO.setInt(1, userId);
                psO.setDouble(2, total);

                ResultSet rsOrd = psO.executeQuery();
                rsOrd.next();
                int orderId = rsOrd.getInt(1);

                PreparedStatement psItem = conn.prepareStatement(
                        "INSERT INTO order_items (order_id, product_id, quantity) VALUES (?, ?, ?)");

                for (var entry : items.entrySet()) {
                    psItem.setInt(1, orderId);
                    psItem.setInt(2, entry.getKey());
                    psItem.setInt(3, entry.getValue());
                    psItem.executeUpdate();
                }

            }


            ((Stage) btnConfirm.getScene().getWindow()).close();

        } catch (Exception e) {
            showAlert("Error: " + e);
        }
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}