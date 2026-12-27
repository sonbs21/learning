public class ThanhToanDemo {
    sealed interface ThanhToan permits TienMat, The, ViDienTu { }
    record TienMat(long soTien) implements ThanhToan { }
    record The(long soTien, String nganHang) implements ThanhToan { }
    record ViDienTu(long soTien, String vi) implements ThanhToan { }

    static long phi(ThanhToan t) {
        return switch (t) {
            case TienMat tm -> 0;
            case The(long tien, String nh) when nh.equals("VCB") -> 0;     // guard: điều kiện thêm
            case The(long tien, String nh) -> tien * 2 / 100;              // record pattern: bóc field
            case ViDienTu v -> v.soTien() / 100;
        };                                                                  // không cần default
    }

    public static void main(String[] args) {
        ThanhToan[] ds = { new TienMat(50000), new The(100000, "VCB"), new The(100000, "ACB"), new ViDienTu(80000, "MoMo") };
        for (ThanhToan t : ds) System.out.println(t + " → phí " + phi(t));
    }
}
