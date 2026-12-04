public class SynchronizedCounter {

    static class Counter {
        private int count;

        /** Read-modify-write with no lock; yield widens the race window. */
        void unsafeIncrement() {
            int current = count;
            Thread.yield();
            count = current + 1;
        }

        synchronized void increment() {
            unsafeIncrement();
        }

        synchronized int get() {
            return count;
        }
    }

    private static int run(boolean useLock) throws InterruptedException {
        Counter counter = new Counter();
        Thread[] threads = new Thread[3];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 100; i++) {
                    if (useLock) {
                        counter.increment();
                    } else {
                        counter.unsafeIncrement();
                    }
                }
            });
            threads[t].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return counter.get();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Expected final value: 300");
        System.out.println();
        System.out.printf("%-5s %-22s %s%n",
                "run", "without synchronized", "with synchronized");
        for (int r = 1; r <= 5; r++) {
            System.out.printf("%-5d %-22d %d%n", r, run(false), run(true));
        }
    }
}
