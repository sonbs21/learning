// "Thuốc": giấu field, chỉ cho thay đổi qua method nghiệp vụ có kiểm tra.
public class DongGoi {
    static class TheThanhVien {
        private static final int DONG_MOI_DIEM = 10_000;   // quy tắc nằm ở MỘT chỗ

        private final String chuThe;
        private int diem;                                  // luật: không bao giờ âm

        TheThanhVien(String chuThe) {
            if (chuThe == null || chuThe.isBlank())
                throw new IllegalArgumentException("thiếu tên chủ thẻ");
            this.chuThe = chuThe;
        }

        void tichDiem(int soTien) {
            if (soTien <= 0) throw new IllegalArgumentException("số tiền phải > 0: " + soTien);
            diem += soTien / DONG_MOI_DIEM;
        }

        void doiQua(int diemCan) {
            if (diemCan > diem)
                throw new IllegalStateException("không đủ điểm: có " + diem + ", cần " + diemCan);
            diem -= diemCan;
        }

        int diem() { return diem; }   // chỉ cho đọc, không có setDiem
    }

    public static void main(String[] args) {
        TheThanhVien t = new TheThanhVien("An");
        t.tichDiem(250_000);
        System.out.println("sau khi tích: " + t.diem());
        t.doiQua(10);
        System.out.println("sau khi đổi 10: " + t.diem());
        try {
            t.doiQua(50);
        } catch (IllegalStateException e) {
            System.out.println("Ném: " + e.getMessage());
        }
        System.out.println("cuối cùng: " + t.diem());
    }
}
