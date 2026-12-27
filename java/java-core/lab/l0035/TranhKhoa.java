import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 8 thread cùng ghi log qua MỘT khoá, giữ khoá lâu (giả lập ghi đĩa chậm bên trong synchronized).
public class TranhKhoa {
    static final Object KHOA_LOG = new Object();

    static void ghiLog(String dong) {
        synchronized (KHOA_LOG) {
            try { Thread.sleep(5); } catch (InterruptedException e) { }
        }
    }

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 400; i++) { int n = i; pool.submit(() -> ghiLog("đơn " + n)); }
        }
        System.out.printf("400 dòng log trong %d ms%n", (System.nanoTime() - t0) / 1_000_000);
    }
}
