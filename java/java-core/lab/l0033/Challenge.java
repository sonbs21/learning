import java.util.HashMap;
import java.util.Map;

// Thử thách bài 33: chạy bằng   java -Xmx64m Challenge
// Đang OOM. Tìm thủ phạm (bằng class histogram), rồi sửa MỘT dòng khai báo CACHE
// sao cho cache chỉ giữ 1000 phiên gần nhất. KHÔNG sửa main.
public class Challenge {
    record Phien(String ma, byte[] gioHang) { }

    static final Map<String, Phien> CACHE = new HashMap<>();

    public static void main(String[] args) {
        for (int i = 0; i < 200_000; i++) {
            CACHE.put("phien-" + i, new Phien("phien-" + i, new byte[2_000]));
            CACHE.get("phien-" + (i / 2));                         // đọc lại phiên cũ
        }
        System.out.println((CACHE.size() <= 1_000 ? "ĐẠT     " : "CHƯA ĐẠT")
                + "  chạy hết 200000 request, cache còn " + CACHE.size() + " phiên");
    }
}
