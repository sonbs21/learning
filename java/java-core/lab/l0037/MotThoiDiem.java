import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// Cùng MỘT thời điểm thật, bốn cách biểu diễn.
public class MotThoiDiem {
    public static void main(String[] args) {
        Instant luc = Instant.parse("2026-11-27T17:30:00Z");                 // khách bấm "đặt hàng"
        ZoneId vn = ZoneId.of("Asia/Ho_Chi_Minh");

        System.out.println("Instant        " + luc);
        System.out.println("ZonedDateTime  " + luc.atZone(vn));
        System.out.println("OffsetDateTime " + luc.atOffset(vn.getRules().getOffset(luc)));
        System.out.println("LocalDateTime  " + LocalDateTime.ofInstant(luc, vn) + "   ← mất thông tin múi giờ");
        System.out.println("Ở Paris        " + luc.atZone(ZoneId.of("Europe/Paris")));
    }
}
