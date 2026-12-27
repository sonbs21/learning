import java.lang.reflect.Field;

// Đào sâu: private là luật của compiler/JVM, reflection vẫn mở được (bài 19).
public class PhaDongGoi {
    static class The { private int diem = 10; int diem() { return diem; } }

    public static void main(String[] args) throws Exception {
        The t = new The();
        Field f = The.class.getDeclaredField("diem");
        f.setAccessible(true);
        f.setInt(t, -999);
        System.out.println("diem = " + t.diem());
    }
}
