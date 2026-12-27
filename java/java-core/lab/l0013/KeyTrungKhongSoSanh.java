// Giống KeyTrung nhưng KHÔNG implements Comparable.
public record KeyTrungKhongSoSanh(int id) {
    @Override public int hashCode() { return 42; }
}
