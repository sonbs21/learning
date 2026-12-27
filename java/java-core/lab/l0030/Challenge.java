import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Thử thách bài 30: sửa MỘT method xuLyRequest cho tới khi mọi dòng in ra "ĐẠT".
// KHÔNG sửa main, kiemTra, hay class NguCanh.
public class Challenge {

    static class NguCanh {                                   // giống SecurityContextHolder thu nhỏ
        private static final ThreadLocal<String> NGUOI_DUNG = new ThreadLocal<>();
        static void dat(String ten) { NGUOI_DUNG.set(ten); }
        static String lay() { return NGUOI_DUNG.get(); }
        static void xoa() { NGUOI_DUNG.remove(); }
    }

    // TODO: request lỗi hay không, ngữ cảnh cũng phải được dọn.
    static String xuLyRequest(String nguoiDung, boolean gayLoi) {
        NguCanh.dat(nguoiDung);
        if (gayLoi) throw new IllegalStateException("lỗi khi xử lý đơn của " + nguoiDung);
        String kq = "đơn của " + NguCanh.lay();
        NguCanh.xoa();
        return kq;
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        List<String> ketQua = new ArrayList<>();
        pool.submit(() -> ketQua.add(xuLyRequest("An", false))).get();
        try { pool.submit(() -> xuLyRequest("Bình", true)).get(); } catch (Exception bo) { }
        String sauLoi = pool.submit(NguCanh::lay).get();
        pool.shutdown();

        kiemTra("request bình thường trả đúng: đơn của An", ketQua.equals(List.of("đơn của An")));
        kiemTra("sau request lỗi, thread không còn giữ \"Bình\"", sauLoi == null);
    }

    static void kiemTra(String ten, boolean dat) {
        System.out.println((dat ? "ĐẠT     " : "CHƯA ĐẠT") + "  " + ten);
    }
}
