import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;

// Ba mức "giữ": strong, soft, weak. Sau một lần GC, ai còn ai mất?
public class BaLoai {
    public static void main(String[] args) {
        byte[] manh = new byte[1024 * 1024];
        SoftReference<byte[]> mem = new SoftReference<>(new byte[1024 * 1024]);
        WeakReference<byte[]> yeu = new WeakReference<>(new byte[1024 * 1024]);

        System.gc();

        System.out.println("strong: " + (manh != null ? "còn" : "mất"));
        System.out.println("soft:   " + (mem.get() != null ? "còn" : "mất"));
        System.out.println("weak:   " + (yeu.get() != null ? "còn" : "mất"));
    }
}
