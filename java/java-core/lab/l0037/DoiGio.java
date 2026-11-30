import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// Paris chuyển sang giờ mùa hè đêm 28 → 29/3/2026 (đồng hồ nhảy từ 02:00 lên 03:00).
// Lịch nhắc "mỗi ngày lúc 10:00": cộng 1 ngày hay cộng 24 giờ?
public class DoiGio {
    public static void main(String[] args) {
        ZonedDateTime nhac = ZonedDateTime.of(LocalDateTime.of(2026, 3, 28, 10, 0), ZoneId.of("Europe/Paris"));
        System.out.println("bắt đầu        : " + nhac);
        System.out.println("+ Period 1 ngày: " + nhac.plus(Period.ofDays(1)));
        System.out.println("+ Duration 24h : " + nhac.plus(Duration.ofHours(24)));
        System.out.println("thực tế cách   : " + Duration.between(nhac, nhac.plus(Period.ofDays(1))).toHours() + " giờ");
    }
}
