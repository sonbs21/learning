import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

// Bẫy: supplyAsync KHÔNG truyền executor → chạy trên common pool (ít thread), việc chờ I/O làm nghẽn.
public class BeCommonPool {
    static long chay(String ten, ExecutorService pool) {
        long t0 = System.nanoTime();
        List<CompletableFuture<String>> ds = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            ds.add(pool == null
                    ? CompletableFuture.supplyAsync(() -> DichVu.goiYMon("K"))
                    : CompletableFuture.supplyAsync(() -> DichVu.goiYMon("K"), pool));
        }
        CompletableFuture.allOf(ds.toArray(new CompletableFuture[0])).join();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        System.out.printf("%-26s 60 lần gọi × 300 ms → %d ms%n", ten, ms);
        return ms;
    }

    public static void main(String[] args) {
        System.out.println("common pool parallelism = " + ForkJoinPool.commonPool().getParallelism());
        chay("common pool (mặc định):", null);
        try (ExecutorService v = Executors.newVirtualThreadPerTaskExecutor()) {
            chay("virtual thread executor:", v);
        }
    }
}
