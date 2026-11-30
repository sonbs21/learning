import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

// Đơn đặt lúc 00:30 sáng 28/11 giờ Việt Nam. Server hỏi: "đơn này thuộc ngày nào?"
public class NgayCuaAi {
    public static void main(String[] args) {
        Instant luc = Instant.parse("2026-11-27T17:30:00Z");
        System.out.println("múi giờ của máy chủ : " + ZoneId.systemDefault());
        System.out.println("theo múi giờ máy chủ: " + LocalDate.ofInstant(luc, ZoneId.systemDefault()));
        System.out.println("theo giờ Việt Nam   : " + LocalDate.ofInstant(luc, ZoneId.of("Asia/Ho_Chi_Minh")));
    }
}
