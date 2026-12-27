public class SaiTrangThai {
    enum TrangThai { MOI, DANG_PHA, XONG, DA_GIAO }

    static void capNhat(String ma, TrangThai t) { System.out.println(ma + " → " + t); }

    public static void main(String[] args) {
        capNhat("D01", TrangThai.DANG_PHA);
        capNhat("D02", 99);                  // int không phải TrangThai
    }
}
