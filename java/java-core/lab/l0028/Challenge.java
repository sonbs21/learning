import java.util.ArrayList;
import java.util.List;

// Thử thách bài 28: viết lại DemList bằng COMPOSITION để mọi dòng in ra "ĐẠT".
// Chỉ sửa bên trong DemList. KHÔNG sửa main và các hàm phía dưới.
public class Challenge {

    // Đang dùng kế thừa. Thử đoán: dòng nào CHƯA ĐẠT, vì sao? Rồi mới chạy.
    static class DemList<E> extends ArrayList<E> {
        private int soLanThem = 0;

        @Override public boolean add(E e) {
            soLanThem++;
            return super.add(e);
        }
        int soLanThem() { return soLanThem; }
    }

    public static void main(String[] args) {
        DemList<String> l = new DemList<>();
        l.add("cà phê");
        l.addAll(List.of("trà", "bánh"));
        kiemTra("đếm đúng 3 lần thêm", l.soLanThem() == 3);
        kiemTra("không còn kế thừa ArrayList", !(((Object) l) instanceof ArrayList));
        kiemTra("vẫn đọc được phần tử: get(1) = trà", "trà".equals(l.get(1)));
        kiemTra("size() = 3", l.size() == 3);
    }

    static void kiemTra(String ten, boolean dat) {
        System.out.println((dat ? "ĐẠT     " : "CHƯA ĐẠT") + "  " + ten);
    }
}
