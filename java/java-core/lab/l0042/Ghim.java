import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

// 500 việc, mỗi việc giữ khoá CỦA RIÊNG NÓ (không tranh chấp ai) rồi chờ I/O 100 ms.
public class Ghim {
    static final int SO_VIEC = 500;

    public static void main(String[] args) throws Exception {
        chay("synchronized ", () -> {
            Object khoa = new Object();
            synchronized (khoa) { ngu(100); }
        });
        chay("ReentrantLock", () -> {
            ReentrantLock khoa = new ReentrantLock();
            khoa.lock();
            try { ngu(100); } finally { khoa.unlock(); }
        });
    }

    static void chay(String ten, Runnable viec) {
        long batDau = System.nanoTime();
        try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < SO_VIEC; i++) ex.submit(viec);
        }
        System.out.printf("%s: %d việc, %d ms%n", ten, SO_VIEC, (System.nanoTime() - batDau) / 1_000_000);
    }

    static void ngu(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
