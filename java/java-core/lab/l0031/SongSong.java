import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// "Thuốc": bắt đầu cả 3 cùng lúc, chờ đủ rồi ghép kết quả.
public class SongSong {
    public static void main(String[] args) {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            long t0 = System.nanoTime();
            CompletableFuture<String>  khach = CompletableFuture.supplyAsync(() -> DichVu.thongTinKhach("K01"), pool);
            CompletableFuture<Integer> diem  = CompletableFuture.supplyAsync(() -> DichVu.diemThuong("K01"), pool);
            CompletableFuture<String>  mon   = CompletableFuture.supplyAsync(() -> DichVu.goiYMon("K01"), pool);
            System.out.printf("đã gửi cả 3 yêu cầu sau %d ms%n", (System.nanoTime() - t0) / 1_000_000);

            String trang = khach
                    .thenCombine(diem, (k, d) -> k + " | " + d + " điểm")
                    .thenCombine(mon, (kd, m) -> kd + " | gợi ý: " + m)
                    .join();
            System.out.println(trang);
            System.out.printf("mất %d ms%n", (System.nanoTime() - t0) / 1_000_000);
        }
    }
}
