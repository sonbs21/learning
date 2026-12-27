import java.util.concurrent.atomic.AtomicInteger;

// API của đối tác giao hàng: chỉ chịu tối đa 3 yêu cầu CÙNG LÚC, quá thì trả 429.
public class DoiTac {
    static final int GIOI_HAN = 3;
    static final AtomicInteger dangXuLy = new AtomicInteger();
    static final AtomicInteger caoNhat = new AtomicInteger();
    static final AtomicInteger biTuChoi = new AtomicInteger();

    static String datShipper(String don) {
        int n = dangXuLy.incrementAndGet();
        caoNhat.accumulateAndGet(n, Math::max);
        try {
            if (n > GIOI_HAN) {
                biTuChoi.incrementAndGet();
                throw new IllegalStateException("429 Too Many Requests: " + don);
            }
            Thread.sleep(200);                       // gọi mạng ~200 ms
            if (don.endsWith("7")) throw new IllegalStateException("đối tác lỗi với " + don);
            return "shipper cho " + don;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } finally {
            dangXuLy.decrementAndGet();
        }
    }

    static void inKetQua(long t0) {
        System.out.printf("cùng lúc cao nhất: %d | bị từ chối (429): %d | mất %d ms%n",
                caoNhat.get(), biTuChoi.get(), (System.nanoTime() - t0) / 1_000_000);
    }
}
