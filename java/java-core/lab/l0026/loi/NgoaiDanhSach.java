public class NgoaiDanhSach {
    sealed interface ThanhToan permits TienMat { }
    record TienMat(long soTien) implements ThanhToan { }
    record Bitcoin(double btc) implements ThanhToan { }  // không có trong permits
}
