// TRƯỚC khi có sealed: interface thường, ai cũng implements được.
public class TruocSealed {
    interface ThanhToan { long soTien(); }
    record TienMat(long soTien) implements ThanhToan { }
    record The(long soTien, String nganHang) implements ThanhToan { }

    // Một đồng nghiệp thêm loại mới ở file khác, không biết hàm phi() tồn tại:
    record ViDienTu(long soTien, String vi) implements ThanhToan { }

    static long phi(ThanhToan t) {
        if (t instanceof TienMat) {
            return 0;
        } else if (t instanceof The) {
            The th = (The) t;                       // phải tự ép kiểu
            return th.soTien() * 2 / 100;
        } else {
            throw new IllegalStateException("Không biết loại thanh toán: " + t);
        }
    }

    public static void main(String[] args) {
        System.out.println("Thẻ: phí " + phi(new The(100000, "ACB")));
        System.out.println("Ví: phí " + phi(new ViDienTu(80000, "MoMo")));   // biên dịch OK, nổ lúc chạy
    }
}
