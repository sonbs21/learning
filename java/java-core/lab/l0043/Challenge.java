import java.lang.annotation.*;
import java.util.List;

// Mini "component scan": class nào là thành phần, kể cả khi @ThanhPhan nằm sâu trong meta-annotation?
// Nhiệm vụ: CHỈ sửa laThanhPhan(...) cho tới khi cả 4 dòng là ĐẠT.
public class Challenge {
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @Documented
    @interface ThanhPhan {}

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @Documented @ThanhPhan
    @interface DichVu {}

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @Documented @DichVu
    @interface DichVuThanhToan {}          // hai tầng: @DichVuThanhToan → @DichVu → @ThanhPhan

    @ThanhPhan static class A {}
    @DichVu static class B {}
    @DichVuThanhToan static class C {}
    @Deprecated static class D {}

    static boolean laThanhPhan(Class<?> c) {
        return c.isAnnotationPresent(ThanhPhan.class);
    }

    // ---------------- phần kiểm tra, không cần sửa ----------------
    public static void main(String[] args) {
        record Ca(Class<?> c, boolean mongDoi) {}
        for (Ca ca : List.of(new Ca(A.class, true), new Ca(B.class, true), new Ca(C.class, true), new Ca(D.class, false))) {
            boolean ra;
            String loi = "";
            try { ra = laThanhPhan(ca.c()); }
            catch (Throwable t) { ra = !ca.mongDoi(); loi = " (" + t.getClass().getSimpleName() + ")"; }
            System.out.println((ra == ca.mongDoi() && loi.isEmpty() ? "ĐẠT       " : "CHƯA ĐẠT  ") + ca.c().getSimpleName() + " là thành phần? " + ca.mongDoi() + loi);
        }
    }
}
