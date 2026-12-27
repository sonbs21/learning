import java.io.*;
import java.nio.ByteBuffer;

// Endpoint "nhận đơn" đọc DonHang từ byte gửi lên.
// Nhiệm vụ: CHỈ sửa nhanDon(...) cho tới khi cả 3 dòng là ĐẠT.
public class Challenge {

    static DonHang nhanDon(byte[] du) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(du))) {
            return (DonHang) in.readObject();
        }
    }

    // ---------------- phần kiểm tra, không cần sửa ----------------
    public static void main(String[] args) throws Exception {
        kiemTra("đơn hợp lệ được nhận", Bytes.ghi(new DonHang("D1", 50_000)), true);
        kiemTra("object VoHai bị từ chối, readObject của nó không chạy", Bytes.ghi(new VoHai()), false);
        kiemTra("đơn bị sửa byte thành tiền âm bị từ chối", donTienAm(), false);
    }

    static void kiemTra(String ten, byte[] du, boolean phaiNhan) {
        VoHai.daChay = false;
        boolean nhan;
        try { nhanDon(du); nhan = true; } catch (Exception e) { nhan = false; }
        boolean dat = nhan == phaiNhan && !VoHai.daChay;
        System.out.println((dat ? "ĐẠT       " : "CHƯA ĐẠT  ") + ten);
    }

    static byte[] donTienAm() throws IOException {
        byte[] du = Bytes.ghi(new DonHang("D2", 100));
        ByteBuffer.wrap(du).putLong(KhongQuaConstructor.timLong(du, 100), -100);
        return du;
    }
}
