import java.util.*;

public class EnumDemo {
    enum TrangThai {
        MOI("Mới đặt"), DANG_PHA("Đang pha"), XONG("Pha xong"), DA_GIAO("Đã giao");

        private final String nhan;
        TrangThai(String nhan) { this.nhan = nhan; }
        String nhan() { return nhan; }

        TrangThai tiepTheo() {                           // enum có method riêng
            return this == DA_GIAO ? DA_GIAO : values()[ordinal() + 1];
        }
    }

    public static void main(String[] args) {
        TrangThai t = TrangThai.valueOf("DANG_PHA");
        System.out.println(t + " / " + t.nhan() + " / tiếp theo: " + t.tiepTheo());
        System.out.println("== an toàn: " + (t == TrangThai.DANG_PHA));

        List<TrangThai> donHomNay = List.of(TrangThai.XONG, TrangThai.MOI, TrangThai.XONG, TrangThai.DA_GIAO, TrangThai.MOI, TrangThai.XONG);
        Map<TrangThai, Integer> dem = new EnumMap<>(TrangThai.class);
        for (TrangThai s : donHomNay) dem.merge(s, 1, Integer::sum);
        System.out.println("EnumMap: " + dem);
        try { TrangThai.valueOf("HUY"); } catch (IllegalArgumentException e) { System.out.println("valueOf(\"HUY\") → " + e.getMessage()); }
    }
}
