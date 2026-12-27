import java.lang.annotation.*;

// Bắt chước Spring: @DichVu được "dán" @ThanhPhan, giống @Service được dán @Component.
public class MetaAnnotation {
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
    @interface ThanhPhan {}

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
    @ThanhPhan
    @interface DichVu {}

    @DichVu
    static class DonHangService {}

    public static void main(String[] args) {
        Class<?> c = DonHangService.class;
        System.out.println("isAnnotationPresent(ThanhPhan)        : " + c.isAnnotationPresent(ThanhPhan.class));
        for (Annotation a : c.getAnnotations()) {
            System.out.println("annotation trên class                 : @" + a.annotationType().getSimpleName());
            System.out.println("  ... và trên chính annotation đó có  : @" + a.annotationType().getAnnotation(ThanhPhan.class).annotationType().getSimpleName());
        }
    }
}
