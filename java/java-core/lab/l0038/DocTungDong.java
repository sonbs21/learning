import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;

// Đọc TỪNG DÒNG: trong bộ nhớ chỉ có một dòng (và một buffer 8 KB) mỗi lúc.
public class DocTungDong {
    public static void main(String[] args) throws Exception {
        long batDau = System.nanoTime();
        long tong = 0;
        try (BufferedReader r = Files.newBufferedReader(Path.of("don.csv"))) {
            String d;
            while ((d = r.readLine()) != null) tong += Long.parseLong(d.substring(d.lastIndexOf(',') + 1));
        }
        System.out.printf("tổng tiền: %d, %d ms%n", tong, (System.nanoTime() - batDau) / 1_000_000);
    }
}
