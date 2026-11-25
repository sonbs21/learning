import java.util.HashMap;

// Ngăn đã là cây, rồi bảng nhân đôi: ngăn bị tách làm hai, mỗi nửa ≤ 6 phần tử thì quay về danh sách.
public class Untreeify {
    record K(int h) { @Override public int hashCode() { return h; } }

    public static void main(String[] args) throws Exception {
        HashMap<Object, Integer> m = new HashMap<>(64);
        for (int k = 0; k <= 10; k++) m.put(new K(5 + 64 * k), k);      // hash 5, 69, 133... → cùng ngăn 5 khi có 64 ngăn
        System.out.println("Trước : " + Soi.ngan(m, new K(5)));

        for (int i = 0; m.size() < 60; i++) m.put("x" + i, i);           // thêm key khác để bảng phải nhân đôi
        System.out.println("Sau   : " + Soi.ngan(m, new K(5)));
        System.out.println("Sau   : " + Soi.ngan(m, new K(69)));
    }
}
