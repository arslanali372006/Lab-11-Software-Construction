import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class BankSimulation {

    static class BankAccount {
        private int balance;

        BankAccount(int initial) {
            balance = initial;
        }

        synchronized void deposit(int amount) {
            balance += amount;
        }

        /** Returns false, leaving the balance unchanged, if funds are low. */
        synchronized boolean withdraw(int amount) {
            if (amount > balance) {
                return false;
            }
            balance -= amount;
            return true;
        }

        synchronized int getBalance() {
            return balance;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int initial = 1000;
        BankAccount account = new BankAccount(initial);
        AtomicInteger deposited = new AtomicInteger();
        AtomicInteger withdrawn = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        List<Thread> clients = new ArrayList<>();
        for (int c = 1; c <= 5; c++) {
            int id = c;
            Thread client = new Thread(() -> {
                int in = 0;
                int out = 0;
                for (int i = 0; i < 1000; i++) {
                    int amount = ThreadLocalRandom.current().nextInt(1, 201);
                    if (ThreadLocalRandom.current().nextBoolean()) {
                        account.deposit(amount);
                        in += amount;
                    } else if (account.withdraw(amount)) {
                        out += amount;
                    } else {
                        rejected.incrementAndGet();
                    }
                }
                deposited.addAndGet(in);
                withdrawn.addAndGet(out);
                System.out.println("Client-" + id + " done: deposited " + in
                        + ", withdrew " + out);
            }, "Client-" + c);
            clients.add(client);
            client.start();
        }
        for (Thread client : clients) {
            client.join();
        }

        int expected = initial + deposited.get() - withdrawn.get();
        System.out.println();
        System.out.println("Initial balance       : " + initial);
        System.out.println("Total deposited       : " + deposited.get());
        System.out.println("Total withdrawn       : " + withdrawn.get());
        System.out.println("Rejected withdrawals  : " + rejected.get());
        System.out.println("Expected balance      : " + expected);
        System.out.println("Actual balance        : " + account.getBalance());
        boolean ok = expected == account.getBalance();
        System.out.println(ok ? "Balance is consistent." : "MISMATCH!");
    }
}
