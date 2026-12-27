import java.util.Map;
import java.util.WeakHashMap;

// WeakHashMap: key được giữ YẾU. Không ai khác giữ key nữa → entry tự biến mất sau GC.
public class BanDoYeu {
    static class DonHang { final String ma; DonHang(String ma) { this.ma = ma; } }
    record GhiChu(String noiDung, DonHang don) { }      // value có trỏ ngược về key

    static void donRac() throws InterruptedException {
        System.gc();
        Thread.sleep(100);        // chờ thread nền (Reference Handler) xếp reference đã bị xoá vào hàng đợi
    }

    public static void main(String[] args) throws InterruptedException {
        Map<DonHang, String> ghiChu = new WeakHashMap<>();
        DonHang d1 = new DonHang("D01");
        DonHang d2 = new DonHang("D02");
        ghiChu.put(d1, "ít đá");
        ghiChu.put(d2, "không đường");
        d2 = null;                                        // D02 hết người dùng
        donRac();
        System.out.println("đúng cách: còn " + ghiChu.size() + " entry (D01 vẫn được giữ bởi biến d1)");

        Map<DonHang, GhiChu> bay = new WeakHashMap<>();
        DonHang d3 = new DonHang("D03");
        bay.put(d3, new GhiChu("ít đá", d3));            // value giữ CHẶT key
        d3 = null;
        donRac();
        System.out.println("bẫy value trỏ key: còn " + bay.size() + " entry");
        System.out.println("d1 còn dùng: " + d1.ma);
    }
}
