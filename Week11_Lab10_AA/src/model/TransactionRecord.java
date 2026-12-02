package model;

public class TransactionRecord {

    private long transactionId;
    private String transactionType;
    private double amount;
    private double balanceAfter;
    private String transactionTime;

    public TransactionRecord(
            long transactionId,
            String transactionType,
            double amount,
            double balanceAfter,
            String transactionTime) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getTransactionTime() {
        return transactionTime;
    }
}