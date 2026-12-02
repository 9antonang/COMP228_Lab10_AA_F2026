package application;

import database.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HistoryWindow {

    public static void showHistory(int accountId) {

        Stage stage = new Stage();

        ListView<String> list =
                new ListView<>();

        ObservableList<String> data =
                FXCollections.observableArrayList();

        try {

            Connection conn =
                    DBConnection.getConnection();

            String sql =
                    "SELECT * FROM transactions " +
                    "WHERE account_id = ? " +
                    "ORDER BY transaction_id DESC";

            PreparedStatement pst =
                    conn.prepareStatement(sql);

            pst.setInt(1, accountId);

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                data.add(
                        rs.getLong("transaction_id")
                        + " | "
                        + rs.getString("transaction_type")
                        + " | $"
                        + rs.getDouble("amount")
                        + " | Balance: $"
                        + rs.getDouble("balance_after")
                );
            }

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        list.setItems(data);

        VBox root = new VBox(list);

        Scene scene =
                new Scene(root, 700, 400);

        stage.setTitle("Transaction History");

        stage.setScene(scene);

        stage.show();
    }
}