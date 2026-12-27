import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

// CountDownLatch: main chờ 3 việc khởi động xong (đếm 3 → 0) rồi mới mở cửa nhận đơn.
public class ChoKhoiDong {
    public static void main(String[] args) throws InterruptedException {
        long t0 = System.nanoTime();
        CountDownLatch sanSang = new CountDownLatch(3);
        String[] viec = { "nạp menu:300", "kết nối DB:500", "làm nóng cache:200" };
        for (String v : viec) {
            String ten = v.split(":")[0];
            long ms = Long.parseLong(v.split(":")[1]);
            Thread.ofVirtual().start(() -> {
                try { Thread.sleep(ms); } catch (InterruptedException e) { return; }
                System.out.printf("  xong %-15s (%d ms) → còn %d%n", ten, (System.nanoTime() - t0) / 1_000_000, sanSang.getCount() - 1);
                sanSang.countDown();
            });
        }
        System.out.println("main: chờ...");
        boolean kipGio = sanSang.await(2, TimeUnit.SECONDS);
        System.out.printf("main: MỞ CỬA sau %d ms (kịp giờ: %s)%n", (System.nanoTime() - t0) / 1_000_000, kipGio);
    }
}
