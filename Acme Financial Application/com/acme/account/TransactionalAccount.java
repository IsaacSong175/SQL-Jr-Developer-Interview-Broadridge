package com.acme.account;

import java.util.ArrayList;
import java.util.List;

public class TransactionalAccount implements Account {

    private double cashBalance;
    private int stockUnit;

    private static final double ACME_STOCK_PRICE = 5.0;

    private List<TransactionRecord> historyList;

    public TransactionalAccount(double cashBalance, int stockUnit) {
        if (cashBalance < 0 || stockUnit < 0) {
            throw new IllegalArgumentException("Initial cash balance and stock units cannot be negative.");
        }

        this.historyList = new ArrayList<>();
        this.cashBalance = cashBalance;
        this.stockUnit = stockUnit;
    }

    private class TransactionRecord {
        private TransactionType transactionType;
        private String action;
        private double amount;

        public TransactionRecord(TransactionType transactionType, String action, double amount) {
            this.transactionType = transactionType;
            this.action = action;
            this.amount = amount;
        }

        @Override
        public String toString() {
            if(this.transactionType == TransactionType.CASH){
                return "Cash - " + action + " - $" + String.format("%.2f", amount);
            }else{
                return "Stock - " + action + " - " + (int)amount;
            }
        }
    }

	@Override
	public void deposit(double amount, TransactionType type) {
        if(amount <= 0){
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }

        if(type == TransactionType.STOCK){
            if(isPositiveInteger(amount)){
                stockUnit += (int) amount;
                TransactionRecord record = new TransactionRecord(type,"deposit",amount);
                historyList.add(record);
                System.out.println(record);
            }else{
                throw new IllegalArgumentException("Stock amount must be a positive whole number.");
            }
        }else if(type == TransactionType.CASH){
            cashBalance += amount;
            TransactionRecord record = new TransactionRecord(type,"deposit",amount);
            historyList.add(record);
            System.out.println(record);
        }else{
            throw new IllegalArgumentException("Only cash and stock deposits are supported.");
        }
	}

    private boolean isPositiveInteger(double amount) {
        return amount > 0 && amount == Math.floor(amount) && !Double.isInfinite(amount) && !Double.isNaN(amount);
    }

    @Override
	public void withdraw(double amount, TransactionType type) {
        if(amount <= 0){
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }

        if(type == TransactionType.STOCK){
            if(isPositiveInteger(amount)){
                if(stockUnit < amount){
                    throw new IllegalArgumentException("Insufficient stock units.");
                }
                stockUnit -= (int) amount;
                TransactionRecord record = new TransactionRecord(type,"withdraw",amount);
                historyList.add(record);
            }else{
                throw new IllegalArgumentException("Stock amount must be a positive whole number.");
            }
        }else if(type == TransactionType.CASH){
            if(cashBalance < amount){
                throw new IllegalArgumentException("Insufficient cash balance.");
            }
            cashBalance -= amount;
            TransactionRecord record = new TransactionRecord(type,"withdraw",amount);
            historyList.add(record);
        }else{
            throw new IllegalArgumentException("Only cash and stock withdrawals are supported.");
        }
	}

	@Override
	public double getBalance() {
		return cashBalance + stockUnit*ACME_STOCK_PRICE;
	}

	@Override
	public String getHistory() {
        if (historyList.isEmpty()) {
            return "No transaction history available.";
        }

        StringBuilder history = new StringBuilder();
        for(TransactionRecord record : historyList){
            history.append(record.toString()).append(System.lineSeparator());
        }
		return history.toString();
	}

}
