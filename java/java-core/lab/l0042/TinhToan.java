import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Việc thuần tính toán (không chờ gì): virtual thread có nhanh hơn không?
public class TinhToan {
    public static void main(String[] args) {
        int cpu = Runtime.getRuntime().availableProcessors();
        chay("pool " + cpu + " thread thật", Executors.newFixedThreadPool(cpu));
        chay("virtual thread      ", Executors.newVirtualThreadPerTaskExecutor());
        chay("pool " + cpu + " thread thật", Executors.newFixedThreadPool(cpu));
        chay("virtual thread      ", Executors.newVirtualThreadPerTaskExecutor());
    }

    static void chay(String ten, ExecutorService ex) {
        long batDau = System.nanoTime();
        try (ex) {
            for (int i = 0; i < 64; i++) ex.submit(TinhToan::dem);
        }
        System.out.printf("%s: 64 việc tính toán, %d ms%n", ten, (System.nanoTime() - batDau) / 1_000_000);
    }

    static long dem() {   // đếm số nguyên tố dưới 200 000, chỉ tốn CPU
        long dem = 0;
        for (int n = 2; n < 200_000; n++) {
            boolean nguyenTo = true;
            for (int d = 2; (long) d * d <= n; d++) if (n % d == 0) { nguyenTo = false; break; }
            if (nguyenTo) dem++;
        }
        return dem;
    }
}
