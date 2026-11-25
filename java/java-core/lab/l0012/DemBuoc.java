import java.lang.reflect.Field;
import java.util.*;

// Đếm số bước để tìm phần tử CUỐI CÙNG trong 3 cấu trúc, mỗi cấu trúc có N phần tử.
public class DemBuoc {
    // ---- 1. Danh sách liên kết ----
    static class LNode { int key; LNode next; LNode(int k) { key = k; } }

    // ---- 2. Cây nhị phân tìm kiếm KHÔNG tự cân bằng ----
    static class TNode { int key; TNode left, right; TNode(int k) { key = k; } }
    static TNode chen(TNode root, int k) {
        TNode moi = new TNode(k);
        if (root == null) return moi;
        TNode p = root;
        while (true) {                                  // nhỏ hơn đi trái, lớn hơn đi phải
            if (k < p.key) { if (p.left == null) { p.left = moi; break; } p = p.left; }
            else           { if (p.right == null) { p.right = moi; break; } p = p.right; }
        }
        return root;
    }
    static int buocTimCay(TNode root, int k) {
        int buoc = 0;
        for (TNode p = root; p != null; p = k < p.key ? p.left : p.right) { buoc++; if (p.key == k) break; }
        return buoc;
    }

    // ---- 3. TreeMap của JDK (cây đỏ-đen): đếm bước bằng cách đi theo field left/right ----
    static int buocTimTreeMap(TreeMap<Integer, ?> m, int k) throws Exception {
        Object p = field(m, TreeMap.class, "root");
        int buoc = 0;
        while (p != null) {
            buoc++;
            int key = (Integer) field(p, p.getClass(), "key");
            if (key == k) break;
            p = field(p, p.getClass(), k < key ? "left" : "right");
        }
        return buoc;
    }
    static Object field(Object o, Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(o);
    }

    public static void main(String[] args) throws Exception {
        int N = 10_000;
        List<Integer> tangDan = new ArrayList<>();
        for (int i = 1; i <= N; i++) tangDan.add(i);
        List<Integer> ngauNhien = new ArrayList<>(tangDan);
        Collections.shuffle(ngauNhien, new Random(42));

        LNode dau = null, cuoi = null;
        for (int k : tangDan) { LNode n = new LNode(k); if (dau == null) dau = n; else cuoi.next = n; cuoi = n; }
        int buocList = 0;
        for (LNode p = dau; p != null; p = p.next) { buocList++; if (p.key == N) break; }

        TNode cayNgauNhien = null; for (int k : ngauNhien) cayNgauNhien = chen(cayNgauNhien, k);
        TNode cayTangDan = null;   for (int k : tangDan)   cayTangDan = chen(cayTangDan, k);

        TreeMap<Integer, Boolean> rb = new TreeMap<>();
        for (int k : tangDan) rb.put(k, true);

        System.out.println("N = " + N + ", tìm phần tử " + N);
        System.out.println("Danh sách liên kết                 : " + buocList + " bước");
        System.out.println("Cây thường, chèn ngẫu nhiên         : " + buocTimCay(cayNgauNhien, N) + " bước");
        System.out.println("Cây thường, chèn theo thứ tự tăng   : " + buocTimCay(cayTangDan, N) + " bước");
        System.out.println("TreeMap (đỏ-đen), chèn thứ tự tăng  : " + buocTimTreeMap(rb, N) + " bước");
    }
}
