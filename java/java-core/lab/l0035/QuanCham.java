import java.util.ArrayList;
import java.util.List;

// "API tạo đơn" chạy chậm. Nhìn code bạn đoán được chỗ chậm không? Đừng đoán: đo bằng JFR.
public class QuanCham {
    static boolean emailHopLe(String email) {
        return email.matches("[\\w.]+@[\\w.]+\\.[a-z]{2,}");          // biên dịch regex MỖI lần gọi
    }

    static String moTaDon(List<String> mon) {
        String s = "";
        for (String m : mon) s += m + ", ";                         // nối chuỗi trong vòng lặp
        return s;
    }

    static int tinhDiem(int tien) { return tien / 10_000; }

    static String taoDon(int i) {
        List<String> mon = new ArrayList<>();
        for (int k = 0; k < 200; k++) mon.add("món-" + k);
        if (!emailHopLe("khach" + i + "@quan.vn")) throw new IllegalStateException();
        return moTaDon(mon) + tinhDiem(i * 1_000);
    }

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        long tong = 0;
        for (int i = 0; i < 30_000; i++) tong += taoDon(i).length();
        System.out.printf("30000 đơn trong %d ms (%d)%n", (System.nanoTime() - t0) / 1_000_000, tong);
    }
}
