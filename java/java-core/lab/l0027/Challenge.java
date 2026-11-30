import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

// Thử thách bài 27: sửa class ViTien cho tới khi mọi dòng in ra "ĐẠT".
// CHỈ sửa bên trong ViTien. KHÔNG sửa main và các hàm phía dưới.
public class Challenge {

    static class ViTien {
        public long soDu;                                   // TODO 1
        private final List<String> lichSu = new ArrayList<>();

        void napTien(long soTien) {                         // TODO 2
            soDu += soTien;
            lichSu.add("+" + soTien);
        }

        void thanhToan(long soTien) {                       // TODO 3
            soDu -= soTien;
            lichSu.add("-" + soTien);
        }

        long soDu() { return soDu; }

        List<String> lichSu() { return lichSu; }            // TODO 4
    }

    public static void main(String[] args) throws Exception {
        ViTien v = new ViTien();
        v.napTien(100_000);
        kiemTra("soDu là private", Modifier.isPrivate(ViTien.class.getDeclaredField("soDu").getModifiers()));
        kiemTra("nạp số âm bị chặn", nem(() -> v.napTien(-5_000)));
        kiemTra("trả quá số dư bị chặn", nem(() -> v.thanhToan(500_000)));
        kiemTra("sau 2 lần bị chặn, số dư vẫn 100000", v.soDu() == 100_000);
        kiemTra("không sửa được lịch sử từ bên ngoài", nem(() -> v.lichSu().clear()));
        kiemTra("lịch sử đúng [+100000]", v.lichSu().equals(List.of("+100000")));
    }

    static void kiemTra(String ten, boolean dat) {
        System.out.println((dat ? "ĐẠT     " : "CHƯA ĐẠT") + "  " + ten);
    }

    static boolean nem(Runnable r) {
        try { r.run(); return false; } catch (RuntimeException e) { return true; }
    }
}
