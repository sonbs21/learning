import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

// "Thuốc": Semaphore có 3 "vé". Muốn gọi đối tác phải lấy vé; hết vé thì đứng chờ.
public class GioiHan {
    static final Semaphore VE = new Semaphore(DoiTac.GIOI_HAN);

    static String goiCoGioiHan(String don) throws InterruptedException {
        VE.acquire();                       // lấy 1 vé (chờ nếu hết)
        try {
            return DoiTac.datShipper(don);
        } finally {
            VE.release();                   // trả vé, kể cả khi lỗi
        }
    }

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 20; i++) {
                String don = "D" + (i < 10 ? "0" : "") + i;
                pool.submit(() -> { try { goiCoGioiHan(don); } catch (Exception bo) { } });
            }
        }
        DoiTac.inKetQua(t0);
        System.out.println("vé còn lại: " + VE.availablePermits());
    }
}
