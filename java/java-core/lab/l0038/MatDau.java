import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Một tên tiếng Việt, ghi ra file bằng UTF-8, rồi đọc lại bằng các bảng mã khác nhau.
public class MatDau {
    public static void main(String[] args) throws Exception {
        String ten = "Nguyễn Thị Hằng";
        byte[] utf8 = ten.getBytes(StandardCharsets.UTF_8);
        System.out.println("1) Số ký tự: " + ten.length() + ", số byte UTF-8: " + utf8.length);

        Path p = Path.of("khach.txt");
        Files.writeString(p, ten);                       // Files mặc định ghi UTF-8
        byte[] tuFile = Files.readAllBytes(p);

        System.out.println("2) Giải mã bằng UTF-8        : " + new String(tuFile, StandardCharsets.UTF_8));
        System.out.println("3) Giải mã bằng windows-1252 : " + new String(tuFile, Charset.forName("windows-1252")));
        System.out.println("4) Mã hoá bằng US-ASCII      : " + new String(ten.getBytes(StandardCharsets.US_ASCII), StandardCharsets.US_ASCII));
    }
}
