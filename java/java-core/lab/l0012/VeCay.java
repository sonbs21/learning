import java.lang.reflect.Field;
import java.util.TreeMap;

// Vẽ cây đỏ-đen bên trong TreeMap sau mỗi lần chèn (in nghiêng: gốc bên trái, nhánh phải ở trên).
public class VeCay {
    static Object f(Object o, String name) throws Exception {
        Class<?> c = o.getClass();
        Field fl = (o instanceof TreeMap) ? TreeMap.class.getDeclaredField(name) : c.getDeclaredField(name);
        fl.setAccessible(true); return fl.get(o);
    }
    static void ve(Object node, String le) throws Exception {
        if (node == null) return;
        ve(f(node, "right"), le + "        ");
        boolean den = (Boolean) f(node, "color");                // trong TreeMap: BLACK = true
        System.out.println(le + f(node, "key") + (den ? " (đen)" : " (ĐỎ)"));
        ve(f(node, "left"), le + "        ");
    }
    public static void main(String[] args) throws Exception {
        TreeMap<Integer, String> m = new TreeMap<>();
        for (int k = 1; k <= 7; k++) {
            m.put(k, "x");
            if (k == 3 || k == 7) { System.out.println("--- sau khi chèn 1.." + k + " ---"); ve(f(m, "root"), ""); }
        }
    }
}
