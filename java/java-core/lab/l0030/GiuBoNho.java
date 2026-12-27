import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Bẫy 2: thread trong pool sống mãi → giá trị ThreadLocal không remove() cũng sống mãi.
public class GiuBoNho {
    static final ThreadLocal<byte[]> BO_DEM = new ThreadLocal<>();
    static final int MB = 1024 * 1024;

    public static void main(String[] args) throws Exception {
        boolean donDep = args.length > 0 && args[0].equals("remove");
        ExecutorService pool = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 4; i++) {
            pool.submit(() -> {
                BO_DEM.set(new byte[20 * MB]);          // bộ đệm 20 MB cho một request
                try {
                    // ... xử lý request ...
                } finally {
                    if (donDep) BO_DEM.remove();
                }
            }).get();
        }
        System.gc();
        Runtime r = Runtime.getRuntime();
        System.out.printf("remove=%s → heap đang dùng sau GC: %d MB (pool vẫn sống)%n",
                donDep, (r.totalMemory() - r.freeMemory()) / MB);
        pool.shutdown();
    }
}
