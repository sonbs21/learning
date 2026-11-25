// Cách làm TRƯỚC khi có enum (Java 1.4): dùng hằng số int.
public class HangSoInt {
    static final int MOI = 0, DANG_PHA = 1, XONG = 2, DA_GIAO = 3;
    static final int SIZE_NHO = 0, SIZE_LON = 1;            // một nhóm hằng khác, cũng là int

    static void capNhat(String ma, int trangThai) {
        System.out.println(ma + " → trạng thái " + trangThai);
    }

    public static void main(String[] args) {
        capNhat("D01", DANG_PHA);    // đúng
        capNhat("D02", 99);          // 99 là trạng thái gì? compiler vẫn cho qua
        capNhat("D03", SIZE_LON);    // nhầm nhóm hằng: compiler vẫn cho qua
    }
}
