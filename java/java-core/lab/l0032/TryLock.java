import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

// ReentrantLock.tryLock(thời hạn): không lấy được khoá thì BỎ CUỘC, nhả khoá đang giữ, thử lại.
// Cùng kịch bản deadlock của bài 15 (hai thread lấy hai khoá theo thứ tự ngược nhau).
public class TryLock {
    static final ReentrantLock KHO = new ReentrantLock();
    static final ReentrantLock QUY = new ReentrantLock();

    static void lamViec(String ten, ReentrantLock dau, ReentrantLock sau) throws InterruptedException {
        for (int lan = 1; ; lan++) {
            dau.lock();
            try {
                Thread.sleep(50);                                    // cố tình để hai thread chen nhau
                if (sau.tryLock(30, TimeUnit.MILLISECONDS)) {
                    try {
                        System.out.println(ten + ": xong ở lần thử " + lan);
                        return;
                    } finally { sau.unlock(); }
                }
                System.out.println(ten + ": lần " + lan + " không lấy được khoá thứ hai → nhả khoá, thử lại");
            } finally { dau.unlock(); }
            Thread.sleep((long) (Math.random() * 50));               // lùi lại một khoảng ngẫu nhiên
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread a = new Thread(() -> { try { lamViec("nhập-kho", KHO, QUY); } catch (InterruptedException e) { } });
        Thread b = new Thread(() -> { try { lamViec("thu-tiền", QUY, KHO); } catch (InterruptedException e) { } });
        a.start(); b.start();
        a.join(); b.join();
        System.out.println("cả hai đều xong, không deadlock");
    }
}
