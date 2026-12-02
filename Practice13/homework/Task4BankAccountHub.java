package semester1.practice13.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public class Task4BankAccountHub {
    public static void main(String[] args) {
        System.out.println("================ 💳 БАНКІВСЬКА СИСТЕМА (HASHMAP + ООП) ================");
        Bank bank = new Bank();
        bank.openAccount(new StandardAccount("UA-01", "Ірина", 5050.0));
        bank.openAccount(new SavingsAccount("UA-02", "Ірина", 3000.0));
        bank.openAccount(new StandardAccount("UA-03", "Богдан", 2000.0));
        bank.openAccount(new StandardAccount("UA-04", "Олег", 0.0));
        if (!bank.openAccount(new StandardAccount("UA-01", "Хтось", 100.0))) {
            System.out.println("  ⚠️ Відхилено відкриття рахунку: IBAN UA-01 вже існує!");
        }

        System.out.println("--- Виконання переказів ---");
        bank.transfer("UA-01", "UA-03", 1000.0);
        bank.transfer("UA-02", "UA-03", 2500.0);
        bank.transfer("UA-02", "UA-01", 1500.0);
        bank.transfer("UA-03", "UA-99", 100.0);
        System.out.println();

        System.out.println("--- Закриття порожніх рахунків через Iterator ---");
        bank.closeZeroBalanceAccounts();
        System.out.println();

        System.out.println("--- Активні рахунки та лічильники операцій ---");
        bank.printAccounts();
        System.out.println();

        System.out.println("--- Сумарний капітал по власниках (HashMap) ---");
        HashMap<String, Double> byOwner = bank.getBalanceByOwner();
        double total = 0;
        for (String owner : bank.getOwnersInOrder()) {
            double sum = byOwner.getOrDefault(owner, 0.0);
            total += sum;
            System.out.println(String.format(Locale.US, "  • %-7s %.2f грн", owner + ":", sum));
        }
        System.out.println(String.format(Locale.US, "  💰 Загальний фонд банку: %.2f грн", total));

        HashMap<String, Integer> txCopy = bank.getTxCountsCopy();
        txCopy.clear();
        System.out.println("  Захисна копія лічильників очищена, у банку лишилось записів: " + bank.getTxCountsCopy().size() + " ✅");
        System.out.println("========================================================================");
    }
}

abstract class Account {
    private final String iban;
    private final String owner;
    protected double balance;

    public Account(String iban, String owner, double initialBalance) {
        if (iban == null || iban.isBlank()) {
            throw new IllegalArgumentException("IBAN не може бути порожнім!");
        }
        this.iban = iban;
        this.owner = owner;
        this.balance = Math.max(0.0, initialBalance);
    }

    public String getIban() {
        return iban;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        balance += amount;
        return true;
    }

    public abstract boolean withdraw(double amount);

    public abstract String getAccountType();

    public abstract String describeWithdrawal(double amount);

    public abstract String describeRejection();
}

class StandardAccount extends Account {
    private static final double FEE = 0.01;

    public StandardAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        double total = amount * (1 + FEE);
        if (amount > 0 && balance >= total) {
            balance -= total;
            return true;
        }
        return false;
    }

    @Override
    public String getAccountType() {
        return "Standard";
    }

    @Override
    public String describeWithdrawal(double amount) {
        return String.format(Locale.US, "з комісією 1%%: списано %.2f", amount * (1 + FEE));
    }

    @Override
    public String describeRejection() {
        return String.format(Locale.US, "недостатньо коштів з урахуванням комісії 1%%, баланс %.2f", balance);
    }
}

class SavingsAccount extends Account {
    private static final double MIN_BALANCE = 1000.0;

    public SavingsAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && balance - amount >= MIN_BALANCE) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public String describeWithdrawal(double amount) {
        return "Savings: комісія 0%";
    }

    @Override
    public String describeRejection() {
        return String.format(Locale.US, "порушення мін. залишку %.2f", MIN_BALANCE);
    }
}

class Bank {
    private final HashMap<String, Account> accounts = new HashMap<>();
    private final HashMap<String, Integer> txCountByIban = new HashMap<>();

    public boolean openAccount(Account acc) {
        if (acc == null || accounts.containsKey(acc.getIban())) {
            return false;
        }
        accounts.put(acc.getIban(), acc);
        txCountByIban.put(acc.getIban(), 0);
        return true;
    }

    public boolean transfer(String fromIban, String toIban, double amount) {
        String head = String.format(Locale.US, "переказ %s -> %s на %.2f грн", fromIban, toIban, amount);
        Account from = accounts.get(fromIban);
        Account to = accounts.get(toIban);
        if (from == null || to == null) {
            System.out.println("  ❌ Відхилено " + head + " (рахунок не знайдено)");
            return false;
        }
        if (fromIban.equals(toIban)) {
            System.out.println("  ❌ Відхилено " + head + " (переказ самому собі)");
            return false;
        }
        if (!from.withdraw(amount)) {
            System.out.println("  ❌ Відхилено " + head + " (" + from.describeRejection() + ")");
            return false;
        }
        to.deposit(amount);
        txCountByIban.put(fromIban, txCountByIban.getOrDefault(fromIban, 0) + 1);
        txCountByIban.put(toIban, txCountByIban.getOrDefault(toIban, 0) + 1);
        System.out.println("  ✅ " + Character.toUpperCase(head.charAt(0)) + head.substring(1)
                + " виконано (" + from.describeWithdrawal(amount) + ")");
        return true;
    }

    public int closeZeroBalanceAccounts() {
        int closed = 0;
        String closedIds = "";
        Iterator<Map.Entry<String, Account>> it = accounts.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Account> entry = it.next();
            if (Math.abs(entry.getValue().getBalance()) < 1e-9) {
                txCountByIban.remove(entry.getKey());
                it.remove();
                closedIds += (closedIds.isEmpty() ? "" : ", ") + entry.getKey();
                closed++;
            }
        }
        System.out.println("  🗑️ Закрито рахунків із балансом 0.00: " + closed + (closed > 0 ? " (" + closedIds + ")" : ""));
        return closed;
    }

    public HashMap<String, Double> getBalanceByOwner() {
        HashMap<String, Double> result = new HashMap<>();
        for (Account acc : accounts.values()) {
            result.put(acc.getOwner(), result.getOrDefault(acc.getOwner(), 0.0) + acc.getBalance());
        }
        return result;
    }

    public HashMap<String, Integer> getTxCountsCopy() {
        return new HashMap<>(txCountByIban);
    }

    private ArrayList<String> getSortedIbans() {
        ArrayList<String> ibans = new ArrayList<>(accounts.keySet());
        Collections.sort(ibans);
        return ibans;
    }

    public ArrayList<String> getOwnersInOrder() {
        ArrayList<String> owners = new ArrayList<>();
        for (String iban : getSortedIbans()) {
            String owner = accounts.get(iban).getOwner();
            if (!owners.contains(owner)) {
                owners.add(owner);
            }
        }
        return owners;
    }

    public void printAccounts() {
        for (String iban : getSortedIbans()) {
            Account acc = accounts.get(iban);
            System.out.println(String.format(Locale.US, "  • %s [%-8s | %s]: %8.2f грн | Операцій: %d",
                    iban, acc.getAccountType(), acc.getOwner(), acc.getBalance(), txCountByIban.getOrDefault(iban, 0)));
        }
    }
}
