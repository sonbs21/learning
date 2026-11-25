public class SwitchNull {
    enum Size { NHO, LON }

    public static void main(String[] args) {
        Size s = null;
        try {
            switch (s) { case NHO -> System.out.println("nhỏ"); case LON -> System.out.println("lớn"); }
        } catch (NullPointerException e) { System.out.println("switch cũ gặp null → NullPointerException"); }

        String kq = switch (s) {
            case null -> "chưa chọn size";                 // Java 21: xử lý null ngay trong switch
            case NHO -> "nhỏ";
            case LON -> "lớn";
        };
        System.out.println("switch Java 21: " + kq);
    }
}
