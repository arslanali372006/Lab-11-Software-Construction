public class MultithreadingDemo {

    static class NumberThread extends Thread {
        NumberThread() {
            super("Numbers");
        }

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println(getName() + ": " + i);
                pause();
            }
        }
    }

    static class SquareTask implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println(Thread.currentThread().getName() + ": " + i * i);
                pause();
            }
        }
    }

    private static void pause() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread numbers = new NumberThread();
        Thread squares = new Thread(new SquareTask(), "Squares");
        numbers.start();
        squares.start();
        numbers.join();
        squares.join();
        System.out.println("Both threads finished.");
    }
}
