import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class QuenRetention {
    @interface KhongGhi {}                                  // quên @Retention

    @Retention(RetentionPolicy.RUNTIME)
    @interface CoGhi {}

    @KhongGhi @CoGhi
    static class DichVu {}

    public static void main(String[] args) {
        System.out.println("@KhongGhi thấy lúc chạy? " + DichVu.class.isAnnotationPresent(KhongGhi.class));
        System.out.println("@CoGhi    thấy lúc chạy? " + DichVu.class.isAnnotationPresent(CoGhi.class));
    }
}
