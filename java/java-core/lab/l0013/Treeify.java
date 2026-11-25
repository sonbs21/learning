import java.util.HashMap;

public class Treeify {
    public static void main(String[] args) throws Exception {
        System.out.println("=== A. new HashMap<>() (16 ngăn) ===");
        HashMap<KeyTrung, Integer> a = new HashMap<>();
        for (int i = 1; i <= 11; i++) { a.put(new KeyTrung(i), i); System.out.printf("put #%-2d → %s%n", i, Soi.ngan(a, new KeyTrung(i))); }

        System.out.println("=== B. new HashMap<>(64) (đã có 64 ngăn từ đầu) ===");
        HashMap<KeyTrung, Integer> b = new HashMap<>(64);
        for (int i = 1; i <= 9; i++) { b.put(new KeyTrung(i), i); if (i >= 7) System.out.printf("put #%-2d → %s%n", i, Soi.ngan(b, new KeyTrung(i))); }
    }
}
