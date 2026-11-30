import java.io.*;

// Hai hàm tiện ích: object -> byte[] và byte[] -> object (không lọc gì cả).
public class Bytes {
    static byte[] ghi(Object o) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(b)) { out.writeObject(o); }
        return b.toByteArray();
    }

    static Object doc(byte[] du) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(du))) { return in.readObject(); }
    }
}
