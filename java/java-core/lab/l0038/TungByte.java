import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.InputStream;

// Đếm số dòng trong 20 MB đầu của don.csv: đọc từng byte có và không có buffer.
public class TungByte {
    static final long GIOI_HAN = 20_000_000;

    public static void main(String[] args) throws Exception {
        try (InputStream in = new FileInputStream("don.csv")) {
            do_("FileInputStream trần ", in);
        }
        try (InputStream in = new BufferedInputStream(new FileInputStream("don.csv"))) {
            do_("có BufferedInputStream", in);
        }
    }

    static void do_(String ten, InputStream in) throws Exception {
        long batDau = System.nanoTime();
        long dem = 0;
        for (long i = 0; i < GIOI_HAN; i++) if (in.read() == '\n') dem++;
        System.out.printf("%s: %d dòng, %d ms%n", ten, dem, (System.nanoTime() - batDau) / 1_000_000);
    }
}
