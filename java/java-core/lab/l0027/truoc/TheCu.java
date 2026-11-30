// "Bệnh" 1: field public, ai cũng sửa trực tiếp được.
public class TheCu {
    static class The {
        public String chuThe;
        public int diem;
    }

    public static void main(String[] args) {
        The t = new The();
        t.chuThe = "An";
        t.diem = 10;

        // Ba chỗ khác nhau trong project, do ba người viết:
        t.diem += 250_000 / 10_000;   // quầy thu ngân: tích điểm (10.000đ = 1 điểm)
        System.out.println("sau thu ngân:   " + t.diem);
        t.diem -= 50;                 // màn hình đổi quà: quên kiểm tra đủ điểm
        System.out.println("sau đổi quà:    " + t.diem);
        t.diem += 120_000 / 1_000;    // app khuyến mãi: chép nhầm quy đổi (1.000đ thay vì 10.000đ)
        System.out.println("sau khuyến mãi: " + t.diem);
    }
}
