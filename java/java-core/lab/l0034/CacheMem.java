import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.List;

// Cache ảnh món (mỗi ảnh 1 MB), 200 ảnh, heap chỉ 64 MB.
public class CacheMem {
    public static void main(String[] args) {
        boolean dungSoft = args.length > 0 && args[0].equals("soft");
        List<Object> cache = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            byte[] anh = new byte[1024 * 1024];
            cache.add(dungSoft ? new SoftReference<>(anh) : anh);
        }
        long conSong = cache.stream()
                .filter(o -> !(o instanceof SoftReference<?> s) || s.get() != null)
                .count();
        System.out.println((dungSoft ? "soft" : "strong") + ": thêm 200 ảnh, còn giữ " + conSong);
    }
}
