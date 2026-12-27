import java.util.HashMap;
import java.util.Map;

// Thử thách bài 34: sửa phần khai báo của SoTheoDoi cho tới khi in ra "ĐẠT".
// Sổ theo dõi gắn thêm "thời điểm bắt đầu" cho mỗi kết nối đang mở, KHÔNG được giữ kết nối sống mãi.
// KHÔNG sửa main.
public class Challenge {
    static class KetNoi { final byte[] boDem = new byte[1024 * 1024]; }   // mỗi kết nối 1 MB

    static class SoTheoDoi {
        private final Map<KetNoi, Long> batDau = new HashMap<>();          // TODO
        void ghi(KetNoi k) { batDau.put(k, System.nanoTime()); }
        int soLuong() { return batDau.size(); }
    }

    public static void main(String[] args) {
        SoTheoDoi so = new SoTheoDoi();
        for (int i = 0; i < 500; i++) {
            KetNoi k = new KetNoi();       // mở, dùng, rồi bỏ (không ai gọi "đóng sổ")
            so.ghi(k);
        }
        System.gc();
        System.out.println((so.soLuong() < 500 ? "ĐẠT     " : "CHƯA ĐẠT")
                + "  chạy hết 500 kết nối với -Xmx64m, sổ còn " + so.soLuong() + " mục");
    }
}
