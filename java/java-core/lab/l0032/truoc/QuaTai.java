import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// "Bệnh": 20 đơn cùng gọi đối tác một lúc, không giới hạn.
public class QuaTai {
    public static void main(String[] args) {
        long t0 = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 20; i++) {
                String don = "D" + (i < 10 ? "0" : "") + i;
                pool.submit(() -> { try { DoiTac.datShipper(don); } catch (RuntimeException bo) { } });
            }
        }
        DoiTac.inKetQua(t0);
    }
}
