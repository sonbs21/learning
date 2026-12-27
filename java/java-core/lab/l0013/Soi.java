import java.lang.reflect.Field;
import java.util.*;

// Công cụ soi bên trong HashMap/HashSet (reflection, cần --add-opens=java.base/java.util=ALL-UNNAMED)
public class Soi {
    static Object field(Object o, Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(o);
    }
    static Object[] table(HashMap<?, ?> m) throws Exception { return (Object[]) field(m, HashMap.class, "table"); }

    // Mô tả ngăn chứa key k: số ngăn của bảng, kiểu node, số phần tử trong ngăn
    static String ngan(HashMap<?, ?> m, Object k) throws Exception {
        Object[] tab = table(m);
        int h = k.hashCode(); h ^= (h >>> 16);
        int i = (tab.length - 1) & h;
        Object node = tab[i];
        int dem = 0;
        for (Object p = node; p != null; p = field(p, nodeClass(p), "next")) dem++;
        String kieu = node.getClass().getSimpleName();
        return "bảng " + tab.length + " ngăn, ngăn " + i + ": " + dem + " phần tử, kiểu node = " + kieu;
    }
    static Class<?> nodeClass(Object p) {          // field "next" khai báo ở HashMap.Node
        Class<?> c = p.getClass();
        while (!c.getName().equals("java.util.HashMap$Node")) c = c.getSuperclass();
        return c;
    }
}
