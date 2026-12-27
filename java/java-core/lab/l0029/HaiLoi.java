// ClassNotFoundException: TỰ tìm class theo tên (chuỗi) và không thấy.
public class HaiLoi {
    public static void main(String[] args) {
        try {
            Class.forName("com.quan.KhongCo");
        } catch (ClassNotFoundException e) {
            System.out.println("Ném: " + e);
        }
    }
}
