CREATE TABLE ACCOUNTS (
    account_id      NUMBER(10, 0),
    owner_name      VARCHAR2(200) NOT NULL,
    initial_cash    NUMBER(12, 2) NOT NULL,
    created_at      DATE
);

CREATE TABLE TRANSACTIONS (
    txn_id          NUMBER(10, 0),
    account_id      NUMBER(10, 0),
    action          VARCHAR2(20),
    txn_type        VARCHAR2(20),
    amount          NUMBER(12, 2),
    created_at      DATE
);

-- 1) Seed the tables with 3 rows per table.

INSERT INTO ACCOUNTS (account_id, owner_name, initial_cash, created_at)
VALUES (1, 'Alice Smith', 1000.00, DATE '2026-06-01');

INSERT INTO ACCOUNTS (account_id, owner_name, initial_cash, created_at)
VALUES (2, 'Bob Johnson', 2500.00, DATE '2026-06-02');

INSERT INTO ACCOUNTS (account_id, owner_name, initial_cash, created_at)
VALUES (3, 'Carol Lee', 1500.00, DATE '2026-06-03');

INSERT INTO TRANSACTIONS (txn_id, account_id, action, txn_type, amount, created_at)
VALUES (1, 1, 'DEPOSIT', 'CASH', 500.00, DATE '2026-06-04');

INSERT INTO TRANSACTIONS (txn_id, account_id, action, txn_type, amount, created_at)
VALUES (2, 2, 'WITHDRAW', 'CASH', 300.00, DATE '2026-06-05');

INSERT INTO TRANSACTIONS (txn_id, account_id, action, txn_type, amount, created_at)
VALUES (3, 3, 'DEPOSIT', 'STOCK', 10.00, DATE '2026-06-06');

-- 2) List all transactions sorted by date, with newer transactions appearing first.

SELECT *
FROM TRANSACTIONS
ORDER BY created_at DESC;

-- 3) Select the total of each account based on type.

SELECT
    a.account_id,
    a.owner_name,
    a.initial_cash
        + SUM(
            CASE
                WHEN LOWER(t.txn_type) = 'cash' AND LOWER(t.action) = 'deposit' THEN t.amount
                WHEN LOWER(t.txn_type)  = 'cash' AND LOWER(t.action) = 'withdraw' THEN -t.amount
                ELSE 0
                END
          ) AS cash_balance,
    SUM(
            CASE
                WHEN LOWER(t.txn_type) = 'stock' AND LOWER(t.action) = 'deposit' THEN t.amount * 5
                WHEN LOWER(t.txn_type) = 'stock' AND LOWER(t.action) = 'withdraw' THEN -t.amount * 5
                ELSE 0
                END
    ) AS stock_balance
FROM ACCOUNTS a
         LEFT JOIN TRANSACTIONS t
                   ON a.account_id = t.account_id
GROUP BY
    a.account_id,
    a.owner_name,
    a.initial_cash
ORDER BY
    a.account_id;

-- 4) List the client and account id with the largest sum of cash.

SELECT
    account_id,
    owner_name,
    cash_balance
FROM (
    SELECT
        a.account_id,
        a.owner_name,
        a.initial_cash
            + SUM(
                CASE
                    WHEN LOWER(t.txn_type) = 'cash' AND LOWER(t.action) = 'deposit' THEN t.amount
                    WHEN LOWER(t.txn_type)  = 'cash' AND LOWER(t.action) = 'withdraw' THEN -t.amount
                    ELSE 0
                END
            ) AS cash_balance
    FROM ACCOUNTS a
    LEFT JOIN TRANSACTIONS t
        ON a.account_id = t.account_id
    GROUP BY
        a.account_id,
        a.owner_name,
        a.initial_cash
)
ORDER BY cash_balance DESC
FETCH FIRST 1 ROW ONLY;
