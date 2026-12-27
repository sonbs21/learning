import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.Charset;

// Đọc khach.txt (UTF-8) bằng FileReader KHÔNG ghi charset: kết quả phụ thuộc máy chạy.
public class MoiTruong {
    public static void main(String[] args) throws Exception {
        try (BufferedReader r = new BufferedReader(new FileReader("khach.txt"))) {
            String doc = r.readLine();
            System.out.println("charset mac dinh: " + Charset.defaultCharset());
            System.out.println("doc ra dung ten? " + doc.equals("Nguyễn Thị Hằng") + " (" + doc.length() + " ky tu)");
        }
    }
}
