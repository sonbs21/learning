// Tính tay từng bước: key "dung" rơi vào ngăn nào trong HashMap 16 ngăn?
public class TinhNgan {
    static String bit(int x) { return String.format("%32s", Integer.toBinaryString(x)).replace(' ', '0'); }

    public static void main(String[] args) {
        String key = args.length > 0 ? args[0] : "dung";
        int n = 16;

        int h = key.hashCode();                       // Bước 1: hashCode của key
        int tron = h ^ (h >>> 16);                    // Bước 2: trộn 16 bit cao xuống 16 bit thấp
        int ngan = (n - 1) & tron;                    // Bước 3: chỉ giữ 4 bit cuối (vì n - 1 = 15 = 1111)

        System.out.println("Bước 1  hashCode(\"" + key + "\") = " + h);
        System.out.println("        h          = " + bit(h));
        System.out.println("Bước 2  h >>> 16   = " + bit(h >>> 16));
        System.out.println("        h ^ (h>>>16)= " + bit(tron) + "  (= " + tron + ")");
        System.out.println("Bước 3  n - 1 = 15 = " + bit(n - 1));
        System.out.println("        & → ngăn   = " + bit(ngan) + "  (= " + ngan + ")");
        System.out.println("Kiểm tra: " + tron + " % 16 = " + (tron % 16));
    }
}
