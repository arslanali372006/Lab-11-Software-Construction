import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ConcurrentCollections {

    public static void main(String[] args) throws Exception {
        List<Integer> list = new CopyOnWriteArrayList<>();
        Map<String, Integer> writes = new ConcurrentHashMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(6);
        List<Future<?>> tasks = new ArrayList<>();

        for (int w = 1; w <= 4; w++) {
            int id = w;
            tasks.add(pool.submit(() -> {
                for (int i = 0; i < 500; i++) {
                    list.add(id * 1000 + i);
                    writes.merge("writer-" + id, 1, Integer::sum);   // atomic update
                    writes.merge("total", 1, Integer::sum);
                }
            }));
        }
        for (int r = 1; r <= 2; r++) {
            int id = r;
            tasks.add(pool.submit(() -> {
                for (int i = 1; i <= 3; i++) {
                    int seen = 0;
                    for (int ignored : list) {   // iterates over a snapshot
                        seen++;
                    }
                    System.out.println("reader-" + id + " pass " + i
                            + " saw " + seen + " items");
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }));
        }
        for (Future<?> task : tasks) {
            task.get();   // rethrows any exception from the worker
        }
        pool.shutdown();

        System.out.println();
        System.out.println("CopyOnWriteArrayList size : " + list.size()
                + " (expected 2000)");
        for (Map.Entry<String, Integer> e : new TreeMap<>(writes).entrySet()) {
            if (!e.getKey().equals("total")) {
                System.out.println("ConcurrentHashMap " + e.getKey()
                        + " : " + e.getValue());
            }
        }
        System.out.println("ConcurrentHashMap total    : " + writes.get("total")
                + " (expected 2000)");
        System.out.println("No ConcurrentModificationException was thrown.");
    }
}
