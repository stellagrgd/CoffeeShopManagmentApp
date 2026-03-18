package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class ProductsPageController {

    @FXML private TableView<Product> tblProducts;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, String> colCategory;

    @FXML private TextField txtName, txtPrice, txtCategory;
    @FXML private Button btnAdd, btnUpdate, btnDelete, btnRefresh;

    private ObservableList<Product> productList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colPrice.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        colCategory.setCellValueFactory(data -> data.getValue().categoryProperty());

        loadProducts();

        btnAdd.setOnAction(e -> addProduct());
        btnUpdate.setOnAction(e -> updateProduct());
        btnDelete.setOnAction(e -> deleteProduct());
        btnRefresh.setOnAction(e -> loadProducts());

        
        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
    if (newV != null) {
        txtName.setText(newV.getName());
        txtPrice.setText(String.valueOf(newV.getPrice()));
        txtCategory.setText(newV.getCategory());
    }
});
    }

    private void loadProducts() {
        productList.clear();
        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products")) {   //!

            while (rs.next()) {
                productList.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("category")
                ));
            }
            tblProducts.setItems(productList);

        } catch (Exception e) {
            System.out.println(" Load error: " + e.getMessage());
        }
    }

    private void addProduct() {
    try {
        String name = txtName.getText();
        String category = txtCategory.getText();
        double price = Double.parseDouble(txtPrice.getText());

        if (name.isEmpty() || category.isEmpty()) {
            showAlert("Error", "Please fill all fields.");
            return;
        }

        try (Connection conn = Database.connect()) {


            String sql = "INSERT INTO products (name, price, category) VALUES (?, ?, ?)";  
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, category); 
            ps.executeUpdate();

            loadProducts();
            clearFields();

        }
    } catch (Exception e) {
        showAlert("Error", "Invalid price");
    }
}

    private void updateProduct() {
    Product selected = tblProducts.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("Error", "Select a product first.");
        return;
    }

    try {
        String name = txtName.getText();
        String category = txtCategory.getText();
        double price = Double.parseDouble(txtPrice.getText());

        if (name.isEmpty() || category.isEmpty()) {
            showAlert("Error", "Please fill all fields.");
            return;
        }

        try (Connection conn = Database.connect()) {

           

            String sql = "UPDATE products SET name=?, price=?, category=? WHERE product_id=?"; 
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, category);  //!
            ps.setInt(4, selected.getId());
            ps.executeUpdate();

            loadProducts();
            clearFields();
        }

    } catch (Exception e) {
        showAlert("Error", "Invalid price");
    }
}
    private void deleteProduct() {
    Product selected = tblProducts.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("Error", "Select a product to delete.");
        return;
    }

    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
            "Delete product \"" + selected.getName() + "\"?", 
            ButtonType.YES, ButtonType.NO);

    if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES)
        return;

    try (Connection conn = Database.connect()) {

        String sql = "DELETE FROM products WHERE product_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, selected.getId());
        ps.executeUpdate();

        loadProducts();
        clearFields();

    } catch (Exception e) {
        showAlert("Error", "Cannot delete product.");
    }
}
 

    private void clearFields() {
        txtName.clear();
        txtPrice.clear();
        txtCategory.clear();
    }

    private void showAlert(String error, String select_a_product_first) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
