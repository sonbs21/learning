import java.util.Collection;
import java.util.HashSet;
import java.util.List;

// "Bệnh": kế thừa HashSet để đếm số phần tử đã từng thêm vào (Effective Java Item 18).
public class DemSetKeThua {
    static class DemSet<E> extends HashSet<E> {
        private int soLanThem = 0;

        @Override public boolean add(E e) {
            soLanThem++;
            return super.add(e);
        }
        @Override public boolean addAll(Collection<? extends E> c) {
            soLanThem += c.size();
            return super.addAll(c);
        }
        int soLanThem() { return soLanThem; }
    }

    public static void main(String[] args) {
        DemSet<String> s = new DemSet<>();
        s.addAll(List.of("cà phê", "trà", "bánh"));
        System.out.println("đã thêm: " + s.soLanThem());
    }
}
