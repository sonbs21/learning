import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// Thử thách bài 31: sửa MỘT method trangChu cho tới khi mọi dòng in ra "ĐẠT".
// KHÔNG sửa main, kiemTra, hay DichVu.
public class Challenge {

    // Yêu cầu: chạy song song; nếu service gợi ý lỗi thì dùng "cà phê sữa (mặc định)".
    static String trangChu(ExecutorService pool, boolean goiYBiLoi) {
        String khach = DichVu.thongTinKhach("K01");
        int diem = DichVu.diemThuong("K01");
        String mon = goiYBiLoi ? DichVu.goiYMonLoi("K01") : DichVu.goiYMon("K01");
        return khach + " | " + diem + " điểm | gợi ý: " + mon;
    }

    public static void main(String[] args) {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            long t0 = System.nanoTime();
            String a = trangChu(pool, false);
            long ms = (System.nanoTime() - t0) / 1_000_000;
            kiemTra("kết quả đúng", a.equals("An (K01) | 120 điểm | gợi ý: bạc xỉu"));
            kiemTra("chạy song song: dưới 500 ms (đo được " + ms + " ms)", ms < 500);
            String b;
            try { b = trangChu(pool, true); } catch (RuntimeException e) { b = "NÉM " + e; }
            kiemTra("service gợi ý lỗi → dùng món mặc định", b.equals("An (K01) | 120 điểm | gợi ý: cà phê sữa (mặc định)"));
        }
    }

    static void kiemTra(String ten, boolean dat) {
        System.out.println((dat ? "ĐẠT     " : "CHƯA ĐẠT") + "  " + ten);
    }
}
