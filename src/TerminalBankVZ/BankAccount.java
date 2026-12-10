package TerminalBankVZ;

import java.time.LocalDateTime;
import java.util.Scanner;

public class BankAccount {
    private String accountOwner;
    private double accountBalance;
    private LocalDateTime subscriptionEndData;
    private boolean statusPrime;
    private static Scanner scanner = new Scanner(System.in);

    BankAccount(String accountOwner,
                double accountBalance,
                boolean statusPrime,
                LocalDateTime subscriptionEndData) {
        this.accountOwner = accountOwner;
        this.accountBalance = accountBalance;
        this.statusPrime = statusPrime;
        this.subscriptionEndData = subscriptionEndData;
    }

    BankAccount(String accountOwner,
                double accountBalance,
                boolean statusPrime) {
        this.accountOwner = accountOwner;
        this.accountBalance = accountBalance;
        this.statusPrime = statusPrime;
    }

    public double getBalance() {
        return accountBalance;
    }

    public String getAccountOwner() {
        return accountOwner;
    }

    public void setAccountBalance(double accountBalance) {
        this.accountBalance = accountBalance;
    }

    public void addMoney(double amount) {
        this.accountBalance += amount;
    }

    public void subtractMoney(double amount) {
        this.accountBalance -= amount;
    }

    public boolean isStatusPrime() {
        return statusPrime;
    }

    public void setStatusPrime(boolean statusPrime) {
        this.statusPrime = statusPrime;
    }

    // покупка подписки
    public void buyPremium() throws InsufficientFindException {

        System.out.println("Подписка на 1 месяц: 1000.00");
        System.out.println("Подписка на 3 месяца: 3000.00");
        System.out.println("Подписка на 6 месяцев: 6000.00");
        System.out.println("Подписка на 12 месяцев: 10000.00 (Скидка 16%)");

        System.out.println("Введите сумму для подклюсения подписки: ");


        int buy = scanner.nextInt();
        int status = statusBalance(buy);

        if (this.accountBalance >= buy) {
            this.subscriptionEndData = LocalDateTime.now().plusMonths(status);
            this.accountBalance = accountBalance - buy;
            this.statusPrime = true;
        } else {
            throw new InsufficientFindException("Недостаточно средств");
        }
        BankNaBloke.saveDatabase(BankNaBloke.userBank, subscriptionEndData);
    }

    public boolean isPremiumActive() {
        if (subscriptionEndData == null) {
            return false;
        }

        return LocalDateTime.now().isBefore(subscriptionEndData) || LocalDateTime.now().isEqual(subscriptionEndData);

    }

    private int statusBalance(int x) {
        if (x == 1000) {
            System.out.println(TransactionStatusVZ.STATUS_SUCCESSFULLY);
            return 1;
        }
        if (x == 3000) {
            System.out.println(TransactionStatusVZ.STATUS_SUCCESSFULLY);
            return 3;
        }
        if (x == 6000) {
            System.out.println(TransactionStatusVZ.STATUS_SUCCESSFULLY);
            return 6;
        }
        if (x == 10000) {
            System.out.println(TransactionStatusVZ.STATUS_SUCCESSFULLY);
            return 12;
        }
        System.out.println(TransactionStatusVZ.STATUS_ERROR);
        return 0;
    }

    public LocalDateTime getSubscriptionEndData() {
        return subscriptionEndData;
    }

    public void setSubscriptionEndData(LocalDateTime subscriptionEndData) {
        this.subscriptionEndData = subscriptionEndData;
    }
}

