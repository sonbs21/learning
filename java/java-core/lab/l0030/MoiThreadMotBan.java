// ThreadLocal: một biến, nhưng MỖI THREAD thấy giá trị riêng của mình.
public class MoiThreadMotBan {
    static final ThreadLocal<String> NGUOI_DUNG = new ThreadLocal<>();

    static void controller(String ten) {
        NGUOI_DUNG.set(ten);
        service("cà phê");
    }
    static void service(String mon) { repository(mon); }        // không còn tham số người dùng
    static void repository(String mon) {
        System.out.println(Thread.currentThread().getName() + ": lưu '" + mon + "', người tạo: " + NGUOI_DUNG.get());
    }

    public static void main(String[] args) throws Exception {
        Thread t1 = new Thread(() -> controller("An"), "thread-1");
        Thread t2 = new Thread(() -> controller("Bình"), "thread-2");
        t1.start(); t2.start();
        t1.join(); t2.join();
        System.out.println("main thấy: " + NGUOI_DUNG.get());
        Thread t3 = new Thread(() -> System.out.println("thread-3 (con của main) thấy: " + NGUOI_DUNG.get()), "thread-3");
        NGUOI_DUNG.set("Chi");
        t3.start(); t3.join();
    }
}
