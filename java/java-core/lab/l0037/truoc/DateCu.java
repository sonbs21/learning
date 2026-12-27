import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

// "Bệnh": java.util.Date và SimpleDateFormat (trước Java 8).
public class DateCu {
    static final SimpleDateFormat DINH_DANG = new SimpleDateFormat("dd/MM/yyyy");   // dùng chung, như hay thấy

    public static void main(String[] args) throws Exception {
        @SuppressWarnings("deprecation")
        Date ngay = new Date(2026, 11, 27);                    // tưởng là 27/11/2026
        System.out.println("1) new Date(2026, 11, 27) = " + DINH_DANG.format(ngay));

        Date han = DINH_DANG.parse("30/11/2026");
        Date banSao = han;                                      // "lấy ra" hạn thanh toán
        banSao.setTime(banSao.getTime() + 7L * 24 * 3600 * 1000); // ai đó cộng 7 ngày lên bản "của mình"
        System.out.println("2) hạn gốc giờ là          = " + DINH_DANG.format(han));

        AtomicInteger sai = new AtomicInteger(), loi = new AtomicInteger();
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            for (int i = 0; i < 4_000; i++) {
                pool.submit(() -> {
                    try {
                        if (!DINH_DANG.format(DINH_DANG.parse("27/11/2026")).equals("27/11/2026")) sai.incrementAndGet();
                    } catch (Exception e) { loi.incrementAndGet(); }
                });
            }
        }
        System.out.println("3) 4000 lần parse trên 4 thread: sai " + sai + ", ném lỗi " + loi);
    }
}
