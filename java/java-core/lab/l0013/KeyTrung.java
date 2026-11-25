// Key cố tình có hashCode giống hệt nhau → mọi key rơi vào CÙNG một ngăn.
public record KeyTrung(int id) implements Comparable<KeyTrung> {
    @Override public int hashCode() { return 42; }
    @Override public int compareTo(KeyTrung o) { return Integer.compare(id, o.id); }
}
