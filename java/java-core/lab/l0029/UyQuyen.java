import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

// Parent delegation: loader con luôn hỏi cha trước, cha không có mới tự tìm.
public class UyQuyen {
    public static void main(String[] args) throws Exception {
        URL[] noi = { Path.of("plugin").toUri().toURL(), Path.of(".").toUri().toURL() };
        ClassLoader con = new URLClassLoader("loader-con", noi, UyQuyen.class.getClassLoader());

        for (String ten : new String[] { "java.lang.String", "AiNap", "Plugin" }) {
            ClassLoader ai = con.loadClass(ten).getClassLoader();
            System.out.printf("%-17s ← %s%n", ten, ai == null ? "bootstrap" : ai.getName());
        }
    }
}
