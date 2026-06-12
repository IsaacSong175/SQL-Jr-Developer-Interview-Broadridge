package com.acme.account;

public class TransactionalAccountTest {
    private static final double DELTA = 0.0001;

    public static void main(String[] args) {
        testInitialBalanceIncludesCashAndStock();
        testCashDepositAndWithdraw();
        testStockDepositAndWithdrawAffectsBalanceAtFiveDollarsPerShare();
        testHistoryKeepsTransactionsInEnteredOrder();
        testInvalidAmountsAreRejected();
        testUnsupportedTransactionTypesAreRejected();

        System.out.println("All TransactionalAccount tests passed.");
    }

    private static void testInitialBalanceIncludesCashAndStock() {
        TransactionalAccount account = new TransactionalAccount(1000.00, 2);

        assertDoubleEquals(1010.00, account.getBalance(), "initial balance should include cash and stock value");
    }

    private static void testCashDepositAndWithdraw() {
        TransactionalAccount account = new TransactionalAccount(1000.00, 0);

        account.deposit(250.00, TransactionType.CASH);
        account.withdraw(100.00, TransactionType.CASH);

        assertDoubleEquals(1150.00, account.getBalance(), "cash deposits and withdrawals should update balance");
    }

    private static void testStockDepositAndWithdrawAffectsBalanceAtFiveDollarsPerShare() {
        TransactionalAccount account = new TransactionalAccount(1000.00, 0);

        account.deposit(4, TransactionType.STOCK);
        account.withdraw(1, TransactionType.STOCK);

        assertDoubleEquals(1015.00, account.getBalance(), "stock balance should use $5 per share");
    }

    private static void testHistoryKeepsTransactionsInEnteredOrder() {
        TransactionalAccount account = new TransactionalAccount(1000.00, 0);

        account.deposit(100.00, TransactionType.CASH);
        account.withdraw(25.00, TransactionType.CASH);
        account.deposit(3, TransactionType.STOCK);

        String history = account.getHistory();
        int cashDepositIndex = history.indexOf("Cash - deposit - $100.00");
        int cashWithdrawIndex = history.indexOf("Cash - withdraw - $25.00");
        int stockDepositIndex = history.indexOf("Stock - deposit - 3");

        assertTrue(cashDepositIndex >= 0, "history should include cash deposit");
        assertTrue(cashWithdrawIndex > cashDepositIndex, "cash withdrawal should appear after cash deposit");
        assertTrue(stockDepositIndex > cashWithdrawIndex, "stock deposit should appear after cash withdrawal");
    }

    private static void testInvalidAmountsAreRejected() {
        TransactionalAccount account = new TransactionalAccount(1000.00, 1);

        assertThrows(() -> account.deposit(0, TransactionType.CASH), "zero cash deposit should be rejected");
        assertThrows(() -> account.withdraw(0, TransactionType.CASH), "zero cash withdrawal should be rejected");
        assertThrows(() -> account.deposit(-1, TransactionType.CASH), "negative cash deposit should be rejected");
        assertThrows(() -> account.deposit(1.5, TransactionType.STOCK), "fractional stock deposit should be rejected");
        assertThrows(() -> account.withdraw(2, TransactionType.STOCK), "withdrawing more stock than held should be rejected");
        assertThrows(() -> account.withdraw(2000, TransactionType.CASH), "withdrawing more cash than held should be rejected");
    }

    private static void testUnsupportedTransactionTypesAreRejected() {
        TransactionalAccount account = new TransactionalAccount(1000.00, 0);

        assertThrows(() -> account.deposit(100, TransactionType.BOND), "bond deposit should be rejected");
        assertThrows(() -> account.withdraw(100, TransactionType.MUTUALFUND), "mutual fund withdrawal should be rejected");
    }

    private static void assertDoubleEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > DELTA) {
            throw new AssertionError(message + ". Expected " + expected + " but got " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }

        throw new AssertionError(message);
    }
}
