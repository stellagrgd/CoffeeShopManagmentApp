package student.coffeeshopapp;

import javafx.beans.property.*;

public class OrderItem {

    private final StringProperty product_name;
    private final IntegerProperty quantity;
    private final DoubleProperty price;

    public OrderItem(String product_name, int quantity, double price) {
        this.product_name = new SimpleStringProperty(product_name);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(price);
    }

    // ---- Product Name ----
    public String getProduct_name() { return product_name.get(); }
    public StringProperty product_nameProperty() { return product_name; }

    // ---- Quantity ----
    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }

    // ---- Price ----
    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }
}