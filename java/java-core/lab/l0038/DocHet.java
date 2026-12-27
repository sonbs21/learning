import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Cách hay gặp: đọc HẾT file vào một List rồi mới xử lý.
public class DocHet {
    public static void main(String[] args) throws Exception {
        long batDau = System.nanoTime();
        List<String> dong = Files.readAllLines(Path.of("don.csv"));
        long tong = 0;
        for (String d : dong) tong += Long.parseLong(d.substring(d.lastIndexOf(',') + 1));
        System.out.printf("tổng tiền: %d, %d ms%n", tong, (System.nanoTime() - batDau) / 1_000_000);
    }
}
