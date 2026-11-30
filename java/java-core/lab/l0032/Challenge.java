import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

// Thử thách bài 32: sửa MỘT method goiDoiTac cho tới khi mọi dòng in ra "ĐẠT".
// KHÔNG sửa main, kiemTra, DoiTac.
public class Challenge {
    static final Semaphore VE = new Semaphore(DoiTac.GIOI_HAN);

    // TODO: tối đa 3 lời gọi cùng lúc; vé phải được trả kể cả khi đối tác ném lỗi.
    static String goiDoiTac(String don) throws InterruptedException {
        VE.acquire();
        String kq = DoiTac.datShipper(don);
        VE.release();
        return kq;
    }

    public static void main(String[] args) {
        AtomicInteger daXuLy = new AtomicInteger();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 20; i++) {
                String don = "D" + (i < 10 ? "0" : "") + i;
                pool.submit(() -> {
                    try { goiDoiTac(don); } catch (Exception bo) { }
                    daXuLy.incrementAndGet();
                });
            }
            Thread.sleep(3_000);                            // chờ tối đa 3 giây
            kiemTra("không lời gọi nào bị 429", DoiTac.biTuChoi.get() == 0);
            kiemTra("xử lý hết 20 đơn trong 3 giây (được " + daXuLy.get() + ")", daXuLy.get() == 20);
            kiemTra("trả đủ 3 vé về (còn " + VE.availablePermits() + ")", VE.availablePermits() == 3);
            pool.shutdownNow();
        } catch (InterruptedException e) { }
    }

    static void kiemTra(String ten, boolean dat) {
        System.out.println((dat ? "ĐẠT     " : "CHƯA ĐẠT") + "  " + ten);
    }
}
