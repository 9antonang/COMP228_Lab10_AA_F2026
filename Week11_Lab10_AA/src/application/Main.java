package application;

import database.DBConnection;
import database.TransactionHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        Label title = new Label("Campus ATM Login");

        TextField accountField = new TextField();
        accountField.setPromptText("Account Number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        Button loginButton = new Button("Login");
        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshButton = new Button("Refresh");
        Button historyButton = new Button("History");

        Label statusLabel = new Label();
        Label balanceLabel = new Label("Balance: $0.00");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter Amount");

        final int[] currentAccountId = {0};

        loginButton.setOnAction(e -> {

            try {

                Connection conn =
                        DBConnection.getConnection();

                String sql =
                        "SELECT * FROM accounts " +
                        "WHERE account_number=? " +
                        "AND pin_hash=?";

                PreparedStatement pst =
                        conn.prepareStatement(sql);

                pst.setString(1,
                        accountField.getText());

                pst.setString(2,
                        pinField.getText());

                ResultSet rs =
                        pst.executeQuery();

                if (rs.next()) {

                    currentAccountId[0] =
                            rs.getInt("account_id");

                    String customerName =
                            rs.getString("customer_name");

                    double balance =
                            rs.getDouble("balance");

                    statusLabel.setText(
                            "Welcome " + customerName);

                    balanceLabel.setText(
                            "Balance: $" + balance);

                } else {

                    statusLabel.setText(
                            "Invalid Login");
                }

                conn.close();

            } catch (Exception ex) {

                ex.printStackTrace();

                statusLabel.setText(
                        "Login Failed");
            }

        });

        depositButton.setOnAction(e -> {

        	Thread depositThread =
        	        new Thread(
        	                new DatabaseTask(
        	                        "Deposit Transaction"));

        	depositThread.start();
        	
            try {

                double amount =
                        Double.parseDouble(
                                amountField.getText());

                if (amount <= 0) {

                    statusLabel.setText(
                            "Enter Valid Amount");

                    return;
                }

                Connection conn =
                        DBConnection.getConnection();

                String sql =
                        "UPDATE accounts " +
                        "SET balance = balance + ? " +
                        "WHERE account_id = ?";

                PreparedStatement pst =
                        conn.prepareStatement(sql);

                pst.setDouble(1, amount);
                pst.setInt(2, currentAccountId[0]);

                pst.executeUpdate();

                String balanceSql =
                        "SELECT balance FROM accounts " +
                        "WHERE account_id = ?";

                PreparedStatement balancePst =
                        conn.prepareStatement(balanceSql);

                balancePst.setInt(
                        1,
                        currentAccountId[0]);

                ResultSet rs =
                        balancePst.executeQuery();

                if (rs.next()) {

                    double newBalance =
                            rs.getDouble("balance");

                    TransactionHelper.addTransaction(
                            currentAccountId[0],
                            "DEPOSIT",
                            amount,
                            newBalance);
                }

                statusLabel.setText(
                        "Deposit Successful");

                conn.close();

            } catch (Exception ex) {

                ex.printStackTrace();

                statusLabel.setText(
                        "Deposit Failed");
            }

        });

        withdrawButton.setOnAction(e -> {

        	Thread withdrawThread =
        	        new Thread(
        	                new DatabaseTask(
        	                        "Withdrawal Transaction"));

        	withdrawThread.start();
        	
            try {

                double amount =
                        Double.parseDouble(
                                amountField.getText());

                if (amount <= 0) {

                    statusLabel.setText(
                            "Enter Valid Amount");

                    return;
                }

                Connection conn =
                        DBConnection.getConnection();

                String checkSql =
                        "SELECT balance FROM accounts " +
                        "WHERE account_id = ?";

                PreparedStatement checkPst =
                        conn.prepareStatement(checkSql);

                checkPst.setInt(
                        1,
                        currentAccountId[0]);

                ResultSet rs =
                        checkPst.executeQuery();

                if (rs.next()) {

                    double currentBalance =
                            rs.getDouble("balance");

                    if (amount > currentBalance) {

                        statusLabel.setText(
                                "Insufficient Funds");

                    } else {

                        String updateSql =
                                "UPDATE accounts " +
                                "SET balance = balance - ? " +
                                "WHERE account_id = ?";

                        PreparedStatement updatePst =
                                conn.prepareStatement(updateSql);

                        updatePst.setDouble(
                                1,
                                amount);

                        updatePst.setInt(
                                2,
                                currentAccountId[0]);

                        updatePst.executeUpdate();

                        String balanceSql =
                                "SELECT balance FROM accounts " +
                                "WHERE account_id = ?";

                        PreparedStatement balancePst =
                                conn.prepareStatement(balanceSql);

                        balancePst.setInt(
                                1,
                                currentAccountId[0]);

                        ResultSet balanceRs =
                                balancePst.executeQuery();

                        if (balanceRs.next()) {

                            double newBalance =
                                    balanceRs.getDouble("balance");

                            TransactionHelper.addTransaction(
                                    currentAccountId[0],
                                    "WITHDRAWAL",
                                    amount,
                                    newBalance);
                        }

                        statusLabel.setText(
                                "Withdrawal Successful");
                    }
                }

                conn.close();

            } catch (Exception ex) {

                ex.printStackTrace();

                statusLabel.setText(
                        "Withdrawal Failed");
            }

        });

        historyButton.setOnAction(e -> {

            HistoryWindow.showHistory(
                    currentAccountId[0]);

        });

        refreshButton.setOnAction(e -> {

            try {

                Connection conn =
                        DBConnection.getConnection();

                String sql =
                        "SELECT balance FROM accounts " +
                        "WHERE account_id = ?";

                PreparedStatement pst =
                        conn.prepareStatement(sql);

                pst.setInt(1,
                        currentAccountId[0]);

                ResultSet rs =
                        pst.executeQuery();

                if (rs.next()) {

                    double balance =
                            rs.getDouble("balance");

                    balanceLabel.setText(
                            "Balance: $" + balance);
                }

                conn.close();

            } catch (Exception ex) {

                ex.printStackTrace();

                statusLabel.setText(
                        "Refresh Failed");
            }

        });

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(
                title,
                accountField,
                pinField,
                loginButton,
                statusLabel,
                balanceLabel,
                amountField,
                depositButton,
                withdrawButton,
                refreshButton,
                historyButton
        );

        Scene scene =
                new Scene(root, 450, 500);

        primaryStage.setTitle(
                "ATM Banking Simulator");

        primaryStage.setScene(scene);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}