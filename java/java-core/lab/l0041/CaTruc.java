import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// Ca trực: 4 báo lỗi từ production, 4 lỗi trong cùng một file, mỗi lỗi thuộc một bài khác nhau.
// Chạy như trên server: java -Duser.timezone=UTC CaTruc
// Nhiệm vụ: sửa phần "CODE CỦA ỨNG DỤNG" cho tới khi cả 4 dòng là ĐẠT. Không sửa phần kiểm tra.
public class CaTruc {

    // ======================= CODE CỦA ỨNG DỤNG =======================

    // Báo lỗi 1: "Khách tích điểm xong, tra lại thì không thấy điểm đâu."
    static class KhachHang {
        final String sdt;
        KhachHang(String sdt) { this.sdt = sdt; }

        @Override public boolean equals(Object o) {
            return o instanceof KhachHang k && k.sdt.equals(sdt);
        }
    }
    static final Map<KhachHang, Long> DIEM = new HashMap<>();

    // Báo lỗi 2: "Dashboard đếm số đơn đã xử lý lúc nào cũng thấp hơn thực tế."
    static int soDon = 0;
    static void xuLyXongMotDon() { soDon++; }
    static int soDonDaXuLy() { return soDon; }

    // Báo lỗi 3: "Job dọn đơn huỷ chết với một exception lạ."
    static void boDonHuy(List<String> trangThai) {
        for (String s : trangThai) {
            if (s.equals("HUY")) trangThai.remove(s);
        }
    }

    // Báo lỗi 4: "Đơn đặt lúc nửa đêm bị tính vào doanh thu hôm trước."
    static LocalDate ngayDoanhThu(Instant datLuc) {
        return LocalDate.ofInstant(datLuc, ZoneId.systemDefault());
    }

    // ======================= PHẦN KIỂM TRA (không sửa) =======================

    public static void main(String[] args) throws Exception {
        kiemTra("1 tra điểm khách", () -> {
            DIEM.put(new KhachHang("0901"), 120L);
            return Long.valueOf(120).equals(DIEM.get(new KhachHang("0901")));
        });
        kiemTra("2 đếm đơn 8 thread", () -> {
            ExecutorService pool = Executors.newFixedThreadPool(8);
            for (int t = 0; t < 8; t++) pool.submit(() -> { for (int i = 0; i < 100_000; i++) xuLyXongMotDon(); });
            pool.shutdown();
            pool.awaitTermination(1, TimeUnit.MINUTES);
            return soDonDaXuLy() == 800_000;
        });
        kiemTra("3 dọn đơn huỷ", () -> {
            List<String> ds = new ArrayList<>(List.of("OK", "HUY", "OK", "HUY", "OK"));
            boDonHuy(ds);
            return ds.equals(List.of("OK", "OK", "OK"));
        });
        kiemTra("4 ngày doanh thu", () ->
            ngayDoanhThu(Instant.parse("2026-11-27T17:30:00Z")).equals(LocalDate.of(2026, 11, 28)));
    }

    interface Ca { boolean chay() throws Exception; }

    static void kiemTra(String ten, Ca ca) {
        String kq;
        try { kq = ca.chay() ? "ĐẠT     " : "CHƯA ĐẠT"; }
        catch (Exception e) { kq = "CHƯA ĐẠT (" + e.getClass().getSimpleName() + ")"; }
        System.out.println(kq + "  " + ten);
    }
}
