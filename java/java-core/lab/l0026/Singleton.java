import java.lang.reflect.Constructor;

public class Singleton {
    static class CauHinhClass {                          // singleton kiểu cũ
        static final CauHinhClass INSTANCE = new CauHinhClass();
        private CauHinhClass() { }
    }

    enum CauHinhEnum { INSTANCE }                        // singleton bằng enum

    public static void main(String[] args) throws Exception {
        Constructor<CauHinhClass> c1 = CauHinhClass.class.getDeclaredConstructor();
        c1.setAccessible(true);                          // phá private (bài 17)
        CauHinhClass ban2 = c1.newInstance();
        System.out.println("Class: bản thứ hai khác bản gốc? " + (ban2 != CauHinhClass.INSTANCE));

        Constructor<CauHinhEnum> c2 = CauHinhEnum.class.getDeclaredConstructor(String.class, int.class);
        c2.setAccessible(true);
        try { c2.newInstance("INSTANCE_2", 1); }
        catch (IllegalArgumentException e) { System.out.println("Enum: " + e.getMessage()); }
    }
}
