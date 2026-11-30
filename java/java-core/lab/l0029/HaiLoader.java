import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

// Cùng một file Plugin.class, nạp bằng HAI class loader → hai class KHÁC nhau.
public class HaiLoader {
    public static void main(String[] args) throws Exception {
        URL[] noi = { Path.of("plugin").toUri().toURL() };
        ClassLoader l1 = new URLClassLoader("loader-1", noi, null);   // cha = bootstrap
        ClassLoader l2 = new URLClassLoader("loader-2", noi, null);

        Class<?> c1 = l1.loadClass("Plugin");
        Class<?> c2 = l2.loadClass("Plugin");
        System.out.println("cùng tên:  " + c1.getName().equals(c2.getName()));
        System.out.println("c1 == c2:  " + (c1 == c2));

        Object p = c1.getDeclaredConstructor().newInstance();
        System.out.println("gọi được:  " + c1.getMethod("chao").invoke(p));
        try {
            c2.cast(p);
        } catch (ClassCastException e) {
            System.out.println("Ném: " + e.getMessage());
        }
    }
}
