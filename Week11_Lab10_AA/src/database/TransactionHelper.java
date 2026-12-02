package database;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class TransactionHelper {

    public static void addTransaction(
            int accountId,
            String type,
            double amount,
            double balanceAfter) {

        try {

            Connection conn =
                    DBConnection.getConnection();

            String sql =
                    "INSERT INTO transactions " +
                    "(account_id, transaction_type, amount, balance_after) " +
                    "VALUES (?, ?, ?, ?)";

            PreparedStatement pst =
                    conn.prepareStatement(sql);

            pst.setInt(1, accountId);
            pst.setString(2, type);
            pst.setDouble(3, amount);
            pst.setDouble(4, balanceAfter);

            pst.executeUpdate();

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}