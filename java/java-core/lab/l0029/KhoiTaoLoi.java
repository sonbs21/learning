// NoClassDefFoundError dù file .class VẪN CÒN: khối static ném lỗi ở lần đầu.
public class KhoiTaoLoi {
    static class CauHinh {
        static final int SO_BAN = Integer.parseInt("mười");   // đọc cấu hình sai
    }

    public static void main(String[] args) {
        for (int lan = 1; lan <= 2; lan++) {
            try {
                System.out.println(CauHinh.SO_BAN);
            } catch (Throwable t) {
                System.out.println("lần " + lan + ": " + t);
            }
        }
    }
}
