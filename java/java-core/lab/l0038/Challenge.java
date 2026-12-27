import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Thống kê đơn ở Hà Nội trong don.csv (tạo bằng: java TaoFile).
// Chạy: java -Xmx32m Challenge
// Nhiệm vụ: CHỈ sửa thongKe(...) cho tới khi in ĐẠT.
public class Challenge {
    record KetQua(long soDon, long tongTien) {}

    static KetQua thongKe(Path file, String thanhPho) throws Exception {
        String toanBo = Files.readString(file, StandardCharsets.ISO_8859_1);
        long soDon = 0, tong = 0;
        for (String dong : toanBo.split("\n")) {
            String[] cot = dong.split(",");
            if (cot[2].equals(thanhPho)) {
                soDon++;
                tong += Long.parseLong(cot[3]);
            }
        }
        return new KetQua(soDon, tong);
    }

    // ---------------- phần kiểm tra, không cần sửa ----------------
    public static void main(String[] args) throws Exception {
        KetQua mongDoi = dapAn();
        KetQua ra = thongKe(Path.of("don.csv"), "Hà Nội");
        System.out.println("ra      : " + ra);
        System.out.println("mong đợi: " + mongDoi);
        System.out.println(ra.equals(mongDoi) ? "ĐẠT" : "CHƯA ĐẠT");
    }

    static KetQua dapAn() {   // tính lại từ công thức của TaoFile, không đọc file
        long soDon = 0, tong = 0;
        for (int i = 0; i < TaoFile.SO_DONG; i += 4) { soDon++; tong += TaoFile.tien(i); }
        return new KetQua(soDon, tong);
    }
}
