import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

// Thử thách bài 37: chạy bằng   java -Duser.timezone=UTC Challenge
// Quán ở Việt Nam. Sửa MỘT method laDonHomNay cho tới khi mọi dòng in ra "ĐẠT",
// dù máy chủ đặt múi giờ nào. KHÔNG sửa main, kiemTra.
public class Challenge {

    // "Hôm nay" là theo lịch của quán (Việt Nam), không phải theo máy chủ.
    static boolean laDonHomNay(Instant taoLuc, Instant bayGio) {
        LocalDate ngayDon = LocalDate.ofInstant(taoLuc, ZoneId.systemDefault());
        LocalDate homNay = LocalDate.ofInstant(bayGio, ZoneId.systemDefault());
        return ngayDon.equals(homNay);
    }

    public static void main(String[] args) {
        Instant bayGio = Instant.parse("2026-11-28T03:00:00Z");                  // 10:00 sáng 28/11 giờ VN
        kiemTra("đơn 00:30 sáng 28/11 (VN) là đơn hôm nay",
                laDonHomNay(Instant.parse("2026-11-27T17:30:00Z"), bayGio));
        kiemTra("đơn 23:30 tối 27/11 (VN) KHÔNG phải đơn hôm nay",
                !laDonHomNay(Instant.parse("2026-11-27T16:30:00Z"), bayGio));
        kiemTra("đơn 09:00 sáng 28/11 (VN) là đơn hôm nay",
                laDonHomNay(Instant.parse("2026-11-28T02:00:00Z"), bayGio));
    }

    static void kiemTra(String ten, boolean dat) {
        System.out.println((dat ? "ĐẠT     " : "CHƯA ĐẠT") + "  " + ten);
    }
}
