import java.io.Serializable;

public class TaiKhoan implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String chuSoHuu;
    private final long soDu;

    public TaiKhoan(String chuSoHuu, long soDu) {
        System.out.println("   (constructor TaiKhoan chạy, kiểm tra soDu >= 0)");
        if (soDu < 0) throw new IllegalArgumentException("số dư âm");
        this.chuSoHuu = chuSoHuu;
        this.soDu = soDu;
    }

    @Override public String toString() { return chuSoHuu + ": " + soDu; }
}
