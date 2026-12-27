// "Bệnh" 2: field private nhưng có getter + setter cho mọi field.
public class TheGetterSetter {
    static class The {
        private int diem;
        public int getDiem() { return diem; }
        public void setDiem(int diem) { this.diem = diem; }
    }

    public static void main(String[] args) {
        The t = new The();
        t.setDiem(10);
        t.setDiem(t.getDiem() - 50);   // vẫn quên kiểm tra đủ điểm
        System.out.println("còn " + t.getDiem() + " điểm");
    }
}
