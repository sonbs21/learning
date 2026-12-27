import java.util.*;

public class NongCan {
    record Don(String ma, List<String> mon) { }

    record DonAnToan(String ma, List<String> mon) {
        DonAnToan { mon = List.copyOf(mon); }            // chép thành list không sửa được
    }

    public static void main(String[] args) {
        List<String> ds = new ArrayList<>(List.of("cà phê"));
        Don d = new Don("D01", ds);
        ds.add("trà sữa");                               // sửa list gốc bên ngoài
        d.mon().add("bánh mì");                          // sửa qua accessor
        System.out.println("Don:        " + d);

        List<String> ds2 = new ArrayList<>(List.of("cà phê"));
        DonAnToan d2 = new DonAnToan("D02", ds2);
        ds2.add("trà sữa");
        System.out.println("DonAnToan:  " + d2);
        try { d2.mon().add("bánh mì"); } catch (UnsupportedOperationException e) { System.out.println("d2.mon().add → " + e); }
    }
}
