import java.util.ArrayList;
import java.util.List;

// Bẫy: field private nhưng getter trả về CHÍNH object bên trong.
public class LoThamChieu {
    static class GioHang {
        private static final int TOI_DA = 3;
        private final List<String> mon = new ArrayList<>();

        void them(String m) {
            if (mon.size() >= TOI_DA) throw new IllegalStateException("tối đa " + TOI_DA + " món");
            mon.add(m);
        }
        List<String> monLo()  { return mon; }               // lộ tham chiếu
        List<String> monKin() { return List.copyOf(mon); }  // trả bản sao không sửa được
    }

    public static void main(String[] args) {
        GioHang g = new GioHang();
        g.them("cà phê");
        g.monLo().add("trà");
        g.monLo().add("bánh");
        g.monLo().add("nước cam");                  // vượt luật "tối đa 3", không ai chặn
        System.out.println("monLo:  " + g.monLo());
        try {
            g.monKin().add("sinh tố");
        } catch (UnsupportedOperationException e) {
            System.out.println("monKin().add → " + e);
        }
    }
}
