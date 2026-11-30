// Ba "service" giả lập: mỗi lần gọi mất ~300 ms (như gọi HTTP/DB thật).
public class DichVu {
    static void cho(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    static String thongTinKhach(String id) { cho(300); return "An (" + id + ")"; }
    static int diemThuong(String id)       { cho(300); return 120; }
    static String goiYMon(String id)       { cho(300); return "bạc xỉu"; }
    static String goiYMonLoi(String id)    { cho(100); throw new IllegalStateException("service gợi ý sập"); }
}
