// Thử thách bài 24: thêm cách thanh toán ChuyenKhoan, để compiler chỉ chỗ cần sửa.
public class Challenge {
    sealed interface ThanhToan permits TienMat, The { }
    record TienMat(long soTien) implements ThanhToan { }
    record The(long soTien, String nganHang) implements ThanhToan { }

    static String moTa(ThanhToan t) {
        return switch (t) {
            case TienMat tm -> "Tiền mặt " + tm.soTien();
            case The th -> "Thẻ " + th.nganHang() + " " + th.soTien();
        };
    }

    public static void main(String[] args) {
        ThanhToan[] ds = { new TienMat(50000), new The(100000, "ACB") };
        for (ThanhToan t : ds) System.out.println(moTa(t));
    }
}
