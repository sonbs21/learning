import java.util.HashMap;

// N key cùng hashCode. Đo thời gian get hết N key: key Comparable vs key KHÔNG Comparable.
public class CayCoGiup {
    public static void main(String[] args) {
        int N = 20_000;
        HashMap<KeyTrung, Integer> co = new HashMap<>();
        HashMap<KeyTrungKhongSoSanh, Integer> khong = new HashMap<>();
        for (int i = 0; i < N; i++) { co.put(new KeyTrung(i), i); khong.put(new KeyTrungKhongSoSanh(i), i); }

        for (int lan = 1; lan <= 3; lan++) {                              // chạy 3 lần cho JIT ấm máy (bài 8)
            long t0 = System.nanoTime();
            long s1 = 0; for (int i = 0; i < N; i++) s1 += co.get(new KeyTrung(i));
            long t1 = System.nanoTime();
            long s2 = 0; for (int i = 0; i < N; i++) s2 += khong.get(new KeyTrungKhongSoSanh(i));
            long t2 = System.nanoTime();
            System.out.printf("Lần %d: Comparable %4d ms | không Comparable %5d ms%n", lan, (t1 - t0) / 1_000_000, (t2 - t1) / 1_000_000);
        }
    }
}
