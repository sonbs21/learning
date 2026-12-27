import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// "Thuốc": composition. DemSet CHỨA một Set, không LÀ một Set.
public class DemSetGop {
    static class DemSet<E> {
        private final Set<E> ben;                // object được chứa bên trong
        private int soLanThem = 0;

        DemSet(Set<E> ben) { this.ben = ben; }

        boolean add(E e) {
            soLanThem++;
            return ben.add(e);                   // chuyển tiếp (forwarding)
        }
        boolean addAll(Collection<? extends E> c) {
            soLanThem += c.size();
            return ben.addAll(c);                // HashSet gọi add() của NÓ, không phải của ta
        }
        boolean contains(Object o) { return ben.contains(o); }
        int soLanThem() { return soLanThem; }
        @Override public String toString() { return ben.toString(); }
    }

    public static void main(String[] args) {
        DemSet<String> a = new DemSet<>(new HashSet<>());
        a.addAll(List.of("cà phê", "trà", "bánh"));
        System.out.println("HashSet: đã thêm " + a.soLanThem());

        DemSet<String> b = new DemSet<>(new TreeSet<>());    // đổi ruột, không sửa DemSet
        b.addAll(List.of("trà", "bánh", "cà phê"));
        System.out.println("TreeSet: đã thêm " + b.soLanThem() + " " + b);
    }
}
