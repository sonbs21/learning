public class ThieuCase {
    sealed interface ThanhToan permits TienMat, The, ViDienTu { }
    record TienMat(long soTien) implements ThanhToan { }
    record The(long soTien, String nganHang) implements ThanhToan { }
    record ViDienTu(long soTien, String vi) implements ThanhToan { }

    static long phi(ThanhToan t) {
        return switch (t) {                              // quên ViDienTu
            case TienMat tm -> 0;
            case The th -> th.soTien() * 2 / 100;
        };
    }
}
