import java.io.Serializable;

public class DonHang implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String ma;
    private final long tien;

    public DonHang(String ma, long tien) {
        if (tien < 0) throw new IllegalArgumentException("tiền âm");
        this.ma = ma;
        this.tien = tien;
    }

    public long tien() { return tien; }
    @Override public String toString() { return "DonHang[" + ma + ", " + tien + "]"; }
}
