import java.util.*;

// Cách viết TRƯỚC khi có record: tự viết tay mọi thứ.
public class MonCu {
    static final class Mon {
        private final String ten;
        private final int gia;

        Mon(String ten, int gia) {
            if (gia < 0) throw new IllegalArgumentException("giá âm: " + gia);
            this.ten = ten;
            this.gia = gia;
        }

        String getTen() { return ten; }
        int getGia() { return gia; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Mon)) return false;
            Mon m = (Mon) o;
            return gia == m.gia && Objects.equals(ten, m.ten);
        }

        // Thử xoá method này rồi chạy lại: contains(b) thành false (bài 3).
        @Override public int hashCode() { return Objects.hash(ten, gia); }

        @Override public String toString() { return "Mon[ten=" + ten + ", gia=" + gia + "]"; }
    }

    public static void main(String[] args) {
        Mon a = new Mon("cà phê", 25000), b = new Mon("cà phê", 25000);
        System.out.println(a + " equals: " + a.equals(b) + ", contains(b): " + new HashSet<>(List.of(a)).contains(b));
    }
}
