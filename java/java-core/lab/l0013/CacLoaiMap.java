import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// Treeify có xảy ra trong HashSet, LinkedHashMap, ConcurrentHashMap không? Đếm tới lần put nào thì ngăn thành cây.
public class CacLoaiMap {
    static Object f(Object o, Class<?> c, String n) throws Exception { Field x = c.getDeclaredField(n); x.setAccessible(true); return x.get(o); }

    static String kieuNgan(Object[] tab) {
        for (Object o : tab) if (o != null) return o.getClass().getSimpleName();
        return "-";
    }

    public static void main(String[] args) throws Exception {
        HashSet<KeyTrung> set = new HashSet<>(64);
        LinkedHashMap<KeyTrung, Integer> lhm = new LinkedHashMap<>(64);
        ConcurrentHashMap<KeyTrung, Integer> chm = new ConcurrentHashMap<>(64);
        String dauSet = null, dauLhm = null, dauChm = null;
        for (int i = 1; i <= 12; i++) {
            KeyTrung k = new KeyTrung(i);
            set.add(k); lhm.put(k, i); chm.put(k, i);
            HashMap<?, ?> inner = (HashMap<?, ?>) f(set, HashSet.class, "map");      // HashSet bên trong là một HashMap
            String ks = kieuNgan((Object[]) f(inner, HashMap.class, "table"));
            String kl = kieuNgan((Object[]) f(lhm, HashMap.class, "table"));
            String kc = kieuNgan((Object[]) f(chm, ConcurrentHashMap.class, "table"));
            if (dauSet == null && ks.equals("TreeNode")) { dauSet = ks; System.out.println("HashSet           : thành " + ks + " ở put #" + i); }
            if (dauLhm == null && kl.equals("TreeNode")) { dauLhm = kl; System.out.println("LinkedHashMap     : thành " + kl + " ở put #" + i); }
            if (dauChm == null && kc.equals("TreeBin"))  { dauChm = kc; System.out.println("ConcurrentHashMap : thành " + kc + " ở put #" + i); }
        }
        System.out.println("HashSet bên trong là: " + f(set, HashSet.class, "map").getClass().getName());
    }
}
