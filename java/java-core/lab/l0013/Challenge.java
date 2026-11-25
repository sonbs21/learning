import java.util.HashMap;

// Thử thách bài 13: đoán trước rồi mới chạy.
// Map tạo với 32 ngăn, mọi key có cùng hashCode. Ở lần put thứ mấy ngăn thành TreeNode? Bảng lúc đó có mấy ngăn?
public class Challenge {
    public static void main(String[] args) throws Exception {
        HashMap<KeyTrung, Integer> m = new HashMap<>(32);
        for (int i = 1; i <= 12; i++) {
            m.put(new KeyTrung(i), i);
            System.out.printf("put #%-2d → %s%n", i, Soi.ngan(m, new KeyTrung(i)));
        }
    }
}
