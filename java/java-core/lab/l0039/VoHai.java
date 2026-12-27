import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

// "Vô hại": chỉ in một dòng. Một gadget thật ở chỗ này sẽ chạy lệnh hệ điều hành.
public class VoHai implements Serializable {
    private static final long serialVersionUID = 1L;
    static volatile boolean daChay = false;

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        daChay = true;
        System.out.println("   !!! readObject của VoHai đang chạy, kẻ tấn công đã được chạy code");
    }
}
