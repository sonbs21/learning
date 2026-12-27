import java.lang.reflect.Field;

// Code thường (classpath) dùng reflection mở field private bên trong java.lang.String,
// kiểu mà nhiều thư viện cũ từng làm.
public class MoRuot {
    public static void main(String[] args) throws Exception {
        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true);
        byte[] ruot = (byte[]) value.get("Hà Nội");
        System.out.println("mở được! mảng bên trong dài " + ruot.length + " byte");
    }
}
