import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;

// Tạo don.csv: 2 triệu dòng "id,khách,thành phố,tiền" (UTF-8, ~90 MB).
public class TaoFile {
    static final String[] THANH_PHO = {"Hà Nội", "Hồ Chí Minh", "Đà Nẵng", "Cần Thơ"};
    static final int SO_DONG = 2_000_000;

    public static void main(String[] args) throws Exception {
        try (BufferedWriter w = Files.newBufferedWriter(Path.of("don.csv"))) {
            for (int i = 0; i < SO_DONG; i++) {
                w.write(i + ",Khách hàng số " + i + "," + THANH_PHO[i % 4] + "," + tien(i));
                w.newLine();
            }
        }
        System.out.printf("đã tạo don.csv: %d dòng, %d MB%n", SO_DONG, Files.size(Path.of("don.csv")) / 1_000_000);
    }

    static long tien(int i) { return (i % 1000) * 1000L; }
}
