import java.util.HashMap;
import java.util.Map;

// App "server" giả lập: mỗi request lưu phiên vào cache, không bao giờ xoá.
public class RoRi {
    record Phien(String ma, byte[] gioHang) { }

    static final Map<String, Phien> CACHE = new HashMap<>();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("pid = " + ProcessHandle.current().pid());
        for (int i = 0; ; i++) {
            String ma = "phien-" + i;
            CACHE.put(ma, new Phien(ma, new byte[2_000]));           // ~2 KB mỗi phiên
            if (i % 100 == 0) Thread.sleep(20);                       // chạy chậm cho kịp quan sát
        }
    }
}
