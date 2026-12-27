import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Bẫy 1: thread pool dùng lại thread → giá trị ThreadLocal của request trước "lọt" sang request sau.
public class LotDuLieu {
    static final ThreadLocal<String> NGUOI_DUNG = new ThreadLocal<>();

    static void xuLy(String token, boolean donDep) {
        if (token != null) NGUOI_DUNG.set(token);       // request đăng nhập thì gán, khách vãng lai thì không
        try {
            String ai = NGUOI_DUNG.get();
            System.out.println(Thread.currentThread().getName() + " | token=" + token + " → xem đơn của: " + ai);
        } finally {
            if (donDep) NGUOI_DUNG.remove();
        }
    }

    public static void main(String[] args) throws Exception {
        for (boolean donDep : new boolean[] { false, true }) {
            System.out.println("== donDep = " + donDep);
            ExecutorService pool = Executors.newFixedThreadPool(1);   // 1 thread cho dễ thấy
            pool.submit(() -> xuLy("An", donDep)).get();
            pool.submit(() -> xuLy(null, donDep)).get();               // khách chưa đăng nhập
            pool.shutdown();
        }
    }
}
