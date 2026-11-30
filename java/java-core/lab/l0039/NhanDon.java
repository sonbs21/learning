import java.io.*;

// "Server" nhận byte từ mạng và đọc ra DonHang. Kẻ tấn công gửi object khác.
public class NhanDon {
    public static void main(String[] args) throws Exception {
        byte[] tuKeTanCong = Bytes.ghi(new VoHai());

        System.out.println("1) Không lọc:");
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(tuKeTanCong))) {
            DonHang d = (DonHang) in.readObject();
            System.out.println("   nhận đơn " + d);
        } catch (ClassCastException e) {
            System.out.println("   ClassCastException, nhưng đã quá muộn");
        }

        VoHai.daChay = false;
        System.out.println("2) Có ObjectInputFilter, chỉ cho DonHang:");
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(tuKeTanCong))) {
            in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("DonHang;!*"));
            DonHang d = (DonHang) in.readObject();
            System.out.println("   nhận đơn " + d);
        } catch (InvalidClassException e) {
            System.out.println("   " + e.getMessage() + ", VoHai đã chạy? " + VoHai.daChay);
        }

        System.out.println("3) Đơn hợp lệ qua cùng bộ lọc:");
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(Bytes.ghi(new DonHang("D1", 50_000))))) {
            in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("DonHang;!*"));
            System.out.println("   nhận đơn " + in.readObject());
        }
    }
}
