// "Bệnh": muốn biết ai đang đặt hàng ở tầng sâu nhất → phải truyền tham số qua MỌI tầng.
public class TruyenThamSo {
    static void controller(String nguoiDung) { service(nguoiDung, "cà phê"); }
    static void service(String nguoiDung, String mon) { repository(nguoiDung, mon); }   // service không cần, vẫn phải nhận
    static void repository(String nguoiDung, String mon) {
        System.out.println("lưu đơn '" + mon + "', người tạo: " + nguoiDung);
    }

    public static void main(String[] args) {
        controller("An");
    }
}
