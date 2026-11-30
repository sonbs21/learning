import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// Lỗi trong một nhánh: join() ném gì? Và cách thay bằng giá trị dự phòng.
public class LoiVaDuPhong {
    public static void main(String[] args) {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<String> mon = CompletableFuture.supplyAsync(() -> DichVu.goiYMonLoi("K01"), pool);
            try {
                mon.join();
            } catch (CompletionException e) {
                System.out.println("join ném: " + e.getClass().getSimpleName() + ", cause: " + e.getCause());
            }

            String coDuPhong = CompletableFuture.supplyAsync(() -> DichVu.goiYMonLoi("K01"), pool)
                    .exceptionally(loi -> "cà phê sữa (mặc định)")
                    .join();
            System.out.println("exceptionally → " + coDuPhong);

            long t0 = System.nanoTime();
            String nhanh = CompletableFuture.supplyAsync(() -> DichVu.goiYMon("K01"), pool)   // 300 ms
                    .completeOnTimeout("trà đá (hết giờ)", 100, TimeUnit.MILLISECONDS)
                    .join();
            System.out.printf("completeOnTimeout → %s sau %d ms%n", nhanh, (System.nanoTime() - t0) / 1_000_000);
        }
    }
}
