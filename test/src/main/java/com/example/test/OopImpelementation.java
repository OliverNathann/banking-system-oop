package com.example.test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class Transaction {
    private String transactionId;
    private String type;
    private BigDecimal amount;
    private LocalDateTime timestamp;

    public Transaction(String type, BigDecimal amount) {
        this.transactionId = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: Rp%s", timestamp, type, amount);
    }
}

abstract class BankAccount {
    protected String accountNumber;
    protected String ownerName;
    protected BigDecimal balance;
    protected List<Transaction> transactionHistory;

    public BankAccount(String accountNumber, String ownerName) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = BigDecimal.ZERO;
        this.transactionHistory = new ArrayList<>();
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void printStatement() {
        System.out.println("--- Mutasi Rekening: " + accountNumber + " (" + ownerName + ") ---");
        for (Transaction t : transactionHistory) {
            System.out.println(t);
        }
        System.out.println("Saldo Akhir: Rp" + balance + "\n");
    }

    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal deposit harus positif.");
        }
        this.balance = this.balance.add(amount);
        this.transactionHistory.add(new Transaction("DEPOSIT", amount));
        System.out.println("Berhasil deposit Rp" + amount + " ke " + accountNumber);
    }

    public abstract void withdraw(BigDecimal amount);

    public void transfer(BankAccount destination, BigDecimal amount) {
        try {
            this.withdraw(amount);
            destination.deposit(amount);

            this.transactionHistory.add(new Transaction("TRANSFER_OUT -> " + destination.accountNumber, amount));
            destination.transactionHistory.add(new Transaction("TRANSFER_IN <- " + this.accountNumber, amount));

            System.out.println("Transfer sukses ke " + destination.getOwnerName());
        } catch (Exception e) {
            System.out.println("Transfer Gagal: " + e.getMessage());
        }
    }
}

class SavingsAccount extends BankAccount {

    public SavingsAccount(String accountNumber, String ownerName) {
        super(accountNumber, ownerName);
    }

    @Override
    public void withdraw(BigDecimal amount) {
        if (this.balance.compareTo(amount) < 0) {
            throw new ArithmeticException("Saldo tidak mencukupi untuk penarikan.");
        }
        this.balance = this.balance.subtract(amount);
        this.transactionHistory.add(new Transaction("WITHDRAW", amount));
    }
}

class CurrentAccount extends BankAccount {
    private BigDecimal overdraftLimit; // batas minusnya

    public CurrentAccount(String accountNumber, String ownerName, BigDecimal overdraftLimit) {
        super(accountNumber, ownerName);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(BigDecimal amount) {
        BigDecimal potentialBalance = this.balance.subtract(amount);
        // Cek  minusnya lebih dari limit overdraft (negate limit untuk perbandingan)
        if (potentialBalance.compareTo(overdraftLimit.negate()) < 0) {
            throw new ArithmeticException("Penarikan melebihi batas Overdraft.");
        }
        this.balance = potentialBalance;
        this.transactionHistory.add(new Transaction("WITHDRAW (Overdraft)", amount));
    }
}

// Eksekusi Utama disini
class BankingSystem {
    public static void main(String[] args) {
        BankAccount akunBudi = new SavingsAccount("S-001", "Budi Santoso");
        BankAccount akunBisnis = new CurrentAccount("C-999", "CV Maju Mundur", new BigDecimal("5000000"));

        System.out.println("=== SKENARIO PERBANKAN ===\n");

        akunBudi.deposit(new BigDecimal("1000000"));
        akunBisnis.deposit(new BigDecimal("2000000"));
        System.out.println("");

        System.out.println(">> Budi transfer 500rb ke CV Maju Mundur");
        akunBudi.transfer(akunBisnis, new BigDecimal("500000"));
        System.out.println("");

        System.out.println(">> Test Penarikan Berlebih:");
        try {
            System.out.print("Budi withdraw 600rb: ");
            akunBudi.withdraw(new BigDecimal("600000"));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        try {
            System.out.print("CV Maju Mundur withdraw 5jt: ");
            akunBisnis.withdraw(new BigDecimal("5000000"));
            System.out.println("Sukses!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        System.out.println("");

        // mutasi
        akunBudi.printStatement();
        akunBisnis.printStatement();
    }
}