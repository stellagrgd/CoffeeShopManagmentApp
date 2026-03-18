package student.coffeeshopapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LogViewerPageController {

    @FXML private TableView<LogItem> tblLogs;
    @FXML private TableColumn<LogItem, Integer> colId;
    @FXML private TableColumn<LogItem, String> colTime;
    @FXML private TableColumn<LogItem, String> colUser;
    @FXML private TableColumn<LogItem, String> colType;
    @FXML private TableColumn<LogItem, String> colDesc;

    @FXML private Button btnRefresh;

    private ObservableList<LogItem> logs = FXCollections.observableArrayList();

    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("log_id"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("action_time"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colType.setCellValueFactory(new PropertyValueFactory<>("action_type"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadLogs();

        btnRefresh.setOnAction(e -> {
            logs.clear();
            loadLogs();
        });
    }

    private void loadLogs() {
        try (Connection conn = Database.connect()) {

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT log_id, action_time, username, action_type, description " +
                    "FROM logs ORDER BY log_id DESC"
            );
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                logs.add(new LogItem(
                        rs.getInt("log_id"),
                        rs.getString("action_time"),
                        rs.getString("username"),
                        rs.getString("action_type"),
                        rs.getString("description")
                ));
            }

            tblLogs.setItems(logs);

        } catch (Exception e) {
            System.out.println("LOG LOAD ERROR:" + e.getMessage());
        }
    }
}