import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

// Mỗi kiểu OutOfMemoryError ghi rõ vùng nhớ nào đầy, ngay sau dấu hai chấm.
public class BaKieuOom {
    public static void main(String[] args) {
        switch (args[0]) {
            case "heap" -> {
                List<byte[]> giu = new ArrayList<>();
                while (true) giu.add(new byte[1024 * 1024]);          // giữ mãi 1 MB mỗi vòng
            }
            case "mang" -> {
                int[] a = new int[Integer.MAX_VALUE];                 // mảng to hơn giới hạn của JVM
            }
            case "direct" -> {
                List<ByteBuffer> giu = new ArrayList<>();
                while (true) giu.add(ByteBuffer.allocateDirect(1024 * 1024));   // bộ nhớ NGOÀI heap
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
}
