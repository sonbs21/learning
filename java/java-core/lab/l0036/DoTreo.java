import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

// Server giả lập: giữ một "cache" lớn còn sống (~400 MB) và liên tục thay phần tử.
// Một thread khác đo mỗi "request" nhỏ mất bao lâu. GC dừng app (stop-the-world) → request bị treo.
public class DoTreo {
    static final int SO_PHAN_TU = 2_000_000;
    static final Map<Integer, byte[]> CACHE = new HashMap<>();
    static volatile boolean chay = true;

    public static void main(String[] args) throws Exception {
        for (int i = 0; i < SO_PHAN_TU; i++) CACHE.put(i, new byte[200]);
        Thread ghi = new Thread(() -> {
            while (chay) {
                int k = ThreadLocalRandom.current().nextInt(SO_PHAN_TU);
                synchronized (CACHE) { CACHE.put(k, new byte[200]); }
            }
        });
        ghi.setDaemon(true);
        ghi.start();

        long cham = 0, tong = 0, soRequest = 0;
        long ketThuc = System.nanoTime() + 10_000_000_000L;          // đo trong 10 giây
        while (System.nanoTime() < ketThuc) {
            long t0 = System.nanoTime();
            byte[] tam = new byte[1024];                              // "request": việc rất nhỏ
            tam[0] = 1;
            Thread.sleep(1);
            long ms = (System.nanoTime() - t0) / 1_000_000 - 1;       // trừ 1 ms ngủ
            cham = Math.max(cham, ms);
            tong += ms; soRequest++;
        }
        chay = false;
        System.out.printf("%-10s request chậm nhất: %4d ms | số request: %d%n",
                tenGc(), cham, soRequest);
    }

    static String tenGc() {
        return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().get(0).getName().split(" ")[0];
    }
}
