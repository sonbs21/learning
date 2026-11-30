import java.nio.ByteBuffer;

// Deserialization tạo object mà KHÔNG gọi constructor, nên không có bước kiểm tra nào chạy.
public class KhongQuaConstructor {
    public static void main(String[] args) throws Exception {
        System.out.println("1) Tạo tài khoản bằng new:");
        byte[] du = Bytes.ghi(new TaiKhoan("An", 100));
        System.out.println("   ghi ra " + du.length + " byte, trong đó có chữ: " + new String(du, 0, du.length, "ISO-8859-1").replaceAll("[^A-Za-z]+", " ").trim());

        System.out.println("2) Đọc lại từ byte:");
        System.out.println("   được: " + Bytes.doc(du));

        System.out.println("3) Sửa 8 byte của số 100 thành -100 rồi đọc lại:");
        int viTri = timLong(du, 100);
        ByteBuffer.wrap(du).putLong(viTri, -100);
        System.out.println("   được: " + Bytes.doc(du));
    }

    static int timLong(byte[] du, long giaTri) {
        byte[] mau = ByteBuffer.allocate(8).putLong(giaTri).array();
        outer:
        for (int i = 0; i + 8 <= du.length; i++) {
            for (int j = 0; j < 8; j++) if (du[i + j] != mau[j]) continue outer;
            return i;
        }
        throw new IllegalStateException("không thấy");
    }
}
