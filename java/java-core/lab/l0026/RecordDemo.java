import java.util.*;

public class RecordDemo {
    record Mon(String ten, int gia) {
        Mon {                                            // compact constructor: kiểm tra dữ liệu
            if (gia < 0) throw new IllegalArgumentException("giá âm: " + gia);
        }
    }

    public static void main(String[] args) {
        Mon a = new Mon("cà phê", 25000);
        Mon b = new Mon("cà phê", 25000);
        System.out.println(a);                           // toString tự sinh
        System.out.println("a.ten()     = " + a.ten());  // accessor: ten(), không phải getTen()
        System.out.println("a == b      = " + (a == b));
        System.out.println("a.equals(b) = " + a.equals(b));
        System.out.println("cùng hash   = " + (a.hashCode() == b.hashCode()));
        Set<Mon> menu = new HashSet<>(List.of(a));
        System.out.println("contains(b) = " + menu.contains(b));
        try { new Mon("lỗi", -1); } catch (IllegalArgumentException e) { System.out.println("Ném: " + e.getMessage()); }
    }
}
