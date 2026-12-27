import java.lang.annotation.*;

public class KeThua {
    @Retention(RetentionPolicy.RUNTIME) @interface KhongInherited {}
    @Retention(RetentionPolicy.RUNTIME) @Inherited @interface CoInherited {}

    @KhongInherited @CoInherited static class Cha {}
    static class Con extends Cha {}

    @CoInherited interface GiaoDien {}
    static class CaiDat implements GiaoDien {}

    public static void main(String[] args) {
        System.out.println("Con thấy @KhongInherited của Cha?       " + Con.class.isAnnotationPresent(KhongInherited.class));
        System.out.println("Con thấy @CoInherited của Cha?          " + Con.class.isAnnotationPresent(CoInherited.class));
        System.out.println("CaiDat thấy @CoInherited của interface? " + CaiDat.class.isAnnotationPresent(CoInherited.class));
    }
}
