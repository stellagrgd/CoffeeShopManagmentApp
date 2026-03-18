module student.coffeeshopapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql;

    opens student.coffeeshopapp to javafx.fxml;
    exports student.coffeeshopapp;
}
