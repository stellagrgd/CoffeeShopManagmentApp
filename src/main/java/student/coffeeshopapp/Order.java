package student.coffeeshopapp;

import javafx.beans.property.*;

public class Order {

    private final IntegerProperty order_id;
    private final StringProperty username;
    private final StringProperty order_date;
    private final DoubleProperty total;

    public Order(int order_id, String username, String order_date, double total) {
        this.order_id = new SimpleIntegerProperty(order_id);
        this.username = new SimpleStringProperty(username);
        this.order_date = new SimpleStringProperty(order_date);
        this.total = new SimpleDoubleProperty(total);
    }

    public int getOrder_id() { return order_id.get(); }
    public IntegerProperty order_idProperty() { return order_id; }

    public int getOrderId() { return getOrder_id(); }

    public String getUsername() { return username.get(); }
    public StringProperty usernameProperty() { return username; }

    public String getOrder_date() { return order_date.get(); }
    public StringProperty order_dateProperty() { return order_date; }

    public double getTotal() { return total.get(); }
    public DoubleProperty totalProperty() { return total; }
}