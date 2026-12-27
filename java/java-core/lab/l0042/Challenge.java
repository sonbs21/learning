import java.util.concurrent.Executors;

// App vừa bật virtual thread (như spring.threads.virtual.enabled=true), nhưng không nhanh lên.
// Mỗi request mở một KetNoi riêng rồi gọi database (giả lập 50 ms).
// Nhiệm vụ: CHỈ sửa class KetNoi để 1000 request xong dưới 500 ms.
public class Challenge {

    static class KetNoi {
        // Giống nhiều driver JDBC đời cũ: bảo vệ socket bằng synchronized.
        synchronized String truyVan(String sql) {
            try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            return "ok";
        }
    }

    // ---------------- phần kiểm tra, không cần sửa ----------------
    public static void main(String[] args) {
        long batDau = System.nanoTime();
        try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) ex.submit(() -> new KetNoi().truyVan("select 1"));
        }
        long ms = (System.nanoTime() - batDau) / 1_000_000;
        System.out.println("1000 request: " + ms + " ms  " + (ms < 500 ? "ĐẠT" : "CHƯA ĐẠT"));
    }
}
